package com.guildhub.app

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guildhub.app.databinding.ItemGameBinding
import com.guildhub.app.databinding.ItemPaymentBinding

class GameAdapter(private val games: List<Game>, private val onClick: (Game) -> Unit) :
    RecyclerView.Adapter<GameAdapter.VH>() {
    class VH(val b: ItemGameBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemGameBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = games.size
    override fun onBindViewHolder(h: VH, i: Int) {
        val g = games[i]
        h.b.row.setBackgroundResource(g.bg)
        h.b.ivEmblem.setImageResource(g.emblem)
        h.b.tvName.text = g.short
        h.b.tvSub.text = g.subtitle
        h.b.root.setOnClickListener { onClick(g) }
    }
}

/** Builds the payment options straight into a LinearLayout, so all 4 methods always show. */
class PaymentAdapter(
    private val list: android.widget.LinearLayout, private val items: List<Payment>, private val onSelect: (Int) -> Unit
) {
    var selected = 0
    private val views = mutableListOf<ItemPaymentBinding>()

    init {
        list.removeAllViews()
        val inf = LayoutInflater.from(list.context)
        items.forEachIndexed { i, p ->
            val vb = ItemPaymentBinding.inflate(inf, list, false)
            vb.ivPay.setImageResource(p.icon)
            vb.tvPayName.text = p.name
            vb.tvPayDesc.text = p.desc
            vb.root.setOnClickListener { selected = i; refresh(); onSelect(i) }
            list.addView(vb.root); views.add(vb)
        }
        refresh()
    }

    fun refresh() {
        views.forEachIndexed { i, vb ->
            vb.root.strokeColor = if (i == selected) Color.parseColor("#D4A53C") else Color.parseColor("#5A4636")
            vb.root.strokeWidth = if (i == selected) 4 else 2
        }
    }
}
