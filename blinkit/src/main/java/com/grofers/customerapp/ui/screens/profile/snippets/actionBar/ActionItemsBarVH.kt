package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.grofers.customerapp.databinding.BktIconFontWithCountBadgeBinding
import com.grofers.customerapp.databinding.LayoutProfileActionItemBinding
import com.grofers.customerapp.databinding.LayoutProfileActionsBinding
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.ZTagData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.getDimensionPixelOffset
import com.zomato.ui.atomiclib.utils.getParsedColor
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R
import com.grofers.customerapp.R as BR

class ActionItemsBarVH @JvmOverloads constructor(
    ctx: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    private val interaction: ActionItemBarInteraction? = null
) :
    LinearLayout(ctx, attrs, defStyleAttr), DataBindable<ActionItemsBarData> {

    private val binding: LayoutProfileActionsBinding =
        LayoutProfileActionsBinding.inflate(
            LayoutInflater.from(ctx),
            this,
            true
        )

    private var currentData: ActionItemsBarData? = null

    init {
        binding.innerLinearLayout.removeAllViews()
    }

    companion object {
        const val NOTIFICATION_REMOVAL_DELAY = 600L
    }

    override fun setData(t: ActionItemsBarData?) {

        t ?: return
        currentData = t
        binding.innerLinearLayout.removeAllViews()
        currentData?.layoutConfigData?.let {
            binding.innerLinearLayout.setPadding(
                it.paddingStart,
                it.paddingTop,
                it.paddingEnd,
                it.paddingBottom
            )
            binding.innerLinearLayout.setMargin(
                it.marginStart,
                it.marginTop,
                it.marginEnd,
                it.marginBottom
            )
        }
        val bg =
            getParsedColor(
                currentData?.bgColor,
                ContextCompat.getColor(context, R.color.sushi_grey_100)
            )
        setRoundedRectangleBackgroundDrawable(
            binding.innerLinearLayout,
            bg,
            binding.innerLinearLayout.context.getDimensionPixelOffset(R.dimen.dimen_10).toFloat(),
        )

        currentData?.actionItemsData?.forEach { actionBarItemData ->
            val actionItemBinding =
                LayoutProfileActionItemBinding.inflate(LayoutInflater.from(context), this, false)
            val iconFontTextViewWithCountBadgeVH =
                IconFontTextViewWithCountBadgeVH(context, actionItemBinding.actionIcon)

            if (currentData?.bgColor.isNullOrBlank()) {
                actionItemBinding.actionIcon.iconFont.background = null
            } else {
                actionItemBinding.actionIcon.iconFont.setBackgroundResource(BR.drawable.action_item_feedback)
            }

            actionItemBinding.actionText.setTextData(
                ZTextData.create(
                    textViewType = ZTextViewType.MEDIUM_200,
                    textColorRes = com.zomato.ui.lib.R.color.sushi_grey_900,
                    textData = actionBarItemData.title
                )
            )

            iconFontTextViewWithCountBadgeVH.bind(actionBarItemData.icon)
            actionItemBinding.root.setOnClickListener {
                interaction?.onActionItemClicked(actionBarItemData)
            }
            val layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f
            )
            binding.innerLinearLayout.addView(
                actionItemBinding.root,
                layoutParams
            )
        }
    }

    interface ActionItemBarInteraction {
        fun onActionItemClicked(actionBarItemData: ActionBarItemData)
    }

}

class IconFontTextViewWithCountBadgeVH(
    val context: Context,
    val actionIcon: BktIconFontWithCountBadgeBinding
) {
    init {
        val corner =
            context.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
                .toFloat()
        actionIcon.notificationDot.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
            ResourceThemeResolver.getThemedColorFromAttr(context, R.attr.themeColor500),
            floatArrayOf(corner, corner, corner, corner, corner, corner, corner, corner),
            ResourceUtils.getColor(com.zomato.ui.lib.R.color.sushi_white),
            context.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_nano)
        )

    }

    fun bind(iconFontData: IconData?, showNotificationBadge: Boolean = false) {
        iconFontData?.run {
            actionIcon.iconFont.visibility = View.VISIBLE
            actionIcon.iconFont.text = iconFontData.code
            iconFontData.color?.apply {
                context.getColorFromData(this)?.let {
                    actionIcon.iconFont.setTextColor(it)
                }
            }
            actionIcon.iconTag.setZTagDataWithVisibility(ZTagData.create(iconFontData.tagData))
        } ?: run {
            actionIcon.iconFont.visibility = View.GONE
        }

    }
}



