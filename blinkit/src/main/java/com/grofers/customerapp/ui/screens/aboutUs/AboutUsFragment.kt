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


class AboutUsFragment : BaseToolbarFragment<FragmentAboutUsBinding>() {


    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            AboutUsFragment().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getInitialScreenTitle(): String = ""

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentAboutUsBinding
        get() = FragmentAboutUsBinding::inflate

    var url: String? = null

    var title: String? = null

    override fun setup() {
        title = R.string.title_aboutUs.toString()
        title?.let { setScreenTitle(it) }
        initViews()
    }

    fun initViews() {
        binding.titleAboutUs.text = R.string.title_aboutUs.toString()
        binding.aboutUsVersion.text =
            getString(R.string.about_us_v) + NetworkConstants.HeaderValues.APP_VERSION_STRING
        binding.descAboutUs.text =
            ConfigCall.primaryConfigData?.appAboutUsText?.let { getHtmlText(it) }

        binding.relativePrivacyPolicy.setOnClickListener {
            val bundle = Bundle()
            bundle.putString(
                CommonLib.BundleConstants.URL,
                (activity as AboutUsActivity).remoteConfigUtils.privacyPolicyUrl
            )
            bundle.putString(
                CommonLib.BundleConstants.TITLE,
                getString(R.string.str_privacy_policty)
            )

            (activity as AboutUsActivity).loadFragment(
                bundle,
                AboutUsActivity.ID_ABOUT_US_DETAIL,
                "privacy_policy"
            )
        }

        binding.relativeTermsConditions.setOnClickListener {
            val bundle = Bundle()
            bundle.putString(
                CommonLib.BundleConstants.URL,
                (activity as AboutUsActivity).remoteConfigUtils.termsAndConditionsUrl
            )
            bundle.putString(
                CommonLib.BundleConstants.TITLE,
                getString(R.string.str_terms_conditions)
            )
            (activity as AboutUsActivity).loadFragment(
                bundle,
                AboutUsActivity.ID_ABOUT_US_DETAIL,
                "terms&Condition"
            )
        }
    }
}