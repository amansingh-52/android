package com.grofers.customerapp.ui.screens.profile.views

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import com.blinkit.appupdate.core.interfaces.AppUpdateListener
import com.blinkit.blinkitCommonsKit.base.data.ScreenTransitionData
import com.blinkit.blinkitCommonsKit.base.ui.fragment.ViewBindingFragment
import com.blinkit.blinkitCommonsKit.base.ui.fragment.ViewBindingFragment.Companion.VIEW_PAGER_FRAGMENT
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.QDActivityModel
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.appupdate.InAppUpdateAnalyticsHelper
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.ActivityProfileBinding
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.interfaces.ILoginInteractor
import com.grofers.customerapp.ui.screens.login.interfaces.ILogoutInteractor
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.grofers.quickdelivery.config.constants.FetchConfigState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileActivity: ViewBindingActivity<ActivityProfileBinding>(), ILoginInteractor, ILogoutInteractor,
	AppUpdateListener by InAppUpdateAnalyticsHelper() {

	override val bindingInflater: (LayoutInflater) -> ActivityProfileBinding
		get() = ActivityProfileBinding::inflate

	private val getResultForPhoneVerification =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			when (result.resultCode) {
				Activity.RESULT_OK -> {
					setResult(RESULT_LOGIN_SUCCESSFUL, result.data)
					finish()
				}
				else -> {}
			}
		}

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		supportFragmentManager.openFragment(
			ProfileFragment.newInstance(intent.extras), binding.container.id
		)
	}

	override fun startActivityLogin(
		entrySource: LoginEntrySource
	) {
		getResultForPhoneVerification.launch(Intent(this, ActivityLogin::class.java).apply {
			action = intent.action
			data = intent.data
			putExtra(CommonLib.BundleConstants.SOURCE, entrySource)
		})
	}

	override fun onLogoutSuccessful(fetchConfigState: FetchConfigState) {
		setResult(
			RESULT_LOGOUT_SUCCESSFUL,
			Intent().putExtra(CommonLib.BundleConstants.FETCH_CONFIG_STATE, FetchConfigState.LOGOUT)
		)
		finish()
	}

	companion object {

		const val RESULT_LOGIN_SUCCESSFUL = 10
		const val RESULT_LOGOUT_SUCCESSFUL = 11
		private const val REQUEST_CODE = 1880

		fun getModel(params: Map<String, Any>): ProfileModel {
			return ProfileModel(
				REQUEST_CODE, (params[CommonLib.BundleConstants.SHOW_TOOLBAR] as? Boolean ?: true)
			)
		}
	}

	data class ProfileModel(
		override var requestCode: Int? = null, val showToolbar: Boolean? = null
	): QDActivityModel, IRequestCodeProvider {

		override val clazz: Class<*>
			get() = ProfileActivity::class.java

		override fun createFragmentInstance(isViewPagerFragment: Boolean, showLoader: Boolean?, screenTransitionData: ScreenTransitionData?): ViewBindingFragment<*> {
			return ProfileFragment.newInstance(Bundle().apply {
				putBoolean(VIEW_PAGER_FRAGMENT, true)
			})
		}
	}
}
