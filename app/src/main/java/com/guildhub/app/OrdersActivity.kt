package com.guildhub.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.guildhub.app.databinding.ActivityOrdersBinding

/** READ (realtime list), UPDATE (pay), DELETE. */
class OrdersActivity : AppCompatActivity() {
    private lateinit var b: ActivityOrdersBinding
    private lateinit var ref: DatabaseReference
    private lateinit var adapter: OrderAdapter
    private var listener: ValueEventListener? = null
    private val tag = "OrdersLifecycle"
    private val handler = Handler(Looper.getMainLooper())
    private var loaded = false
    private val timeout = Runnable {
        if (!loaded) {
            b.tvEmpty.text = "Still connecting to the database...\nCheck internet, Database Rules and Database URL."
            b.tvEmpty.visibility = View.VISIBLE
        }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s); Log.d(tag, "onCreate")
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) { finish(); return }
        b = ActivityOrdersBinding.inflate(layoutInflater); setContentView(b.root)
        ref = Db.ordersRef(user.uid)

        adapter = OrderAdapter(onPay = { pay(it) }, onEdit = { edit(it) }, onDelete = { delete(it) })
        b.rv.layoutManager = LinearLayoutManager(this); b.rv.adapter = adapter
        b.btnBack.setOnClickListener { finish() }
    }

    override fun onStart() {                       // attach listener
        super.onStart(); Log.d(tag, "onStart: attach listener")
        loaded = false
        b.tvEmpty.text = "Loading orders..."; b.tvEmpty.visibility = View.VISIBLE
        handler.postDelayed(timeout, 6000)
        listener = ref.orderByChild("createdAt").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val list = snap.children.mapNotNull { it.getValue(Order::class.java) }.reversed()
                loaded = true; handler.removeCallbacks(timeout)
                b.tvEmpty.text = "No orders yet.\nPick a game and top up!"
                adapter.submit(list)
                b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                b.tvSummary.text = "${list.size} orders • Spent ₱${"%,.2f".format(list.filter { it.status == "Paid" }.sumOf { it.price })}"
            }
            override fun onCancelled(e: DatabaseError) {
                handler.removeCallbacks(timeout)
                b.tvEmpty.visibility = View.VISIBLE
                b.tvEmpty.text = "Cannot load orders:\n${e.message}\n\nCheck your Realtime Database Rules."
            }
        })
    }

    private fun pay(o: Order) {
        MaterialAlertDialogBuilder(this).setTitle("Confirm payment")
            .setMessage("Pay ₱${"%,.2f".format(o.price)} for ${o.item}?\n${o.payment}: ${o.paymentRef}\n\n(Simulated payment for this project)")
            .setPositiveButton("Pay Now") { _, _ -> ref.child(o.id).child("status").setValue("Paid").addOnFailureListener { toast(it.message ?: "Failed") }; toast("Payment successful") }
            .setNegativeButton("Cancel", null).show()
    }
    private fun edit(o: Order) {
        startActivity(Intent(this, TopUpActivity::class.java)
            .putExtra("game", o.gameId).putExtra("orderId", o.id).putExtra("userId", o.userId)
            .putExtra("zoneId", o.zoneId).putExtra("item", o.item)
            .putExtra("payment", o.payment).putExtra("ref", o.paymentRef).putExtra("createdAt", o.createdAt))
    }
    private fun delete(o: Order) {
        MaterialAlertDialogBuilder(this).setTitle("Delete order?").setMessage("${o.game} – ${o.item}")
            .setPositiveButton("Delete") { _, _ -> ref.child(o.id).removeValue() }
            .setNegativeButton("Cancel", null).show()
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()

    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause") }
    override fun onStop() {                        // detach listener
        super.onStop(); Log.d(tag, "onStop: detach listener")
        handler.removeCallbacks(timeout)
        listener?.let { ref.removeEventListener(it) }; listener = null
    }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy") }
}
