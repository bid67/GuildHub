package com.guildhub.app

import android.view.View
import android.view.ViewGroup

/** On tablets and in landscape, keep forms a readable width and centered. */
fun View.capWidth(maxDp: Int) {
    val max = (maxDp * resources.displayMetrics.density).toInt()
    val lp = layoutParams
    lp.width = if (resources.displayMetrics.widthPixels > max) max else ViewGroup.LayoutParams.MATCH_PARENT
    layoutParams = lp
}
