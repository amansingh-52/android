package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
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
import com.zomato.ui.lib.R
import java.util.Locale

class RecentLocationVH(
	private val itemBinding: ItemLocationItemBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<Address?>() {

	private var currentData: Address? = null

	init {
		val cornerRadius = ResourceUtils.getDimension(com.grofers.customerapp.R.dimen.size_12)
		itemBinding.image.setPartiallyRoundedRectangleBackgroundDrawable(
			backgroundColor = ResourceUtils.getColor(com.grofers.customerapp.R.color.sushi_grey_100),
			cornerRadii = floatArrayOf(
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

	override fun setItem(item_T: Address?) {
		currentData = item_T

		item_T?.let { addressDetail ->
			setClickListeners(addressDetail)

			itemBinding.image.setImageData(
				ZImageData.create(
					ImageData(
						url = AddressAndLocationHelper.other_with_bg
					)
				)
			)

			itemBinding.locationTitle.setTextData(
				ZTextData.create(
					textData = TextData(
						text = addressDetail.label?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
						font = TextSizeData(
							weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
						)
					), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.SEMIBOLD_400
				)
			)

			itemBinding.locationSubtitle.setTextData(
				ZTextData.create(
					textData = TextData(
						text = AddressUtils.getDisplayString(addressDetail), font = TextSizeData(
							weight = FontName.REGULAR, size = VariationType.VARIATION_300
						)
					), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.REGULAR_300
				)
			)
			itemBinding.edit.visibility = View.GONE
		}
	}

	private fun setClickListeners(addressDetail: Address) {
		itemBinding.root.setOnClickListener {
			interaction?.onAddressClick(addressDetail)
		}
	}
}
