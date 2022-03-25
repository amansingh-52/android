package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.grofers.customerapp.R
import com.zomato.ui.lib.R as ZR
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.getDimensionPixelOffset
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setTextData
import kotlinx.android.synthetic.main.layout_profile_action_item.view.action_icon
import kotlinx.android.synthetic.main.layout_profile_action_item.view.action_text
import kotlinx.android.synthetic.main.layout_profile_actions.view.inner_linear_layout

class ActionItemsBarVH(itemView: View, private val interaction: Interaction?) : RecyclerView.ViewHolder(itemView) {

    fun bind(data: ActionItemsBarData) {

        itemView.inner_linear_layout.removeAllViews()

        data.layoutConfigData?.let {
            itemView.inner_linear_layout.setPadding(
                itemView.context.getDimensionPixelOffset(it.paddingStart),
                itemView.context.getDimensionPixelOffset(it.paddingTop),
                itemView.context.getDimensionPixelOffset(it.paddingEnd),
                itemView.context.getDimensionPixelOffset(it.paddingBottom)
            )
            itemView.inner_linear_layout.setMargin(
                it.marginStart,
                it.marginTop,
                it.marginEnd,
                it.marginBottom
            )
        }

        data.actionItemsData?.forEach { actionBarItemData ->
            val actionItemView = View.inflate(itemView.context, R.layout.layout_profile_action_item, null)

            val iconFontTextViewWithCountBadgeVH = ZIconFontTextViewWithCountBadgeVH(actionItemView.action_icon)


            (actionBarItemData.clickAction?.actionData as? BookmarkClickActionData)?.let {
                val status = it.status ?: false
                val icon = actionBarItemData.icon
                if (status) {
                    icon?._code = BOOKMARK_FILLED
                    actionItemView.action_text.setTextData(
                        ZTextData.create(
                            textViewType = ZTextViewType.MEDIUM_200,
                            textColorRes = ZR.color.sushi_grey_900,
                            textData = TextData(text = "Test")
                        )
                    )
                } else {
                    icon?._code = BOOKMARK_LINE
                    actionItemView.action_text.setTextData(
                        ZTextData.create(
                            textViewType = ZTextViewType.MEDIUM_200,
                            textColorRes = ZR.color.sushi_grey_900,
                            textData = TextData(text = "Test")
                        )
                    )
                }
                iconFontTextViewWithCountBadgeVH.bind(icon)
            } ?: run {
                actionItemView.action_text.setTextData(
                    ZTextData.create(
                        textViewType = ZTextViewType.MEDIUM_200,
                        textColorRes = com.zomato.ui.lib.R.color.sushi_grey_900,
                        textData = actionBarItemData.title
                    )
                )
                iconFontTextViewWithCountBadgeVH.bind(actionBarItemData.icon)
            }

            actionItemView.setOnClickListener {
                actionBarItemData.clickAction?.actionType?.takeIf { it == ACTION_TYPE.ACTION_ADD_BOOKMARK.name }?.let {
                    val status =
                        (actionBarItemData.clickAction?.actionData as? BookmarkClickActionData)?.status ?: false
                    (actionBarItemData.clickAction?.actionData as? BookmarkClickActionData)?.status = !status
                    val icon = actionBarItemData.icon
                    if (!status) {
                        icon?._code = BOOKMARK_FILLED
                        actionItemView.action_text.setTextData(
                            ZTextData.create(
                                textViewType = ZTextViewType.MEDIUM_200,
                                textColorRes = com.zomato.ui.lib.R.color.sushi_grey_900,
                                textData = TextData(text = "Test")
                            )
                        )
                    } else {
                        icon?._code = BOOKMARK_LINE
                        actionItemView.action_text.setTextData(
                            ZTextData.create(
                                textViewType = ZTextViewType.MEDIUM_200,
                                textColorRes = ZR.color.sushi_grey_900,
                                textData = TextData(text = "Test")
                            )
                        )
                    }
                    iconFontTextViewWithCountBadgeVH.bind(icon)
                    interaction?.onActionItemClicked(actionBarItemData)
                } ?: run {
                    interaction?.onActionItemClicked(actionBarItemData)
                }
//                if (showNotificationBadge) {
//                    Handler().postDelayed({
//                        iconFontTextViewWithCountBadgeVH.showNotificationBadge(false)
//                    }, NOTIFICATION_REMOVAL_DELAY)
//                    NotificationBadgeManager.setHighlighted(actionBarItemData.notificationBadge)
//                }
            }

            val layoutParams: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f
            )

            itemView.inner_linear_layout?.addView(
                actionItemView,
                layoutParams
            )
        }
    }

    interface Interaction {
        fun onActionItemClicked(data: ActionBarItemData)
    }

    companion object {
        const val BOOKMARK_FILLED = "e953"
        const val BOOKMARK_LINE = "e81d"
        const val NOTIFICATION_REMOVAL_DELAY = 600L
    }
}

enum class ACTION_TYPE {
    ACTION_ADD_BOOKMARK, ACTION_ADD_REVIEW, ACTION_ADD_PHOTO, ACTION_SHARE
}
data class BookmarkClickActionData(
    var status: Boolean? = false
)
