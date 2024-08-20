package com.grofers.customerapp.ui.screens.login

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.blinkit.analytics.Analytics
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager.putLongNow
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager.putStringNow
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.QdStatusBarConfig
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.extensions.FragmentStackMethod.REPLACE
import com.blinkit.blinkitCommonsKit.utils.extensions.enumValueOrNull
import com.blinkit.blinkitCommonsKit.utils.extensions.getQueryParams
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.blinkit.crashmonitoring.CrashMonitoring
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.base.interfaces.StatusBarCallback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.POST_LOGIN_ACTIONS
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.ActivityLoginBinding
import com.grofers.customerapp.libraries.appsflyer.AppsflyerSdk
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk
import com.grofers.customerapp.ui.screens.login.interfaces.ButtonClickListener
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.ui.screens.support.utils.Constants.B_IN_Z
import com.grofers.customerapp.ui.screens.support.utils.Constants.CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.DEEPLINK_SOURCE
import com.grofers.customerapp.ui.screens.support.utils.Constants.INTENT_DEEPLINK
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.utils.FragmentTransitionUtil.getForwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.cart.InstantCartHelper
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.zomato.chatsdk.chatuikit.helpers.hideKeyboard
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.lifecycle.observeNullable
import dagger.hilt.android.AndroidEntryPoint

/**
 * Created by Abhi1 on 09/01/15.
 */
@AndroidEntryPoint
class ActivityLogin: BaseLocationActivity<ActivityLoginBinding>(), ButtonClickListener, VerifyPhoneCallback,
	StatusBarCallback {

	private val ID_NU_LOGIN = 3
	private val ARG_IS_CALL_MADE = "call_made"
	private val ARG_PHONE_NUMBER = "phone_number"
	private val ARG_COUNTRY_CODE= "country_code"
	private val ARG_APICALL_COUNT = "api_call_count"
	private val DEFAULT_SLEEP_TIME = 2000L
	private val CALL_COUNT_LIMIT = 7
	private val ARG_CURRENT_FRAGMENT_ID = "current_fragment_id"

	var smsSent = false
	private var currentId = 0
	private var call = false
	private var phone: String? = null
	private var countryCode: String? = null
	private var callCount = 0
	private var handler: Handler? = null
	private lateinit var runnable: Runnable
	private var bundle: Bundle? = null
	private var isSuccessResponseReceived = false

	private val loginVM by lazy {
		ViewModelProvider(this, ViewModelProviderFactory(LoginVM::class.java) {
			LoginVM(LoginRepo())
		})[LoginVM::class.java]
	}

	private val loginArgumentsModel by lazy {
		(intent.extras?.getSerializable(DEEPLINK_MODEL) as? LoginModel) ?: LoginModel(
			source = intent.extras?.get(CommonLib.BundleConstants.SOURCE) as? LoginEntrySource,
			clientId = intent.extras?.get(CLIENT_ID) as? String,
			deeplinkSource = intent.extras?.get(DEEPLINK_SOURCE) as? String,
			intentDeeplink = intent.extras?.get(INTENT_DEEPLINK) as? String
		)
	}

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		if (savedInstanceState == null) {
			currentId = -1
			smsSent = false
			call = false
			callCount = 0
			if (intent != null) {
				bundle = Bundle()
				bundle?.putString(CommonLib.BundleConstants.SOURCE, loginArgumentsModel.source?.toString())
				val extraParams: HashMap<String, Any?> = HashMap()
				loginArgumentsModel.intentDeeplink?.let {
					val deeplinkParams = it.getQueryParams()
					if (deeplinkParams[DEEPLINK_SOURCE] == B_IN_Z) {
						GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)
						extraParams[CLIENT_ID] = deeplinkParams[CLIENT_ID]
						extraParams[DEEPLINK_SOURCE] = deeplinkParams[DEEPLINK_SOURCE]
					}
				} ?: run {
					extraParams[CLIENT_ID] = loginArgumentsModel.clientId
					extraParams[DEEPLINK_SOURCE] = loginArgumentsModel.deeplinkSource
				}
				bundle?.putSerializable(
					CommonLib.BundleConstants.QUERY_PARAMS, extraParams
				)
			}
			openLoginFragment(bundle)
		} else {
			currentId = savedInstanceState.getInt(ARG_CURRENT_FRAGMENT_ID)
			call = savedInstanceState.getBoolean(ARG_IS_CALL_MADE)
			phone = savedInstanceState.getString(ARG_PHONE_NUMBER)
			countryCode = savedInstanceState.getString(ARG_COUNTRY_CODE)
			callCount = savedInstanceState.getInt(ARG_APICALL_COUNT)
			if (call) makeApiCall()
		}
		handler = Handler()
		runnable = Runnable { makeApiCall() }
		setResult(CODE_UPDATE_COLORS)
		handleThirdPartyLibraries(UserDetailsHelper.isInternationalUserFlowEnabled())
	}

	private fun openLoginFragment(bundle: Bundle?) {
		val fragmentLogin = FragmentLogin()
		fragmentLogin.arguments = bundle
		supportFragmentManager.beginTransaction().add(R.id.login_container, fragmentLogin, FragmentLogin.TAG).commit()
	}

	override fun trackLoginSuccessful(loginMode: String) {
		val analyticMap = hashMapOf<String, Any?>()
		analyticMap["login_method"] = loginMode
		analyticMap["user_phone"] = PreferencesManager.get(
			CommonLib.SharedPrefsKeys.USER_PHONE, EventConstants.Value.DEFAULT_STRING
		)
		analyticMap["event_name"] = EventConstants.Key.Login.LOGIN_SUCCESSFUL
		InteractionAnalytics.trackAction(analyticMap)
	}

	public override fun onResume() {
		super.onResume()
		if (call) {
			callCount = 0
			val handler = Handler()
			handler.postDelayed({ makeApiCall() }, DEFAULT_SLEEP_TIME)
		}
	}

	public override fun onPause() {
		super.onPause()
		if (::runnable.isInitialized) {
			handler?.removeCallbacks(runnable)
		}
	}

	private fun verifyUser() {
		call = false
		callCount++
		phone?.let { loginVM.verifyUser(it, countryCode.orEmpty())}
		loginVM.verifyUserLd.observeNullable(this) { verification: Verification ->
			if (verification.isVerified) {
				saveUserDataInSharedPreferences(verification)
				if (!TextUtils.isEmpty(verification.message)) {
					showGrofersToast(verification.message)
				}
				showGrofersToast(getString(R.string.logged_in_text))
				finishActivityWithSuccess(verification)
				BlinkitAnalyticsLibCommunicatorImpl.onAppLogin()
				BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
					UserModel(
						verification.user?.id.toString(), _androidId = DeviceInfo.getAndroidId()
					)
				)
				trackLoginSuccessful(EventConstants.Key.Login.OTP)
			} else {
				if (::runnable.isInitialized) {
					handler?.postDelayed(runnable, DEFAULT_SLEEP_TIME)
				}
			}
		}
	}

	private fun saveUserDataInSharedPreferences(verification: Verification) {
		putStringNow(NetworkConstants.Headers.ACCESS_TOKEN, verification.accessToken)
		verification.user?.id?.let { userId -> putLongNow(CommonLib.SharedPrefsKeys.USER_ID, userId) }
		putStringNow(CommonLib.SharedPrefsKeys.USER_NAME, verification.user?.name)
		putStringNow(CommonLib.SharedPrefsKeys.USER_PHONE, verification.user?.phone)
		putStringNow(CommonLib.SharedPrefsKeys.COUNTRY_CODE, verification.user?.countryCode)
		putStringNow(
			CommonLib.SharedPrefsKeys.IS_INTERNATIONAL_USER, (verification.user?.isInternational ?: false).toString()
		)
		verification.user?.walletId?.let { putLongNow(CommonLib.SharedPrefsKeys.WALLET_ID, it) }
		verification.user?.id?.toString()?.let {
			CrashMonitoring.FIREBASE.setUserId(it)
			Analytics.FIREBASE.setUserId(it)
			BlinkitCommonsKitInit.claritySdkHandler?.setUserId(it)
		}
	}

	private fun finishActivityWithSuccess(verification: Verification) {
		val bundle = Bundle()
		bundle.putParcelable(CommonLib.BundleConstants.USER, verification.user)
		val intent = Intent()
		intent.putExtras(bundle)
		intent.putExtra(
			CommonLib.BundleConstants.LOGIN_TYPE_KEY, getIntent().getIntExtra(
				CommonLib.BundleConstants.LOGIN_TYPE_KEY, -1
			)
		)
		intent.putExtra(
			CommonLib.BundleConstants.FETCH_CONFIG_STATE, when (loginArgumentsModel.source) {
				LoginEntrySource.APP_LAUNCH -> FetchConfigState.APP_LAUNCH_WITH_ONBOARDING_LOGIN
				else -> FetchConfigState.LOGIN
			}
		)
		setResult(RESULT_OK, intent)
		finish()
	}

	private fun makeApiCall() {
		if (checkCallCountLimit(callCount)) {
			verifyUser()
		} else {
			showGrofersToast("could not verify the number")
		}
	}

	fun checkCallCountLimit(callCount: Int): Boolean {
		return callCount < CALL_COUNT_LIMIT
	}

	override fun onBackPressed() {
		when {
			currentId == ID_COMPLETE_REGISTRATION -> {
				hideKeyboard(this)
				currentId = ID_NU_LOGIN
				supportFragmentManager.popBackStack()
			}
			loginArgumentsModel.source == LoginEntrySource.APP_LAUNCH -> {
				setResult(CODE_FINISH)
				finish()
			}
			else -> {
				super.onBackPressed()
			}
		}
	}

	override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
		super.loadFragment(bundle, fragmentId, tag)
		currentId = fragmentId
		when (fragmentId) {
			ID_NU_LOGIN -> {
				val fragment = FragmentLogin()
				phone?.let { bundle?.putString(CommonLib.BundleConstants.PHONE, it) }
				countryCode?.let { bundle?.putString(CommonLib.BundleConstants.COUNTRY_CODE, it) }
				fragment.arguments = bundle
				supportFragmentManager.openFragment(fragment, R.id.login_container, REPLACE, false, tag)
			}
			ID_COMPLETE_REGISTRATION -> {
				val fragment = FragmentCompleteRegistration()
				fragment.setConfigureStatusBarCallback(this)
				bundle?.putString(CommonLib.BundleConstants.SOURCE, loginArgumentsModel.source.toString())
				fragment.arguments = bundle
				getForwardAnimatedFragmentTransaction(
					supportFragmentManager
				).add(R.id.login_container, fragment, tag).addToBackStack(tag).commit()
			}
			ID_ABOUT_US_DETAIL -> {
				val url = bundle?.getString(CommonLib.BundleConstants.URL)
				url?.let {
					ChromeCustomTab.openCustomTab(
						url, this, remoteConfigUtils = remoteConfigUtils
					)
				}
			}/*
            CommonLib.ID_SERVER_ERROR ->
            CommonLib.ID_NO_INTERNET ->*/
			else -> throw UnsupportedOperationException("Fragment with id $fragmentId not found")
		}
	}

	public override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putInt(ARG_CURRENT_FRAGMENT_ID, currentId)
		outState.putBoolean(ARG_IS_CALL_MADE, call)
		outState.putString(ARG_PHONE_NUMBER, phone)
		outState.putString(ARG_COUNTRY_CODE, countryCode)
		outState.putInt(ARG_APICALL_COUNT, callCount)
	}

	override fun onButtonClicked(view: View?) {}

	override fun onSuccessResponse(verification: Verification?, loginMethod: String) {
		verification?.let {

			isSuccessResponseReceived = true

			if (CommonLib.isUserVerifiedByServer(it)) {
				// Do not move it's position
				if (it.user?.isInternational == true) {
					LocationHelper.clearLocationAndAddress()
					handleThirdPartyLibraries(true)
				} else {
					handleThirdPartyLibraries(false)
				}

				trackLoginSuccessful(loginMethod)
				DeviceInfo.setUserAttributes(it.userAttributes)

				BaseFcmService.initFcm(this, true)

				saveUserDataInSharedPreferences(it)
				BlinkitAnalyticsLibCommunicatorImpl.onAppLogin()
				BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
					UserModel(
						it.user?.id.toString(), _androidId = DeviceInfo.getAndroidId()
					)
				)
				QuickDeliveryLib.refreshAccessToken(
					accessToken = it.accessToken.orEmpty(), shouldTriggerAppRefresh = false
				)
				it.user?.let { user ->
					UserDetailsHelper.setUserDetails(
						UserDetails(
							ContactDetails(
								user.phone.orEmpty(), user.countryCode.orEmpty(), ""
							), user.name ?: "", user.isInternational
						)
					)
				}
				if (!TextUtils.isEmpty(it.message)) {
					showGrofersToast(it.message)
				}
				LoginSignUpUtils.requiresLogin = false
				val intent = Intent().apply {
					putExtra(
						CommonLib.BundleConstants.FETCH_CONFIG_STATE, when (loginArgumentsModel.source) {
							LoginEntrySource.APP_LAUNCH -> FetchConfigState.APP_LAUNCH_WITH_ONBOARDING_LOGIN
							else -> FetchConfigState.LOGIN
						}
					)

					putExtra(POST_LOGIN_ACTIONS, it.postLoginActions?.toTypedArray())
				}
				setResult(RESULT_OK, intent)
				InstantCartHelper.removeInstantCartData()
				finish()
				DeeplinkHelper.handleDeeplinkPostLogin()
			} else {
				showGrofersToast(
					ResourceUtils.getString(
						R.string.verification_failed
					)
				)
			}
		}
	}

	private fun handleThirdPartyLibraries(isInternationalUser: Boolean) {
		if (isInternationalUser) {
			ClevertapSdk.stop()
			AppsflyerSdk.stop()
		} else {
			ClevertapSdk.start()
			AppsflyerSdk.start()
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		if (isSuccessResponseReceived.not()){
			handleThirdPartyLibraries(UserDetailsHelper.isInternationalUserFlowEnabled())
		}
	}

	companion object {

		const val ID_COMPLETE_REGISTRATION = 2
		const val ID_ABOUT_US_DETAIL = 101
		const val VERIFICATION_CODE = "CODE"
		const val CODE_UPDATE_COLORS = 1001
		const val CODE_FINISH = 1002
		const val RESULT_LOGIN_SUCCESS = 1101
		private const val LOGIN_REQUEST_CODE = 1100

		fun getModel(params: Map<String, Any>): LoginModel {
			return LoginModel(
				LOGIN_REQUEST_CODE, (params[CommonLib.BundleConstants.SOURCE] as? String)?.let {
					enumValueOrNull(it)
				}, params[CLIENT_ID] as? String, params[DEEPLINK_SOURCE] as? String
			)
		}
	}

	override val bindingInflater: (LayoutInflater) -> ActivityLoginBinding
		get() = ActivityLoginBinding::inflate

	override fun update(statusBarConfig: QdStatusBarConfig?) {
		statusBarConfig?.let { configureStatusBar(it, true) }
	}
}

data class LoginModel(
	override var requestCode: Int? = null,
	val source: LoginEntrySource?,
	val clientId: String? = null,
	val deeplinkSource: String? = null,
	val intentDeeplink: String? = null
): QDPageModel, IRequestCodeProvider {

	override val clazz: Class<*>
		get() = ActivityLogin::class.java
}
