package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R
import java.util.*

class RecentLocationVH(
    private val itemBinding: ItemLocationItemBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<Address?>() {

    override fun setItem(item_T: Address?) {
        item_T?.let { addressDetail ->
            setClickListeners(addressDetail)

            itemBinding.delivers.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = addressDetail.addressTag,
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_200
                        )
                    ),
                    textColorRes = R.color.sushi_blue_200,
                    textViewType = ZTextViewType.SEMIBOLD_200
                )
            )

            itemBinding.iconLayout.visibility = View.VISIBLE

            itemBinding.icon.setIconData(
                ZIconData.create(
                    icon = ResourceUtils.getString(R.string.icon_font_precise_location),
                    colorRes = R.color.sushi_black,
                    size = ResourceUtils.getDimension(R.dimen.dimen_16).toInt()
                )
            )

            itemBinding.distance.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = "308 m",
                        font = TextSizeData(
                            weight = FontName.MEDIUM,
                            size = VariationType.VARIATION_100
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.MEDIUM_100
                )
            )

            itemBinding.locationTitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = addressDetail.label?.capitalize(Locale.getDefault()),
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.SEMIBOLD_400
                )
            )

            itemBinding.locationSubtitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = AddressUtils.getDisplayString(addressDetail),
                        font = TextSizeData(
                            weight = FontName.REGULAR,
                            size = VariationType.VARIATION_300
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.REGULAR_300
                )
            )

            itemBinding.progress.visibility = View.GONE
            itemBinding.btnShare.visibility = View.GONE
            itemBinding.edit.visibility = View.GONE
            itemBinding.bottomSeparator.visibleGoneIf(addressDetail.showBottomSeparator == true)
        }
    }

    private fun setClickListeners(addressDetail: Address) {
        itemBinding.root.setOnClickListener {
            interaction?.onAddressClick(addressDetail)
        }
    }
}