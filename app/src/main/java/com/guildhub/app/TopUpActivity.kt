package com.guildhub.app

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.guildhub.app.databinding.ActivityTopupBinding
import com.guildhub.app.databinding.DialogConfirmBinding
import com.guildhub.app.databinding.DialogSuccessBinding
import java.util.Calendar

/** CREATE (new order) and UPDATE (when opened from "Edit" with an orderId). */
class TopUpActivity : AppCompatActivity() {
    private lateinit var b: ActivityTopupBinding
    private lateinit var game: Game
    private lateinit var adapter: PackAdapter
    private lateinit var payAdapter: PaymentAdapter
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
        b.header.setBackgroundResource(game.bg)
        b.tvCurrency.text = "2   Select ${game.currency}"
        b.etUserId.hint = game.idHint
        if (game.kind == "mlbb" || game.kind == "genshin") b.etUserId.inputType = InputType.TYPE_CLASS_NUMBER
        b.etZoneId.visibility = if (game.kind == "mlbb") View.VISIBLE else View.GONE
        b.spServer.visibility = if (game.kind == "genshin") View.VISIBLE else View.GONE
        b.spServer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Catalog.servers)
        b.btnBack.setOnClickListener { finish() }

        // More columns on wide screens / landscape
        val widthDp = resources.displayMetrics.widthPixels / resources.displayMetrics.density
        val span = (widthDp / 170).toInt().coerceIn(2, 5)
        adapter = PackAdapter(b.gridPacks, game.items, game.currencyIcon, span) { updateTotal() }
        payAdapter = PaymentAdapter(b.listPay, Catalog.payments) { showPayFields() }
        setupCardFormatting()

        editId = intent.getStringExtra("orderId")
        if (s != null) {                                          // rotation: restore selections
            adapter.selected = s.getInt("pack", -1)
            payAdapter.selected = s.getInt("pay", 0)
        } else if (editId != null) {                              // edit mode: prefill
            createdAt = intent.getLongExtra("createdAt", 0L)
            b.etUserId.setText(intent.getStringExtra("userId"))
            val zone = intent.getStringExtra("zoneId").orEmpty()
            b.etZoneId.setText(zone)
            if (game.kind == "genshin") b.spServer.setSelection(Catalog.servers.indexOf(zone).coerceAtLeast(0))
            adapter.selected = game.items.indexOfFirst { it.label == intent.getStringExtra("item") }
            payAdapter.selected = Catalog.payments.indexOfFirst { it.name == intent.getStringExtra("payment") }.coerceAtLeast(0)
            if (!Catalog.payments[payAdapter.selected].isCard) b.etPayNumber.setText(intent.getStringExtra("ref"))
            else toast("Please re-enter your card details to save changes")
            b.btnBuy.text = "Save Changes"
        }
        adapter.refresh(); payAdapter.refresh()
        showPayFields(); updateTotal()

        b.btnBuy.setOnClickListener {
            val acct = validateAccount() ?: return@setOnClickListener
            if (adapter.selected < 0) { toast("Please select an item"); return@setOnClickListener }
            val ref = validatePayment() ?: return@setOnClickListener
            showConfirm(acct.first, acct.second, ref)
        }
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("pack", adapter.selected); out.putInt("pay", payAdapter.selected)
    }

    private fun showPayFields() {
        val p = Catalog.payments[payAdapter.selected.coerceAtLeast(0)]
        b.groupMobile.visibility = if (p.isCard) View.GONE else View.VISIBLE
        b.groupCard.visibility = if (p.isCard) View.VISIBLE else View.GONE
        b.etPayNumber.hint = p.numberHint
    }

    // ---------- validation ----------
    private fun validateAccount(): Pair<String, String>? {
        val uid = b.etUserId.text.toString().trim()
        return when (game.kind) {
            "mlbb" -> {
                val zone = b.etZoneId.text.toString().trim()
                if (!uid.matches(Regex("\\d{6,10}"))) { b.etUserId.error = "User ID: 6-10 digits"; null }
                else if (!zone.matches(Regex("\\d{4,5}"))) { b.etZoneId.error = "Zone ID: 4-5 digits"; null }
                else uid to zone
            }
            "genshin" ->
                if (!uid.matches(Regex("\\d{9}"))) { b.etUserId.error = "UID must be 9 digits"; null }
                else uid to b.spServer.selectedItem.toString()
            "riot" ->
                if (!uid.matches(Regex("^.{3,16}#[A-Za-z0-9]{3,5}$"))) { b.etUserId.error = "Use format Name#TAG"; null }
                else uid to ""
            else ->
                if (!uid.matches(Regex("^[A-Za-z0-9_.\\- ]{3,32}$"))) { b.etUserId.error = "Enter your Steam username (3-32 characters)"; null }
                else uid to ""
        }
    }

    /** Returns the value to store (mobile number or masked card). Card details are never saved. */
    private fun validatePayment(): String? {
        val p = Catalog.payments[payAdapter.selected.coerceAtLeast(0)]
        if (!p.isCard) {
            val n = b.etPayNumber.text.toString().trim()
            if (!n.matches(Regex("^09\\d{9}$"))) { b.etPayNumber.error = "Enter an 11-digit number (09XXXXXXXXX)"; return null }
            return n
        }
        if (b.etCardName.text.toString().trim().length < 2) { b.etCardName.error = "Enter the name on the card"; return null }
        val num = b.etCardNumber.text.toString().replace(" ", "")
        val brand = cardBrand(num)
        if (brand == null || !num.matches(Regex("\\d{16}")) || !luhn(num)) { b.etCardNumber.error = "Enter a valid Visa or Mastercard number"; return null }
        val exp = b.etExpiry.text.toString()
        if (!exp.matches(Regex("^(0[1-9]|1[0-2])/\\d{2}$")) || expired(exp)) { b.etExpiry.error = "Invalid or expired (MM/YY)"; return null }
        if (!b.etCvv.text.toString().matches(Regex("\\d{3}"))) { b.etCvv.error = "3-digit CVV"; return null }
        return "$brand •••• ${num.takeLast(4)}"
    }

    private fun cardBrand(n: String): String? {
        if (n.startsWith("4")) return "Visa"
        val p2 = n.take(2).toIntOrNull() ?: 0
        val p4 = n.take(4).toIntOrNull() ?: 0
        return if (p2 in 51..55 || p4 in 2221..2720) "Mastercard" else null
    }
    private fun luhn(n: String): Boolean {
        var sum = 0; var alt = false
        for (i in n.length - 1 downTo 0) {
            var d = n[i] - '0'
            if (alt) { d *= 2; if (d > 9) d -= 9 }
            sum += d; alt = !alt
        }
        return sum % 10 == 0
    }
    private fun expired(exp: String): Boolean {
        val (m, y) = exp.split("/").map { it.toInt() }
        val cal = Calendar.getInstance()
        val cy = cal.get(Calendar.YEAR); val cm = cal.get(Calendar.MONTH) + 1
        return 2000 + y < cy || (2000 + y == cy && m < cm)
    }
    private fun setupCardFormatting() {
        b.etCardNumber.addTextChangedListener(object : TextWatcher {
            var busy = false
            override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (busy || s == null) return
                busy = true
                val f = s.toString().filter { it.isDigit() }.take(16).chunked(4).joinToString(" ")
                if (f != s.toString()) s.replace(0, s.length, f)
                busy = false
            }
        })
        b.etExpiry.addTextChangedListener(object : TextWatcher {
            var busy = false
            override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (busy || s == null) return
                busy = true
                val d = s.toString().filter { it.isDigit() }.take(4)
                val f = if (d.length >= 3) d.take(2) + "/" + d.drop(2) else d
                if (f != s.toString()) s.replace(0, s.length, f)
                busy = false
            }
        })
    }

    // ---------- popups ----------
    // POPUP 1: order summary with Pay Now / Pay Later
    private fun showConfirm(uid: String, zone: String, ref: String) {
        val item = game.items[adapter.selected]
        val pay = Catalog.payments[payAdapter.selected]
        val d = DialogConfirmBinding.inflate(layoutInflater)
        d.tvCTitle.text = if (editId != null) "Confirm changes" else "Confirm your order"
        d.tvCGame.text = game.name
        d.tvCAccount.text = uid + if (zone.isNotEmpty()) " ($zone)" else ""
        d.tvCItem.text = item.label
        d.tvCPay.text = "${pay.name} • $ref"
        d.tvCTotal.text = "₱${"%,.2f".format(item.price)}"
        d.btnPayNow.text = "Pay Now with ${pay.name}"
        (d.btnPayNow as MaterialButton).setIconResource(pay.icon)
        val dlg = MaterialAlertDialogBuilder(this).setView(d.root).create()
        dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.btnPayNow.setOnClickListener { d.btnPayNow.isEnabled = false; save(uid, zone, pay.name, ref, item, "Paid", dlg) }
        d.btnLater.setOnClickListener { d.btnLater.isEnabled = false; save(uid, zone, pay.name, ref, item, "Pending", dlg) }
        d.btnCancel.setOnClickListener { dlg.dismiss() }
        dlg.show()
    }

    private fun save(uid: String, zone: String, payName: String, ref: String, item: Item, status: String, dlg: androidx.appcompat.app.AlertDialog) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val dbRef = Db.ordersRef(user.uid)
        val id = editId ?: dbRef.push().key!!
        val order = Order(id, game.id, game.name, uid, zone, item.label, item.price, payName, ref, status,
            if (editId != null) createdAt else System.currentTimeMillis())
        // Realtime Database applies the write locally at once; the server confirms later.
        dbRef.child(id).setValue(order).addOnFailureListener { showError(it.message) }
        dlg.dismiss(); showSuccess(order)
    }

    // POPUP 2: success message with a small bounce on the icon
    private fun showSuccess(o: Order) {
        val d = DialogSuccessBinding.inflate(layoutInflater)
        val paid = o.status == "Paid"
        d.ivSIcon.setImageResource(if (paid) R.drawable.ic_check else R.drawable.ic_note)
        d.tvSTitle.text = if (paid) "Payment successful!" else "Order saved!"
        d.tvSMsg.text = if (paid)
            "${o.item} for ${o.game}\nAccount: ${o.userId}" + (if (o.zoneId.isNotEmpty()) " (${o.zoneId})" else "") + "\nPaid ₱${"%,.2f".format(o.price)} via ${o.payment}"
        else "You can pay anytime in My Orders."
        val dlg = MaterialAlertDialogBuilder(this).setView(d.root).setCancelable(false).create()
        dlg.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        d.btnViewOrders.setOnClickListener { dlg.dismiss(); startActivity(android.content.Intent(this, OrdersActivity::class.java)); finish() }
        d.btnDone.setOnClickListener { dlg.dismiss(); finish() }
        d.ivSIcon.scaleX = 0f; d.ivSIcon.scaleY = 0f
        dlg.show()
        d.ivSIcon.animate().scaleX(1f).scaleY(1f).setStartDelay(200).setDuration(650)
            .setInterpolator(OvershootInterpolator(3f)).start()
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
