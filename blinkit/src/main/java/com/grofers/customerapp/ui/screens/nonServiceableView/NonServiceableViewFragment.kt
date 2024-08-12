package com.grofers.customerapp.ui.screens.nonServiceableView

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.blinkit.base.core.extensions.setButtonData
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.setClickAnimation
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.databinding.FragmentNonServiceViewBinding
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.zomato.android.zcommons.utils.setStatusBarColor
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setPaddingFromLayoutConfigData
import com.zomato.ui.atomiclib.utils.setTextData

class NonServiceableViewFragment: BaseFragment<FragmentNonServiceViewBinding>() {

	private val isInternationalUser by lazy {
		UserDetailsHelper.isInternationalUserFlowEnabled()
	}

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentNonServiceViewBinding
		get() = FragmentNonServiceViewBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		initView()

		binding.selectLocation.setOnClickListener { openSearchAddress() }
		binding.selectLocationTv.setOnClickListener { openSearchAddress() }
	}

	override fun getBaseViewModel(): BaseViewModel? {
		return null
	}

	override fun getScreenVisitMode(): ScreenVisitTrackMode {
		return ScreenVisitTrackMode.AUTO
	}

	override fun getScreenEventName(): String {
		return ScreenEventName.NonServiceableScreen.event
	}

	override fun getScreenType(): ScreenType {
		return ScreenType.NonServiceable
	}

	private fun initView() {
		binding.tvNotAvailableText.apply {
			setTextData(
				ZTextData.create(
					ZTextViewType.MEDIUM_500,
					TextData(getTitle()),
					textColorRes = com.zomato.ui.lib.R.color.sushi_black,
				)
			)
		}

		binding.tvNotAvailableMessage.apply {
			setTextData(
				ZTextData.create(
					ZTextViewType.REGULAR_300,
					TextData(getSubTitle()),
					textColorRes = com.zomato.ui.lib.R.color.sushi_grey_700,
				)
			)
		}

		if (isInternationalUser) {
			setStatusBarColor(activity, R.color.sushi_indigo_050)
			setSelectionButtonDatForInternationalNSA()
			binding.tvNotAvailableMessage.visibility = View.GONE
			binding.selectLocationTv.setClickAnimation(AnimationType.ALPHA_EFFECT)
		} else {
			setStatusBarColor(activity, R.color.sushi_color_white)
			binding.selectLocation.visibility = View.VISIBLE
		}
	}

	private fun getTitle(): String =
		if (isInternationalUser) ResourceUtils.getString(R.string.international_location_title) else ResourceUtils.getString(
			R.string.not_available
		)

	private fun getSubTitle(): String =
		if (isInternationalUser) ResourceUtils.getString(R.string.international_location_subtitle) else ResourceUtils.getString(
			R.string.not_available_message
		)

	private fun openSearchAddress() {
		activity?.let { it1 ->
			AddressUtils.openSearchAddressScreenFromDeeplink(
				it1, AddressSelectionType.SOURCE_FEED, source = SearchAddressScreenSource.BASE_APP_NON_SERVICEABLE
			)
		}
	}

	private fun setSelectionButtonDatForInternationalNSA() {
		binding.selectLocation.visibility = View.GONE
		binding.selectLocationTv.setButtonData(ButtonData().apply {
			text = ResourceUtils.getString(R.string.set_location)
			borderColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
			bgColor = ColorData(ColorName.WHITE, VariationType.VARIATION_700)
		}, defaultTextViewType = ZTextViewType.MEDIUM_400)

		val dimension24 = R.dimen.margin_24
		val dimension12 = R.dimen.margin_12

		binding.selectLocationTv.setPaddingFromLayoutConfigData(
			LayoutConfigData(
				paddingBottom = dimension12,
				paddingEnd = dimension24,
				paddingStart = dimension24,
				paddingTop = dimension12
			)
		)

		binding.root.setBackgroundColor(ResourceUtils.getColor(R.color.sushi_indigo_050))
		binding.noLocationImage.setImageResource(R.drawable.international_nsa)
	}

	companion object {

		@JvmStatic
		fun newInstance(bundle: Bundle? = null) = NonServiceableViewFragment().apply {
			arguments = bundle ?: Bundle()
		}
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?> {
		return hashMapOf(
			Constants.LATITUDE to AddressAndLocationHelper.getSelectedAppLocation().latitude,
			Constants.LONGITUDE to AddressAndLocationHelper.getSelectedAppLocation().longitude,
		)
	}
}
