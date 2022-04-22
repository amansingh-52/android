package com.grofers.customerapp.ui.screens.aboutUs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.databinding.FragmentAboutUsBinding
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.utils.HtmlTextStore.getHtmlText
import com.zomato.commons.helpers.ResourceUtils

class AboutUsFragment : BaseToolbarFragment<FragmentAboutUsBinding>() {
    
    override fun getInitialScreenTitle(): String = ResourceUtils.getString(R.string.title_aboutUs)
    
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentAboutUsBinding
        get() = FragmentAboutUsBinding::inflate
    
    override fun setup() {
        binding.titleAboutUs.text = getString(R.string.title_aboutUs)
        
        binding.aboutUsVersion.text = ResourceUtils.getString(
            R.string.about_us_v,
            NetworkConstants.HeaderValues.VERSION_STRING
        )
        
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
}