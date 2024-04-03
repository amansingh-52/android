package com.grofers.customerapp.ui.screens.aboutUs

import android.os.Bundle
import android.view.LayoutInflater
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.ActivityAboutUsBinding
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.utils.FragmentTransitionUtil.getBackwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.zomato.ui.atomiclib.utils.runSafelyFragmentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AboutUsActivity: BaseActivity<ActivityAboutUsBinding>() {

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	companion object {

		const val ID_ABOUT_US = 100

		const val ID_ABOUT_US_DETAIL = 101

		private const val TAG_ABOUT_US = "about_us"

		fun getModel() = object: QDPageModel {
			override val clazz: Class<*>
				get() = AboutUsActivity::class.java
		}
	}

	override val bindingInflater: (LayoutInflater) -> ActivityAboutUsBinding
		get() = ActivityAboutUsBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		loadFragment(null, ID_ABOUT_US, TAG_ABOUT_US)
	}

	override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
		runSafelyFragmentActivity {
			when (fragmentId) {
				ID_ABOUT_US -> {
					val fragment = AboutUsFragment.newInstance(bundle)
					getBackwardAnimatedFragmentTransaction(supportFragmentManager)
						.replace(R.id.aboutus_container, fragment)
						.commit()
				}
				ID_ABOUT_US_DETAIL -> {
					bundle?.getString(CommonLib.BundleConstants.URL)?.let {
						ChromeCustomTab.openCustomTab(it, this, remoteConfigUtils = remoteConfigUtils)
					}
				}
				else -> {}
			}
		}
	}
}
