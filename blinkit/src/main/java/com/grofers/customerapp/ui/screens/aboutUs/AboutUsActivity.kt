package com.grofers.customerapp.ui.screens.aboutUs

import android.os.Bundle
import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.ActivityAboutUsBinding
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.utils.FragmentTransitionUtil.getBackwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.common.deeplink.QDPageModel
import com.grofers.quickdelivery.ui.screens.orderhistory.BlinkitOrderHistoryActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AboutUsActivity : BaseActivity<ActivityAboutUsBinding>() {
    
    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils
    
    companion object {
        const val ID_ABOUT_US = 100
        
        const val ID_ABOUT_US_DETAIL = 101
        
        private const val TAG_ABOUT_US = "about_us"

        fun getModel() = object : QDPageModel {
            override val clazz: Class<*>
                get() = AboutUsActivity::class.java
        }
    }
    
    override val bindingInflater: (LayoutInflater) -> ActivityAboutUsBinding
        get() = ActivityAboutUsBinding::inflate
    
    override fun setup() {
        loadFragment(null, ID_ABOUT_US, TAG_ABOUT_US)
    }
    
    override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
        if (!isActivityDestroyed() && !isActivityStopped && fragmentId == ID_ABOUT_US) {
            val fragment = AboutUsFragment.newInstance(bundle)
            getBackwardAnimatedFragmentTransaction(supportFragmentManager)
                .replace(R.id.aboutus_container, fragment)
                .commit()
        } else if (!isActivityDestroyed() && !isActivityStopped && fragmentId == ID_ABOUT_US_DETAIL) {
            val url = bundle?.getString(CommonLib.BundleConstants.URL)
            url?.let {
                ChromeCustomTab.openCustomTab(url, this)
            }
        }
    }
}