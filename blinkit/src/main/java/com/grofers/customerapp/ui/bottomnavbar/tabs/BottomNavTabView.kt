package com.grofers.customerapp.ui.bottomnavbar.tabs

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.doOnLayout
import com.blinkit.base.core.extensions.setIconData
import com.blinkit.base.core.extensions.setTextData
import com.blinkit.blinkitCommonsKit.base.data.PlaceholderConfig
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setAnimationData
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.BottomNavBarTabViewBinding
import com.grofers.quickdelivery.config.response.BottomTabData
import com.grofers.quickdelivery.config.response.BottomTabStateData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.SimpleImageDimension
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.setLayoutSize

/**
 * Created by Karan Gourisaria on 05/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class BottomNavTabView(context: Context): ConstraintLayout(context) {

	private val binding: BottomNavBarTabViewBinding =
		BottomNavBarTabViewBinding.inflate(LayoutInflater.from(context), this)

	private var tabData: BottomTabData? = null

	init {
		isClickable = true

		layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT).apply { weight = 1f }

		setPadding(
			0,
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_macro),
			0,
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_macro)
		)

		background = ResourceUtils.getDrawable(R.color.color_transparent)
	}

	override fun setSelected(selected: Boolean) {
		super.setSelected(selected)
		tabData?.isSelected = selected
		setData(tabData)
	}

	fun setData(data: BottomTabData?) {
		tabData = data ?: return

		setTabState(tabData?.selectedState?.takeIf { tabData?.isSelected == true } ?: tabData?.unselectedState)
	}

	private fun setTabState(data: BottomTabStateData?) {

		safeLet(data?.image?.width, data?.image?.height) { width, height ->
			data?.image?.imageDimensionInterface = SimpleImageDimension(width.dpToPX(), height.dpToPX())
		}

		binding.image.setData(
			data?.image,
			nullVisibility = View.INVISIBLE,
			listener = null,
			placeholderConfig = PlaceholderConfig(isEnabled = false)
		)

		setAnimationUI(data)

		binding.name.setTextData(
			ZTextData.create(
				ZTextViewType.BOLD_200,
				data?.title,
				textColorRes = R.color.sushi_black,
			)
		)

		binding.icon.setData { iconView -> iconView.setIconData(data?.icon) }
	}

	private fun setAnimationUI(data: BottomTabStateData?) {
		binding.lottie.setAnimationData(data?.image?.animationData)
		binding.lottie.setCustomSize(
			data?.image?.width?.dpToPX(), data?.image?.height?.dpToPX(), data?.image?.aspectRatio
		)
	}

	private fun View.setCustomSize(customWidth: Int?, customHeight: Int?, aspectRatio: Float?) {
		doOnLayout {
			val width = customWidth ?: width.takeIf { aspectRatio != null } ?: ViewGroup.LayoutParams.WRAP_CONTENT
			val height = customHeight ?: aspectRatio?.let { width.div(aspectRatio).toInt() }
			?: ViewGroup.LayoutParams.WRAP_CONTENT
			setLayoutSize(width, height)
		}
	}
}
