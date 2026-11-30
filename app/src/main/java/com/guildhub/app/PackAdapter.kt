package com.guildhub.app

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guildhub.app.databinding.ItemPackBinding

class PackAdapter(private val items: List<Item>, private val icon: Int, private val onSelect: (Int) -> Unit) :
    RecyclerView.Adapter<PackAdapter.VH>() {
    var selected = -1
    class VH(val b: ItemPackBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemPackBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun getItemCount() = items.size
    fun select(i: Int) { selected = i; notifyDataSetChanged(); onSelect(i) }

    override fun onBindViewHolder(h: VH, i: Int) {
        h.b.ivIcon.setImageResource(icon)
        h.b.tvLabel.text = items[i].label
        h.b.tvPrice.text = "₱${"%,.2f".format(items[i].price)}"
        h.b.root.strokeColor = if (i == selected) Color.parseColor("#D4A53C") else Color.parseColor("#5A4636")
        h.b.root.strokeWidth = if (i == selected) 4 else 2
        h.b.root.setOnClickListener { select(i) }
    }
}
