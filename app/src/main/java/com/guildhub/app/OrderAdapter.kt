package com.guildhub.app

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guildhub.app.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private val onPay: (Order) -> Unit,
    private val onEdit: (Order) -> Unit,
    private val onDelete: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.VH>() {
    private var items = listOf<Order>()
    private val fmt = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    fun submit(list: List<Order>) { items = list; notifyDataSetChanged() }
    class VH(val b: ItemOrderBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemOrderBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val o = items[i]
        h.b.ivGame.setImageResource(Catalog.find(o.gameId).emblem)
        h.b.tvGame.text = o.game
        h.b.tvItem.text = "${o.item} • ₱${"%,.2f".format(o.price)}"
        h.b.tvAccount.text = "ID: ${o.userId}" + if (o.zoneId.isNotEmpty()) " (${o.zoneId})" else ""
        h.b.tvPay.text = "${o.payment} • ${o.paymentRef}"
        h.b.tvDate.text = if (o.createdAt > 0) fmt.format(Date(o.createdAt)) else ""
        h.b.tvStatus.text = o.status.uppercase()
        h.b.tvStatus.setTextColor(Color.parseColor(if (o.status == "Paid") "#6BCB77" else "#FFB84D"))
        val pending = o.status == "Pending"
        h.b.btnPay.visibility = if (pending) View.VISIBLE else View.GONE
        h.b.btnEdit.visibility = if (pending) View.VISIBLE else View.GONE
        h.b.btnPay.setOnClickListener { onPay(o) }
        h.b.btnEdit.setOnClickListener { onEdit(o) }
        h.b.btnDelete.setOnClickListener { onDelete(o) }
    }
}
