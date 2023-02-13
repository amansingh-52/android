package com.grofers.customerapp.ui.screens.login

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.util.Supplier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager.putLongNow
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager.putStringNow
import com.blinkit.blinkitCommonsKit.models.QdStatusBarConfig
import com.blinkit.blinkitCommonsKit.models.base.QDPageCustomModel
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.blinkit.blinkitCommonsKit.utils.enumValueOrNull
import com.blinkit.blinkitCommonsKit.utils.extensions.getQueryParams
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
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.ActivityLoginBinding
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
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.truecaller.android.sdk.ITrueCallback
import com.truecaller.android.sdk.TrueError
import com.truecaller.android.sdk.TrueProfile
import com.truecaller.android.sdk.TruecallerSDK
import com.zomato.chatsdk.chatuikit.helpers.hideKeyboard
import com.zomato.commons.helpers.ResourceUtils
import dagger.hilt.android.AndroidEntryPoint
import io.branch.referral.Branch
import java.io.Serializable

/**
 * Created by Abhi1 on 09/01/15.
 */
@AndroidEntryPoint
class ActivityLogin : BaseLocationActivity<ActivityLoginBinding>(),
    ButtonClickListener, ITrueCallback, VerifyPhoneCallback, StatusBarCallback, Provider {
    private val LOG_TAG = ActivityLogin::class.java.simpleName
    private val ID_TAKE_PHONE_NUMBER = 1
    private val ID_NU_LOGIN = 3
    private val ARG_IS_CALL_MADE = "call_made"
    private val ARG_PHONE_NUMBER = "phone_number"
    private val ARG_APICALL_COUNT = "api_call_count"
    private val DEFAULT_SLEEP_TIME = 2000L
    private val TAG_COMPLETE_REGISTRATION = "complete_registration"
    private val CALL_COUNT_LIMIT = 7
    private val ADDRESS_ACTIVITY = "address_activity"
    private val ACTIVITY_TO_OPEN = "activity_to_open"
    private val ARG_CURRENT_FRAGMENT_ID = "current_fragment_id"
    private val TAG_TAKE_PHONE_NUMBER = "take_phone_number"
    private val TRUECALLER_VERIFY_REQUEST = 1

    var smsSent = false
    private val trueCallerSdkManger by lazy {
        TruecallerSdkManager()
    }
    private var currentId = 0
    private var call = false
    private var phone: String? = null
    private var callCount = 0
    private var handler: Handler? = null
    private lateinit var runnable: Runnable
    private var oneTapOtpRequest = false
    private var payableAmount = 0
    private var verificationBundle: Bundle? = null
    private var bundle: Bundle? = null
    private var referralCode: String? = null
    private var redirectUrl: String? = null
    private var verification: Verification? = null
    private var isOpenedFromBackPress = false
    private lateinit var loginVM: LoginVM

    private val loginArgumentsModel by lazy {
        (intent.extras?.getSerializable(DEEPLINK_MODEL) as? LoginModel)
            ?: LoginModel(
                source = intent.extras?.get(CommonLib.BundleConstants.SOURCE) as? LoginEntrySource,
                clientId = intent.extras?.get(CLIENT_ID) as? String,
                deeplinkSource = intent.extras?.get(DEEPLINK_SOURCE) as? String,
                intentDeeplink = intent.extras?.get(INTENT_DEEPLINK) as? String
            )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupViewModel()
        if (savedInstanceState == null) {
            currentId = -1
            smsSent = false
            call = false
            callCount = 0
            if (intent != null) {
                bundle = Bundle()
                oneTapOtpRequest =
                    intent.getBooleanExtra(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false)
                payableAmount = intent.getIntExtra(CommonLib.BundleConstants.AMOUNT, 0)
                referralCode = intent.getStringExtra(CommonLib.BundleConstants.REFERRAL_CODE)
                redirectUrl = intent.getStringExtra(CommonLib.BundleConstants.REDIRECT_DEEPLINK)
                bundle?.putString(CommonLib.BundleConstants.REFERRAL_CODE, referralCode)
                bundle?.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount)
                bundle?.putString(
                    CommonLib.BundleConstants.SOURCE,
                    loginArgumentsModel?.source?.toString()
                )
                bundle?.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest)
                var isReferralFlowEnabled = false
                isReferralFlowEnabled = isReferralFlowEnabled || !TextUtils.isEmpty(referralCode)
                bundle?.putBoolean(
                    CommonLib.BundleConstants.IS_REFERRAL_FLOW_ENABLED,
                    isReferralFlowEnabled
                )
                val extraParams: HashMap<String, Any?> = HashMap()
                loginArgumentsModel.intentDeeplink?.let{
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
                    CommonLib.BundleConstants.QUERY_PARAMS,
                    extraParams
                )
            }
            openLoginFragment(bundle)
        } else {
            oneTapOtpRequest =
                savedInstanceState.getBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false)
            payableAmount = savedInstanceState.getInt(CommonLib.BundleConstants.AMOUNT, 0)
            currentId = savedInstanceState.getInt(ARG_CURRENT_FRAGMENT_ID)
            call = savedInstanceState.getBoolean(ARG_IS_CALL_MADE)
            phone = savedInstanceState.getString(ARG_PHONE_NUMBER)
            callCount = savedInstanceState.getInt(ARG_APICALL_COUNT)
            if (call) makeApiCall()
        }
        handler = Handler()
        runnable = Runnable { makeApiCall() }
        trueCallerSdkManger.initTruecaller(this, this, remoteConfigUtils)
        setResult(CODE_UPDATE_COLORS)
    }

    private fun setupViewModel() {
        val supplier = Supplier { LoginVM(LoginRepo()) }
        loginVM = ViewModelProvider(
            this,
            ViewModelProviderFactory(LoginVM::class.java, supplier)
        ).get(
            LoginVM::class.java
        )
    }

    private fun openLoginFragment(bundle: Bundle?) {
        val fragmentLogin = FragmentLogin()
        fragmentLogin.arguments = bundle
        supportFragmentManager.beginTransaction()
            .add(R.id.login_container, fragmentLogin, FragmentLogin.TAG).commit()
    }

    override fun trackLoginSuccessful(loginMode: String) {
        val analyticMap = hashMapOf<String, Any?>()
        analyticMap["login_method"] = loginMode
        analyticMap["user_phone"] = PreferencesManager.get(
            CommonLib.SharedPrefsKeys.USER_PHONE,
            EventConstants.Value.DEFAULT_STRING
        )
        analyticMap["event_name"] = EventConstants.Key.Login.LOGIN_SUCCESSFUL
        InteractionAnalytics.trackAction(analyticMap)
    }

    public override fun onResume() {
        super.onResume()
        fragmentContainerID = R.id.login_container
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
        if (::loginVM.isInitialized) {
            phone?.let { loginVM.verifyUser(it) }
            loginVM.verifyUserLd.observe(this) { verification: Verification ->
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
                            verification.user?.id.toString()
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
    }

    private fun saveUserDataInSharedPreferences(verification: Verification) {
        val userId = verification.user?.id
        val name = verification.user?.name
        val phone = verification.user?.phone
        val walletId = verification.user?.walletId
        putStringNow(
            NetworkConstants.Headers.ACCESS_TOKEN, verification.accessToken
        )
        userId?.let {
            putLongNow(CommonLib.SharedPrefsKeys.USER_ID, it)
        }
        putStringNow(CommonLib.SharedPrefsKeys.USER_NAME, name)
        putStringNow(CommonLib.SharedPrefsKeys.USER_PHONE, phone)
        walletId?.let {
            putLongNow(
                CommonLib.SharedPrefsKeys.WALLET_ID, it
            )
        }
    }

    private fun finishActivityWithSuccess(verification: Verification) {
        if (!TextUtils.isEmpty(redirectUrl)) {
//            deeplinkAction.performAction(this, redirectUrl, null);
        } else {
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
                CommonLib.BundleConstants.FETCH_CONFIG_STATE,
                when (loginArgumentsModel.source) {
                    LoginEntrySource.APP_LAUNCH -> FetchConfigState.ONBOARDING_LOGIN
                    else -> FetchConfigState.PROFILE_LOGIN
                }
            )
            setResult(RESULT_OK, intent)
        }
        finish()
    }

    private fun makeApiCall() {
        if (checkCallCountLimit(callCount)) {
            if (!oneTapOtpRequest) verifyUser()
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
                isOpenedFromBackPress = true
                hideKeyboard(this)
                loadFragment(verificationBundle, ID_NU_LOGIN, TAG_TAKE_PHONE_NUMBER)
            }
            loginArgumentsModel?.source == LoginEntrySource.APP_LAUNCH -> {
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
                if (canHandleFragmentTransaction()) {
                    val fragment = FragmentLogin()
                    phone?.let { bundle?.putString(CommonLib.BundleConstants.PHONE, it) }
                    fragment.arguments = bundle
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.login_container, fragment, tag).commit()
                }
            }
            ID_COMPLETE_REGISTRATION -> {
                if (canHandleFragmentTransaction()) {
                    verificationBundle = bundle
                    val fragment = FragmentCompleteRegistration()
                    fragment.setConfigureStatusBarCallback(this)
                    bundle?.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount)
                    bundle?.putBoolean(
                        CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST,
                        oneTapOtpRequest
                    )
                    fragment.arguments = bundle
                    getForwardAnimatedFragmentTransaction(
                        supportFragmentManager
                    ).replace(R.id.login_container, fragment, tag).commit()
                }
            }
            ID_ABOUT_US_DETAIL -> {
                if (canHandleFragmentTransaction()) {
                    val url = bundle?.getString(CommonLib.BundleConstants.URL)
                    url?.let {
                        ChromeCustomTab.openCustomTab(
                            url,
                            this,
                            remoteConfigUtils = remoteConfigUtils
                        )
                    }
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
        outState.putInt(ARG_APICALL_COUNT, callCount)
        outState.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest)
        outState.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount)
    }

    override fun onButtonClicked(view: View?) {}

    override fun onSuccessProfileShared(trueProfile: TrueProfile) {
        verifyTrueCaller(trueProfile)
    }

    override fun onFailureProfileShared(trueError: TrueError) {
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({
            if (trueError.errorType == TrueError.ERROR_TYPE_NETWORK) {
                val bundle = Bundle()
                bundle.putInt(
                    CommonLib.BundleConstants.API_CALL_ID,
                    TRUECALLER_VERIFY_REQUEST
                )
                showGrofersToast(getString(R.string.emptycases_no_internet))
            } else if (trueError.errorType == TrueError.ERROR_TYPE_CONTINUE_WITH_DIFFERENT_NUMBER) {
                supportFragmentManager.findFragmentByTag(FragmentLogin.TAG)
                    ?.takeIf { it.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) }?.let {
                        (it as? FragmentLogin)?.showKeyboardAndFocusInputPhone()
                    }
            } else if (trueError.errorType == TrueError.ERROR_TYPE_TRUESDK_TOO_OLD) {
                showGrofersToast(getString(R.string.truecaller_not_updated))
            } else if (trueError.errorType != TrueError.ERROR_TYPE_USER_DENIED && trueError.errorType != TrueError.ERROR_TYPE_UNAUTHORIZED_USER) {
                showGrofersToast(getString(R.string.truecaller_login_error_message))
            }

        }, 0)
    }

    override fun onVerificationRequired(error: TrueError?) {
        if (error != null) {
            onFailureProfileShared(error)
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && lifecycle.currentState.isAtLeast(
                Lifecycle.State.STARTED
            )
        )
            if (trueCallerSdkManger.getTruecallerSdkInstanceSafely(this, this, remoteConfigUtils)
                    .onActivityResultObtained(this, requestCode, resultCode, data)
            )
                return
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun verifyTrueCaller(trueProfile: TrueProfile) {
        loginVM.verifyTruecaller(trueProfile.payload, trueProfile.signature)
        loginVM.verifyTruecallerLd.observe(this) { verification: Verification? ->
            onSuccessResponse(
                verification
            )
            trackLoginSuccessful(EventConstants.Key.Login.TRUECALLER)
        }
    }

    override fun onSuccessResponse(verification: Verification?) {
        this.verification = verification
        verification?.let {
            if (CommonLib.isUserVerifiedByServer(it)) {
                DeviceInfo.setUserAttributes(it.userAttributes)
                BaseFcmService.initFcm(this, true)
                Branch.getInstance().setIdentity(it.user?.id.toString())
                saveUserDataInSharedPreferences(it)
                if (loginArgumentsModel?.source == LoginEntrySource.ACCESS_TOKEN) {
                    AppRefreshHelper.triggerAppRefresh(
                        AppRefreshTrigger.ACCESS_TOKEN_REFRESH,
                        AppRefreshData(AppRefreshState.TRIGGERED)
                    )
                }
                BlinkitAnalyticsLibCommunicatorImpl.onAppLogin()
                BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
                    UserModel(
                        it.user?.id.toString()
                    )
                )
                QuickDeliveryLib.getQuickDeliveryCommunicator()
                    .refreshAccessToken(it.accessToken ?: "")
                it.user?.let { user ->
                    UserDetailsHelper.initUserDetails(
                        UserDetails(
                            ContactDetails(
                                user.phone ?: "",
                                ""
                            ),
                            user.name ?: ""
                        )
                    )
                }
                if (!TextUtils.isEmpty(it.message)) {
                    showGrofersToast(it.message)
                }
                LoginSignUpUtils.requiresLogin = false
                setResult(
                    RESULT_OK,
                    Intent().putExtra(
                        CommonLib.BundleConstants.FETCH_CONFIG_STATE,
                        when (loginArgumentsModel.source) {
                            LoginEntrySource.APP_LAUNCH -> FetchConfigState.ONBOARDING_LOGIN
                            else -> FetchConfigState.PROFILE_LOGIN
                        }
                    )
                )
                finish()
                DeeplinkHelper().handleDeeplinkPostLogin(this)
            } else {
                showGrofersToast(
                    ResourceUtils.getString(
                        R.string.verification_failed,
                        Toast.LENGTH_SHORT
                    )
                )
            }
        }
    }

    override fun setReferralCode(referralCode: String?) {
        this.referralCode = referralCode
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
                LOGIN_REQUEST_CODE,
                (params[CommonLib.BundleConstants.SOURCE] as? String)?.let {
                    enumValueOrNull<LoginEntrySource>(
                        it
                    )
                },
                params[CLIENT_ID] as? String,
                params[DEEPLINK_SOURCE] as? String
            )
        }
    }

    override val bindingInflater: (LayoutInflater) -> ActivityLoginBinding
        get() = ActivityLoginBinding::inflate

    override fun setup() {
        // no implementation required
    }

    override fun update(statusBarConfig: QdStatusBarConfig?) {
        statusBarConfig?.let { configureStatusBar(it, true) }
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            TruecallerSDK.clear()
        }
        super.onDestroy()
    }

    override fun <T> get(clazz: Class<T>): T? {
        return when {
            clazz == TruecallerSdkManager::class.java -> trueCallerSdkManger as? T?
            else -> null
        }
    }

}

data class LoginModel(
    override var requestCode: Int? = null,
    val source: LoginEntrySource?,
    val clientId: String? = null,
    val deeplinkSource: String? = null,
    val intentDeeplink: String? = null
) : Serializable, QDPageCustomModel() {
    override val clazz: Class<*>
        get() = ActivityLogin::class.java
}