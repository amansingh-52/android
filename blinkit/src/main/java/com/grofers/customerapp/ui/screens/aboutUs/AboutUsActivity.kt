package com.grofers.customerapp.ui.screens.aboutUs

import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.FragmentManager
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.ActivityAboutUsBinding
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.FragmentAboutUsDetail
import com.grofers.customerapp.utils.FragmentTransitionUtil.getBackwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.FragmentTransitionUtil.getForwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.RemoteConfigUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AboutUsActivity : BaseActivity<ActivityAboutUsBinding>() {

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private lateinit var fragmentManager: FragmentManager
    private var currentId: Int = 0

    companion object {
        const val ID_ABOUT_US = 100
        const val ID_ABOUT_US_DETAIL = 101
        private const val ID_CURRENT_FRAGMENT_TAG = "current_fragment_tag"
        private const val TAG_ABOUT_US = "about_us"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            currentId = -1
        } else {
            currentId =
                savedInstanceState.getInt(ID_CURRENT_FRAGMENT_TAG)
        }
        super.onCreate(savedInstanceState)
    }

    override fun onBackPressed() {
        if (currentId == ActivityLogin.ID_ABOUT_US_DETAIL) {
            supportFragmentManager.popBackStack()
        } else {
            super.onBackPressed()
        }
    }

    override val bindingInflater: (LayoutInflater) -> ActivityAboutUsBinding
        get() = ActivityAboutUsBinding::inflate


    override fun setup() {
        fragmentManager = supportFragmentManager
        val bundle = Bundle()
        bundle.putString(CommonLib.BundleConstants.WEBVIEW_URL, getString(R.string.about_us_url))
        bundle.putString(CommonLib.BundleConstants.TITLE, getString(R.string.title_aboutUs))
        loadFragment(
            bundle, ID_ABOUT_US, TAG_ABOUT_US
        )
        // uriBuilder!!.appendPath("aboutus")
    }

    override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
        currentId = fragmentId
        if (!isActivityDestroyed() && fragmentId == ID_ABOUT_US) {
            if (!isActivityStopped) {
                val fragment = AboutUsFragment.newInstance(bundle)
                getBackwardAnimatedFragmentTransaction(fragmentManager)
                    .replace(R.id.aboutus_container, fragment)
                    .commit()
            } else {
                loadFragment(null, CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR)
            }
        } else if (!isActivityDestroyed() && fragmentId == ID_ABOUT_US_DETAIL) {
            if (!isActivityStopped) {
                val fragment = FragmentAboutUsDetail.newInstance(bundle)
                getForwardAnimatedFragmentTransaction(fragmentManager)
                    .replace(R.id.aboutus_container, fragment)
                    .commit()
            } else {
                loadFragment(null, CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR)
            }
        }
//        else if (!isActivityDestroyed() && fragmentId == CommonLib.ID_NO_INTERNET) fragmentManager.beginTransaction()
//            .replace(R.id.activity_blank_container, CommonLib.getNoInternetFragment(this), tag)
//            .commit() else if (!isActivityDestroyed() && fragmentId == CommonLib.ID_SERVER_ERROR) fragmentManager.beginTransaction()
//            .replace(R.id.activity_blank_container, CommonLib.getServerErrorFragment(this), tag)
//            .commitAllowingStateLoss()
    }

}