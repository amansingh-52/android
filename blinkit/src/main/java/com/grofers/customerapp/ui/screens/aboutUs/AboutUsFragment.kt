package com.grofers.customerapp.ui.screens.aboutUs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.blinkit.blinkitCommonsKit.base.BaseViewModel
import com.blinkit.blinkitCommonsKit.common.helpers.HostAppConstantsHelper
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.databinding.FragmentAboutUsBinding
import com.grofers.customerapp.utils.HtmlTextStore.getHtmlText
import com.zomato.commons.helpers.ResourceUtils

class AboutUsFragment : BaseToolbarFragment<FragmentAboutUsBinding>() {
    
    override fun getInitialScreenTitle(): String = ResourceUtils.getString(R.string.title_aboutUs)
    
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentAboutUsBinding
        get() = FragmentAboutUsBinding::inflate
    
    override fun setup() {
        binding.titleAboutUs.text = getString(R.string.title_aboutUs)
        
        HostAppConstantsHelper.getAppVersion()?.name?.let {
            binding.aboutUsVersion.visibility = View.VISIBLE
            binding.aboutUsVersion.text = ResourceUtils.getString(
                R.string.about_us_v,
                it
            )
        } ?: run {
            binding.aboutUsVersion.visibility = View.GONE
        }
        
        binding.descAboutUs.text =
            ConfigCall.getAppPrimaryConfigData?.appAboutUsText?.let { getHtmlText(it) }
        
        binding.relativePrivacyPolicy.setOnClickListener {
            val bundle = Bundle()
            bundle.putString(
                CommonLib.BundleConstants.URL,
                (activity as AboutUsActivity).remoteConfigUtils.privacyPolicyUrl
            )
            (activity as AboutUsActivity).loadFragment(
                bundle,
                AboutUsActivity.ID_ABOUT_US_DETAIL,
                null
            )
        }
        
        binding.relativeTermsConditions.setOnClickListener {
            val bundle = Bundle()
            bundle.putString(
                CommonLib.BundleConstants.URL,
                (activity as AboutUsActivity).remoteConfigUtils.termsAndConditionsUrl
            )
            (activity as AboutUsActivity).loadFragment(
                bundle,
                AboutUsActivity.ID_ABOUT_US_DETAIL,
                null
            )
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            AboutUsFragment().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.AboutUs
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.AboutUs.event
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }
}