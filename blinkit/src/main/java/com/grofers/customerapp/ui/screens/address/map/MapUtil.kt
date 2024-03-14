package com.grofers.customerapp.ui.screens.address.map

import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.MapFragmentBinding
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setTextData
import payments.zomato.paymentkit.ui.setVisibility

class MapUtil {

	fun getTitleBasedOnPriority(
        mapEntrySource: MapEntrySource?, locality: String, isFirstPinDrop: Boolean, label: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstPinDrop) {
			label?.replaceFirstChar { it.titlecase() } ?: locality
		} else {
			locality
		}
	}

	fun getSubtitleBasedOnPriority(
        mapEntrySource: MapEntrySource?, heuristics: String, isFirstPinDrop: Boolean, displayAddressLine: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstPinDrop) {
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

	fun updateTooltipView(binding: MapFragmentBinding, isFirstPinDrop: Boolean, mapEntrySource: MapEntrySource?) {
		val isEditAddressFlow = isEditAddressFlow(mapEntrySource)
		setBackground(binding, isEditAddressFlow, isFirstPinDrop)
		setTriangleView(binding, isEditAddressFlow, isFirstPinDrop)
		setTitle(binding, isEditAddressFlow, isFirstPinDrop)
		setSubtitle(binding, isEditAddressFlow, isFirstPinDrop)
	}

	private fun setTitle(binding: MapFragmentBinding, isEditAddressFlow: Boolean, isFirstPinDrop: Boolean) {
		if (isEditAddressFlow && isFirstPinDrop) {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.edit_address_pin_msg),
					textColorRes = R.color.sushi_red_600,
					textViewType = ZTextViewType.MEDIUM_100
				)
			)
		} else if (isEditAddressFlow) {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.your_order_will_be_delivered_here),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.MEDIUM_100
				)
			)
		} else if (isFirstPinDrop) {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.move_pin_adjust_location),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.MEDIUM_100
				)
			)
		} else {
			binding.pinTitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.your_order_will_be_delivered_here),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.REGULAR_200
				)
			)
		}
	}

	private fun setSubtitle(binding: MapFragmentBinding, isEditAddressFlow: Boolean, isFirstPinDrop: Boolean) {
		if (!isEditAddressFlow && !isFirstPinDrop) {
			binding.pinSubtitle.setTextData(
				ZTextData.create(
					text = ResourceUtils.getString(R.string.move_pin_to_exact_location),
					textColorRes = R.color.white,
					textViewType = ZTextViewType.REGULAR_100
				)
			)
		} else {
			binding.pinSubtitle.setVisibility(false)
		}
	}

	private fun setTriangleView(binding: MapFragmentBinding, isEditAddressFlow: Boolean, isFirstPinDrop: Boolean) {
		if (isEditAddressFlow && isFirstPinDrop) {
			binding.triangleView.apply {
				rotation = 180f
				setBackgroundResource(R.drawable.ic_bottom_triangle_red)
			}
		} else {
			binding.triangleView.apply {
				rotation = 0f
				setBackgroundResource(R.drawable.ic_bottom_triangle_black)
			}
		}
	}

	private fun setBackground(binding: MapFragmentBinding, editAddressFlow: Boolean, isFirstPinDrop: Boolean) {
		val cornerRadius = ResourceUtils.getDimension(R.dimen.dimen_10)
		val cornerRadii = floatArrayOf(
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius
		)
		if (editAddressFlow && isFirstPinDrop) {
			binding.pinMessageTextLayout.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
				backgroundColor = ResourceUtils.getColor(R.color.sushi_red_100),
				cornerRadii = cornerRadii,
				strokeColor = ResourceUtils.getColor(R.color.sushi_red_300),
				strokeWidth = ResourceUtils.getDimensionPixelOffset(R.dimen.separator_height)
			)
		} else {
			binding.pinMessageTextLayout.setPartiallyRoundedRectangleBackgroundDrawable(
				backgroundColor = ResourceUtils.getColor(R.color.sushi_black), cornerRadii = cornerRadii
			)
		}
	}
}
