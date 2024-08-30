package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import android.view.View
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListenerV2
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.GooglePlacesLocationObject
import com.grofers.customerapp.utils.AddressUtils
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

class LocationSuggestionsVM(
	private val itemBinding: ItemLocationItemBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<GooglePlacesLocationObject?>() {

	private var currentData: GooglePlacesLocationObject? = null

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
		itemBinding.root.setOnClickListener {
			interaction?.onSuggestedItemClicked(currentData)
		}
		BlinkitCommonsKitInit.claritySdkHandler?.apply {
			maskView(itemBinding.locationTitle)
			maskView(itemBinding.locationSubtitle)
		}
	}

	override fun setItem(data: GooglePlacesLocationObject?) {
		currentData = data ?: return

		val displayAddressModel = AddressUtils.getDisplayAddressModelFromDescription(data.description)

		itemBinding.locationTitle.setTextData(
			ZTextData.create(
				textData = TextData(
					text = displayAddressModel?.title, font = TextSizeData(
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
					text = displayAddressModel?.description, font = TextSizeData(
						weight = FontName.REGULAR, size = VariationType.VARIATION_300
					)
				), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.REGULAR_300
			)
		)
		itemBinding.root.stateListAnimator = AnimationType.SCALE_EFFECT.getAnimationStateListenerV2(itemBinding.root.context)
		itemBinding.rightIcon.visibility = View.GONE
	}
}
