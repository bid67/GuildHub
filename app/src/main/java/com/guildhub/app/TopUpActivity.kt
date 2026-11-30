package com.guildhub.app

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.guildhub.app.databinding.ActivityTopupBinding
import com.guildhub.app.databinding.DialogConfirmBinding
import com.guildhub.app.databinding.DialogSuccessBinding

/** CREATE (new order) and UPDATE (when opened from "Edit" with an orderId). */
class TopUpActivity : AppCompatActivity() {
    private lateinit var b: ActivityTopupBinding
    private lateinit var game: Game
    private lateinit var adapter: PackAdapter
    private var editId: String? = null
    private var createdAt = 0L
    private val tag = "TopUpLifecycle"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        if (FirebaseAuth.getInstance().currentUser == null) { finish(); return }
        b = ActivityTopupBinding.inflate(layoutInflater); setContentView(b.root)

        game = Catalog.find(intent.getStringExtra("game"))
        b.tvGame.text = game.name
        b.ivEmblem.setImageResource(game.emblem)
        b.header.setBackgroundResource(if (game.id == "mlbb") R.drawable.bg_card_mlbb else R.drawable.bg_card_valorant)
        b.tvCurrency.text = "2   Select ${game.currency}"
        b.etUserId.hint = game.idHint
        if (game.needsZone) b.etUserId.inputType = InputType.TYPE_CLASS_NUMBER
        b.etZoneId.visibility = if (game.needsZone) View.VISIBLE else View.GONE
        b.btnBack.setOnClickListener { finish() }

        adapter = PackAdapter(game.items, game.currencyIcon) { updateTotal() }
        b.rvPacks.layoutManager = GridLayoutManager(this, 2)
        b.rvPacks.adapter = adapter

        editId = intent.getStringExtra("orderId")
        if (editId != null) {                                   // edit mode: prefill
            createdAt = intent.getLongExtra("createdAt", 0L)
            b.etUserId.setText(intent.getStringExtra("userId"))
            b.etZoneId.setText(intent.getStringExtra("zoneId"))
            b.etGcash.setText(intent.getStringExtra("gcash"))
            adapter.select(game.items.indexOfFirst { it.label == intent.getStringExtra("item") })
            b.btnBuy.text = "Save Changes"
        }
        updateTotal()

        b.btnBuy.setOnClickListener {
            val uid = b.etUserId.text.toString().trim()
            val zone = b.etZoneId.text.toString().trim()
            val gcash = b.etGcash.text.toString().trim()
            val ok = if (game.needsZone) uid.matches(Regex("\\d{6,10}")) else uid.matches(Regex("^.{3,16}#[A-Za-z0-9]{3,5}$"))
            if (!ok) { b.etUserId.error = if (game.needsZone) "Enter a valid User ID (6-10 digits)" else "Use format Name#TAG"; return@setOnClickListener }
            if (game.needsZone && !zone.matches(Regex("\\d{4,5}"))) { b.etZoneId.error = "Zone ID (4-5 digits)"; return@setOnClickListener }
            if (adapter.selected < 0) { toast("Please select an item"); return@setOnClickListener }
            if (!gcash.matches(Regex("^09\\d{9}$"))) { b.etGcash.error = "Enter 11-digit GCash number (09XXXXXXXXX)"; return@setOnClickListener }
            showConfirm(uid, if (game.needsZone) zone else "", gcash)
        }
    }

    // POPUP 1: order summary with Pay Now / Pay Later
    private fun showConfirm(uid: String, zone: String, gcash: String) {
        val item = game.items[adapter.selected]
        val d = DialogConfirmBinding.inflate(layoutInflater)
        d.tvCTitle.text = if (editId != null) "Confirm changes" else "Confirm your order"
        d.tvCGame.text = game.name
        d.tvCAccount.text = uid + if (zone.isNotEmpty()) " ($zone)" else ""
        d.tvCItem.text = item.label
        d.tvCPay.text = "GCash • $gcash"
        d.tvCTotal.text = "₱${"%,.2f".format(item.price)}"
        val dlg = MaterialAlertDialogBuilder(this).setView(d.root).create()
        dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.btnPayNow.setOnClickListener { d.btnPayNow.isEnabled = false; save(uid, zone, gcash, item, "Paid", dlg) }
        d.btnLater.setOnClickListener { d.btnLater.isEnabled = false; save(uid, zone, gcash, item, "Pending", dlg) }
        d.btnCancel.setOnClickListener { dlg.dismiss() }
        dlg.show()
    }

    private fun save(uid: String, zone: String, gcash: String, item: Item, status: String, dlg: androidx.appcompat.app.AlertDialog) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val ref = Db.ordersRef(user.uid)
        val id = editId ?: ref.push().key!!
        val order = Order(id, game.id, game.name, uid, zone, item.label, item.price, "GCash", gcash, status,
            if (editId != null) createdAt else System.currentTimeMillis())
        // Realtime Database applies the write locally at once; the server confirms later.
        // Show the popup immediately and report a failure only if the server rejects it.
        ref.child(id).setValue(order).addOnFailureListener { showError(it.message) }
        dlg.dismiss(); showSuccess(order)
    }

    // POPUP 2: success message
    private fun showSuccess(o: Order) {
        val d = DialogSuccessBinding.inflate(layoutInflater)
        val paid = o.status == "Paid"
        d.ivSIcon.setImageResource(if (paid) R.drawable.ic_check else R.drawable.ic_note)
        d.tvSTitle.text = if (paid) "Payment successful!" else "Order saved!"
        d.tvSMsg.text = if (paid)
            "${o.item} for ${o.game}\nAccount: ${o.userId}" + (if (o.zoneId.isNotEmpty()) " (${o.zoneId})" else "") + "\nPaid ₱${"%,.2f".format(o.price)} via GCash"
        else "You can pay anytime in My Orders."
        val dlg = MaterialAlertDialogBuilder(this).setView(d.root).setCancelable(false).create()
        dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.btnViewOrders.setOnClickListener { dlg.dismiss(); startActivity(android.content.Intent(this, OrdersActivity::class.java)); finish() }
        d.btnDone.setOnClickListener { dlg.dismiss(); finish() }
        dlg.show()
    }

    private fun showError(m: String?) {
        val msg = "${m ?: "Unknown error"}\n\nCheck your Firebase Realtime Database Rules and Database URL."
        if (isFinishing || isDestroyed) { toast("Order NOT saved: $msg"); return }
        MaterialAlertDialogBuilder(this).setTitle("Order was NOT saved").setMessage(msg).setPositiveButton("OK", null).show()
    }

    private fun updateTotal() {
        b.tvTotal.text = if (adapter.selected >= 0) "₱${"%,.2f".format(game.items[adapter.selected].price)}" else "₱0.00"
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
