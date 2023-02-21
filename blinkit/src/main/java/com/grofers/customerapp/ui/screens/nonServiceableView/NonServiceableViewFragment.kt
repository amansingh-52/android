package com.grofers.customerapp.ui.screens.nonServiceableView

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.databinding.FragmentNonServiceViewBinding
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setTextData

class NonServiceableViewFragment : BaseFragment<FragmentNonServiceViewBinding>() {
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentNonServiceViewBinding
        get() = FragmentNonServiceViewBinding::inflate

    override fun setup() {
        initView()

        binding.selectLocation.setOnClickListener {
            activity?.let { it1 ->
                AddressUtils.openSearchAddressScreenFromDeeplink(
                    it1,
                    AddressSelectionType.SOURCE_FEED,
                    source = SearchAddressScreenSource.BASE_APP_NON_SERVICEABLE
                )
            }
        }
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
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
                    TextData(ResourceUtils.getString(R.string.not_available)),
                    textColorRes = com.zomato.ui.lib.R.color.sushi_black,
                )
            )
        }

        binding.tvNotAvailableMessage.apply {
            setTextData(
                ZTextData.create(
                    ZTextViewType.REGULAR_300,
                    TextData(ResourceUtils.getString(R.string.not_available_message)),
                    textColorRes = com.zomato.ui.lib.R.color.sushi_grey_700,
                )
            )
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle? = null) =
            NonServiceableViewFragment().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?> {
        return hashMapOf(
            Constants.LATITUDE to AddressAndLocationHelper.getCurrentLocation().latitude,
            Constants.LONGITUDE to AddressAndLocationHelper.getCurrentLocation().longitude,
        )
    }
}