package com.grofers.customerapp.ui.screens.login

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager.putLongNow
import com.grofers.customerapp.common.preferences.PreferencesManager.putStringNow
import com.grofers.customerapp.databinding.ActivityLoginBinding
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.ui.screens.login.FragmentAboutUsDetail.Companion.newInstance
import com.grofers.customerapp.ui.screens.login.interfaces.ButtonClickListener
import com.grofers.customerapp.ui.screens.login.interfaces.NoResourceButtonClickCallback
import com.grofers.customerapp.ui.screens.login.interfaces.TrueClientCallback
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.utils.FragmentTransitionUtil.getForwardAnimatedFragmentTransaction
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.truecaller.android.sdk.ITrueCallback
import com.truecaller.android.sdk.TrueClient
import com.truecaller.android.sdk.TrueError
import com.truecaller.android.sdk.TrueProfile
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Created by Abhi1 on 09/01/15.
 */
@AndroidEntryPoint
class ActivityLogin : BaseLocationActivity<ActivityLoginBinding>(), NoResourceButtonClickCallback,
    ButtonClickListener, ITrueCallback, TrueClientCallback, VerifyPhoneCallback {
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

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils
    //
    //    @Inject
    //    public GrofersDatabaseManager grofersDatabaseManager;
    var smsSent = false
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
    private var mTrueClient: TrueClient? = null
    private var mTrueProfile: TrueProfile? = null
    private var referralCode: String? = null
    private var redirectUrl: String? = null
    private var verification: Verification? = null
    private var isOpenedFromBackPress = false
    private lateinit var loginVM: LoginVM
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
                bundle?.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest)
                var isReferralFlowEnabled = false
                isReferralFlowEnabled = isReferralFlowEnabled || !TextUtils.isEmpty(referralCode)
                bundle?.putBoolean(
                    CommonLib.BundleConstants.IS_REFERRAL_FLOW_ENABLED,
                    isReferralFlowEnabled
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
        mTrueClient = TrueClient(this, this)
        handler = Handler()
        runnable = Runnable { makeApiCall() }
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
        fetchDeviceLocation()
        val fragmentLogin = FragmentLogin()
        fragmentLogin.arguments = bundle
        supportFragmentManager.beginTransaction()
            .add(R.id.login_container, fragmentLogin, "Take Phone Number").commit()
    }

    private fun fetchDeviceLocation() {
//        detectLocation(
//            new DeviceLocation.DeviceLocationResultCallback() {
//                @Override
//                public void gotLocation(Location location) {
//                    CommonLib.onLocationChanged(
//                        grofersDatabaseManager,
//                        String.valueOf(location.getLatitude()),
//                        String.valueOf(location.getLongitude()),
//                        null,
//                        Address.SOURCE_GPS
//                    );
//                }
//
//                @Override
//                public void showLoader() {
//
//                }
//
//                @Override
//                public void hideLoader() {
//
//                }
//
//                @Override
//                public void failed() {
//
//                }
//            }
//            , DeviceLocation.LocationUpdateType.ONE_SHOT);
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

    public override fun onPostResume() {
        super.onPostResume()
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
                        showAToast(verification.message)
                    }
                    showAToast(getString(R.string.logged_in_text))
                    finishActivityWithSuccess(verification)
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
        putStringNow(
            NetworkConstants.Headers.ACCESS_TOKEN, verification.accessToken
        )
        userId?.let {
            putLongNow(
                CommonLib.SharedPrefsKeys.USER_ID, userId
            )
        }
        putStringNow(
            CommonLib.SharedPrefsKeys.USER_NAME, name
        )
        putStringNow(
            CommonLib.SharedPrefsKeys.USER_PHONE, phone
        )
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
            setResult(RESULT_OK, intent)
        }
        finish()
    }

    private fun makeApiCall() {
        if (checkCallCountLimit(callCount)) {
            if (!oneTapOtpRequest) verifyUser()
        } else {
            showAToast("could not verify the number")
        }
    }

    fun setPhone(phone: String?) {
        this.phone = phone
    }

    fun checkCallCountLimit(callCount: Int): Boolean {
        return callCount < CALL_COUNT_LIMIT
    }

    override fun onBackPressed() {
        if (currentId == ID_COMPLETE_REGISTRATION) {
            isOpenedFromBackPress = true
            loadFragment(verificationBundle, ID_NU_LOGIN, TAG_TAKE_PHONE_NUMBER)
        } else if (currentId == ID_ABOUT_US_DETAIL) {
            supportFragmentManager.popBackStack()
        } else {
            super.onBackPressed()
        }
    }

    override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
        super.loadFragment(bundle, fragmentId, tag)
        currentId = fragmentId
        when (fragmentId) {
            ID_NU_LOGIN -> {
                if (!isActivityDestroyed()) {
                    val fragment = FragmentLogin()
                    bundle?.putString(CommonLib.BundleConstants.PHONE, phone)
                    fragment.arguments = bundle
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.login_container, fragment, tag).commit()
                }
            }
            ID_COMPLETE_REGISTRATION -> {
                if (!isActivityDestroyed()) {
                    verificationBundle = bundle
                    val fragment = FragmentCompleteRegistration()
                    bundle?.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount)
                    bundle?.putBoolean(
                        CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST,
                        oneTapOtpRequest
                    )
                    fragment.arguments = bundle
                    getForwardAnimatedFragmentTransaction(
                        supportFragmentManager
                    )
                        .replace(R.id.login_container, fragment, tag).commit()
                }
            }
            ID_ABOUT_US_DETAIL -> {
                if (!isActivityDestroyed()) {
//                    UIUtils.hideKeyboard(this);
                    val fragment = newInstance(bundle)
                    getForwardAnimatedFragmentTransaction(
                        supportFragmentManager
                    )
                        .replace(R.id.login_container, fragment, tag).addToBackStack(tag)
                        .commit()
                } else {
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

    override fun noResourceButtonClicked(bundle: Bundle?) {
        val tag = bundle?.getInt(CommonLib.NoResourceConstants.TAG)
        when (tag) {
            CommonLib.ID_SERVER_ERROR, CommonLib.ID_NO_INTERNET -> {
                bundle.putString(ACTIVITY_TO_OPEN, intent.getStringExtra(ADDRESS_ACTIVITY))
                bundle.putString(VERIFICATION_CODE, null)
                if (bundle.getString(CommonLib.BundleConstants.PHONE) == null) {
                    loadFragment(bundle, ID_TAKE_PHONE_NUMBER, TAG_TAKE_PHONE_NUMBER)
                    if (bundle.getInt(CommonLib.BundleConstants.API_CALL_ID) == TRUECALLER_VERIFY_REQUEST) mTrueClient?.getTruecallerUserProfile(
                        this
                    )
                } else loadFragment(bundle, ID_COMPLETE_REGISTRATION, TAG_COMPLETE_REGISTRATION)
            }
        }
    }

    override fun onButtonClicked(view: View?) {}
    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onSuccesProfileShared(trueProfile: TrueProfile) {
        mTrueProfile = trueProfile
        verifyTruecaller(trueProfile)
    }

    override fun onFailureProfileShared(trueError: TrueError) {
        val handler = Handler()
        handler.postDelayed({
            if (trueError.errorType == TrueError.ERROR_TYPE_NETWORK) {
                val bundle = Bundle()
                bundle.putInt(CommonLib.BundleConstants.API_CALL_ID, TRUECALLER_VERIFY_REQUEST)
                loadFragment(bundle, CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET)
            } else if (trueError.errorType == TrueError.ERROR_TYPE_TRUESDK_TOO_OLD) showAToast(
                getString(R.string.truecaller_not_updated)
            ) else if (trueError.errorType != TrueError.ERROR_TYPE_USER_DENIED && trueError.errorType != TrueError.ERROR_TYPE_UNAUTHORIZED_USER) showAToast(
                getString(R.string.truecaller_login_error_message)
            )
        }, 0)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        mTrueClient?.let {
            if (it.onActivityResult(requestCode, resultCode, data))
                return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun verifyTruecaller(trueProfile: TrueProfile) {
        loginVM.verifyTruecaller(trueProfile.payload, trueProfile.signature)
        loginVM.verifyTruecallerLd.observe(this) { verification: Verification? ->
            onSuccessResponse(
                verification
            )
        }
    }

    override fun onSuccessResponse(verification: Verification?) {
        this.verification = verification
        verification?.let {
            if (CommonLib.isUserVerifiedByServer(it)) {
//            deviceInfo.setUserAttributes(verification.getUserAttributes());
                saveUserDataInSharedPreferences(it)
                if (!TextUtils.isEmpty(it.message)) {
                    showAToast(it.message)
                }
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    override fun setReferralCode(referralCode: String?) {
        this.referralCode = referralCode
    }

    override fun getTrueClient(): TrueClient? {
        return mTrueClient
    }

    override fun onPointerCaptureChanged(hasCapture: Boolean) {
        super.onPointerCaptureChanged(hasCapture)
    }

    override fun noResourceBackPressed() {}

    companion object {
        const val ID_COMPLETE_REGISTRATION = 2
        const val ID_ABOUT_US_DETAIL = 101
        const val VERIFICATION_CODE = "CODE"
    }

    override val bindingInflater: (LayoutInflater) -> ActivityLoginBinding
        get() = ActivityLoginBinding::inflate

    override fun setup() {

    }
}