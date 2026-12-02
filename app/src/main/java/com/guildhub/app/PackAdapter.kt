package com.guildhub.app

import android.graphics.Color
import android.view.LayoutInflater
import android.widget.GridLayout
import com.guildhub.app.databinding.ItemPackBinding

/** Builds the item cards straight into a GridLayout, so every item always shows (no nested scrolling). */
class PackAdapter(
    private val grid: GridLayout, private val items: List<Item>, private val icon: Int,
    span: Int, private val onSelect: (Int) -> Unit
) {
    var selected = -1
    private val views = mutableListOf<ItemPackBinding>()

    init {
        grid.removeAllViews(); grid.columnCount = span
        val inf = LayoutInflater.from(grid.context)
        items.forEachIndexed { i, item ->
            val vb = ItemPackBinding.inflate(inf, grid, false)
            vb.ivIcon.setImageResource(icon)
            vb.tvLabel.text = item.label
            vb.tvPrice.text = "₱${"%,.2f".format(item.price)}"
            val lp = vb.root.layoutParams as GridLayout.LayoutParams
            lp.width = 0
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            lp.rowSpec = GridLayout.spec(GridLayout.UNDEFINED)
            vb.root.setOnClickListener { select(i) }
            grid.addView(vb.root); views.add(vb)
        }
        refresh()
    }

    fun select(i: Int) { selected = i; refresh(); onSelect(i) }

    fun refresh() {
        views.forEachIndexed { i, vb ->
            vb.root.strokeColor = if (i == selected) Color.parseColor("#D4A53C") else Color.parseColor("#5A4636")
            vb.root.strokeWidth = if (i == selected) 4 else 2
        }
    }
}
