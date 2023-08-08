package com.grofers.customerapp.ui.screens.address.map

import android.view.View
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.MapFragmentBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setTextData

class MapUtil {

	fun getTitleBasedOnPriority(
		mapEntrySource: MapEntrySource?, locality: String, isFirstMapOpen: Boolean, label: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstMapOpen) {
			label?.replaceFirstChar { it.titlecase() } ?: locality
		} else {
			locality
		}
	}

	fun getSubtitleBasedOnPriority(
		mapEntrySource: MapEntrySource?, heuristics: String, isFirstMapOpen: Boolean, displayAddressLine: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstMapOpen) {
			displayAddressLine ?: heuristics
		} else {
			heuristics
		}
	}

	fun isEditAddressFlow(mapEntrySource: MapEntrySource?): Boolean {
		return mapEntrySource in listOf(
			MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH
		)
	}

	fun updateTooltipView(binding: MapFragmentBinding, isFirstMapOpen: Boolean, mapEntrySource: MapEntrySource?) {
		val cornerRadius = ResourceUtils.getDimension(R.dimen.dimen_10)
		if (isEditAddressFlow(mapEntrySource) && isFirstMapOpen) {
			binding.pinSubtitle.visibility = View.GONE
			binding.pinMessageTextLayout.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
				backgroundColor = ResourceUtils.getColor(R.color.sushi_red_100),
				cornerRadii = floatArrayOf(
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius
				),
				strokeColor = ResourceUtils.getColor(R.color.sushi_red_300),
				strokeWidth = ResourceUtils.getDimensionPixelOffset(R.dimen.separator_height)
			)
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.edit_address_pin_msg),
					textColorRes = R.color.sushi_red_600,
					textViewType = ZTextViewType.MEDIUM_100
				)
			)
			binding.triangleView.apply {
				rotation = 180f
				setBackgroundResource(R.drawable.ic_bottom_triangle_red)
			}
		} else {
			binding.pinMessageTextLayout.setPartiallyRoundedRectangleBackgroundDrawable(
				backgroundColor = ResourceUtils.getColor(R.color.sushi_black), cornerRadii = floatArrayOf(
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
			setPinTitleUi(mapEntrySource, binding)
			setPinSubtitleUi(mapEntrySource, binding)
			binding.triangleView.apply {
				rotation = 0f
				setBackgroundResource(R.drawable.ic_bottom_triangle_black)
			}
		}
	}

	private fun setPinSubtitleUi(mapEntrySource: MapEntrySource?, binding: MapFragmentBinding) {
		if (isEditAddressFlow(mapEntrySource)) {
			binding.pinSubtitle.visibility = View.GONE
		} else {
			binding.pinSubtitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.move_pin_to_exact_location),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.REGULAR_100
				)
			)
		}
	}

	private fun setPinTitleUi(mapEntrySource: MapEntrySource?, binding: MapFragmentBinding) {
		if (isEditAddressFlow(mapEntrySource)) {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.your_order_will_be_delivered_here),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.REGULAR_100
				)
			)
		} else {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.your_order_will_be_delivered_here),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.MEDIUM_200
				)
			)
		}
	}
}
