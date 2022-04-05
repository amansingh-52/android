package com.grofers.customerapp.ui.screens.address.common.viewHolders

import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.databinding.ItemSeeMoreBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.SeeMoreData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R

class SeeMoreVH(
    private val itemBinding: ItemSeeMoreBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) : ItemViewModel<SeeMoreData?>() {

    override fun setItem(item_T: SeeMoreData?) {
        item_T?.let { itemData ->

            itemBinding.collapsibleButton.rootView.roundedRectBgDrawableWithStrokeAndFeedback(
                backgroundColor = itemBinding.collapsibleButton.rootView.context.getColorFromData(
                    ColorData(type = itemData.bgColor, tint = itemData.bgColor)
                ) ?: ResourceUtils.getColor(R.color.sushi_white),
                cornerRadius = ResourceUtils.getDimension(R.dimen.size_4),
                strokeColor = itemBinding.collapsibleButton.rootView.context.getColorFromData(
                    ColorData(type = itemData.borderColor, tint = itemData.borderColor)
                ) ?: ResourceUtils.getColor(R.color.sushi_grey_300),
                rippleColor = itemBinding.collapsibleButton.rootView.context.getColorFromData(
                    ColorData(type = itemData.borderColor, tint = itemData.borderColor)
                ) ?: ResourceUtils.getColor(R.color.sushi_grey_300)
            )

            itemBinding.collapsibleButton.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = itemData.title,
                        font = TextSizeData(
                            weight = FontName.REGULAR,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.REGULAR_400
                )
            )

            itemBinding.collapsibleButton.setOnClickListener {
                interaction?.onSeeMoreButtonClicked()
            }
        }
    }
}