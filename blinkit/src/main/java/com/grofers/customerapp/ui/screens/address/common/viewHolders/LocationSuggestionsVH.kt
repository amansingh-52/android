package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setImageData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setTextData

class LocationSuggestionsVH(
	private val itemBinding: ItemLocationItemBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<GooglePlacesLocationObject?>() {

	init {
		val cornerRadius = ResourceUtils.getDimension(R.dimen.size_12)
		itemBinding.image.setPartiallyRoundedRectangleBackgroundDrawable(
			backgroundColor = ResourceUtils.getColor(R.color.sushi_grey_100), cornerRadii = floatArrayOf(
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius
			)
		)
	}

	override fun setItem(item_T: GooglePlacesLocationObject?) {
		item_T?.let { suggestionData ->
			setClickListeners(suggestionData)

			itemBinding.delivers.visibility = View.GONE

			val title = suggestionData.description?.replaceAfter(",", "")?.replace(",", "")
			val subtitle = suggestionData.description?.substringAfter(", ")

			itemBinding.locationTitle.setTextData(
				ZTextData.create(
					textData = TextData(
						text = if (title.isNullOrEmpty()) {
							suggestionData.description
						} else {
							title
						}, font = TextSizeData(
							weight = FontName.MEDIUM, size = VariationType.VARIATION_400
						)
					), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.MEDIUM_400
				)
			)
			itemBinding.image.setImageData(
				ZImageData.create(
					ImageData(
						url = AddressAndLocationHelper.other_with_bg
					)
				)
			)

			itemBinding.locationSubtitle.setTextData(
				ZTextData.create(
					textData = TextData(
						text = subtitle, font = TextSizeData(
							weight = FontName.REGULAR, size = VariationType.VARIATION_300
						)
					), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.REGULAR_300
				)
			)

			itemBinding.progress.visibility = View.GONE
			itemBinding.btnShare.visibility = View.GONE
			itemBinding.edit.visibility = View.GONE
		}
	}

	private fun setClickListeners(googlePlace: GooglePlacesLocationObject) {
		itemBinding.root.setOnClickListener {
			interaction?.onSuggestedItemClicked(googlePlace)
		}
	}
}
