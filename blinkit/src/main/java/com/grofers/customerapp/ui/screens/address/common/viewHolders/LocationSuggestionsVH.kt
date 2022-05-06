package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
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

class LocationSuggestionsVH(
    private val itemBinding: ItemLocationItemBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<GooglePlacesLocationObject?>() {

    override fun setItem(item_T: GooglePlacesLocationObject?) {
        item_T?.let { suggestionData ->
            setClickListeners(suggestionData)

            itemBinding.delivers.visibility = View.GONE
            itemBinding.iconLayout.visibility = View.VISIBLE

            itemBinding.icon.setIconData(
                ZIconData.create(
                    icon = ResourceUtils.getString(R.string.icon_font_location),
                    colorRes = R.color.sushi_black,
                    size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
                )
            )

            itemBinding.distance.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = "",
                        font = TextSizeData(
                            weight = FontName.MEDIUM,
                            size = VariationType.VARIATION_100
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.MEDIUM_100
                )
            )

            val title = suggestionData.description?.replaceAfter(",", "")?.replace(",", "")
            val subtitle = suggestionData.description?.substringAfter(", ")

            itemBinding.locationTitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = if (title.isNullOrEmpty()) {
                            suggestionData.description
                        } else {
                            title
                        },
                        font = TextSizeData(
                            weight = FontName.MEDIUM,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.MEDIUM_400
                )
            )

            itemBinding.locationSubtitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = subtitle,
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

            itemBinding.bottomSeparator.visibility = View.VISIBLE
        }

    }

    private fun setClickListeners(googlePlace: GooglePlacesLocationObject) {
        itemBinding.root.setOnClickListener {
            interaction?.onSuggestedItemClicked(googlePlace)
        }
    }
}