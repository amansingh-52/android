package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import android.view.View
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.ZTagData
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.lib.R
import kotlinx.android.synthetic.main.bkt_icon_font_with_count_badge.view.*

class ZIconFontTextViewWithCountBadgeVH(private val itemView: View) {
    init {
        val corner =
            itemView.resources.getDimensionPixelOffset(R.dimen.sushi_spacing_base).toFloat()
        itemView.notification_dot.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
            itemView.resources.getColor(R.color.sushi_red_500),
            floatArrayOf(corner, corner, corner, corner, corner, corner, corner, corner),
            itemView.resources.getColor(R.color.sushi_white),
            itemView.resources.getDimensionPixelOffset(R.dimen.sushi_spacing_nano)
        )
    }

    fun bind(iconFontData: IconData?, showNotificationBadge: Boolean = false) {
        iconFontData?.run {
            itemView.icon_font.visibility = View.VISIBLE
            itemView.icon_font.text = iconFontData.code
            iconFontData.color?.apply {
                itemView.context?.getColorFromData(this)?.let {
                    itemView.icon_font.setTextColor(it)
                }
            }

            itemView.icon_tag?.setZTagDataWithVisibility(ZTagData.create(iconFontData.tagData))
        } ?: run {
            itemView.icon_font.visibility = View.GONE
        }
        showNotificationBadge(showNotificationBadge)
    }

    fun showNotificationBadge(value: Boolean) {
        itemView.notification_dot.visibility = if (value) View.VISIBLE else View.GONE
    }
}
