package com.grofers.customerapp.ui.screens.login

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.TelephonyManager
import android.text.*
import android.text.InputFilter.LengthFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.util.Supplier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.interfaces.StatusBarCallback
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.databinding.FragmentCompleteregBinding
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import java.util.regex.Pattern

class FragmentCompleteRegistration : BaseToolbarFragment<FragmentCompleteregBinding>() {
    private val LOG_TAG = FragmentCompleteRegistration::class.java.simpleName
    private val GROFERS_LOGIN_REGEX = "[0-9]{4}"
    private val ONE_TAP_LOGIN_REGEX = "[0-9]{6}"
    private val ARG_PHONE_NUMBER = "phone_number"
    private val ARG_SMS_SENT = "sms_sent"
    private val ARG_RESEND_OTP = "sms_sent"
    private val HIGHEST_PRIORITY = 999
    private val RESEND_OTP_TIME_SECONDS = 30
    private val OTP_LENGTH_6 = 6
    private val OTP_LENGTH_4 = 4
    private val ONE_TAP_OTP_LENGTH = 6
    private val GET_DATA_REQUEST = 1
    private val POST_DATA_REQEST = 2
    private val VERIFICATION_CODE_LENGTH = 4
    private var loginVM: LoginVM? = null
    protected var toolbar: Toolbar? = null
    private var parentActivity: AppCompatActivity? = null
    private var receiver: BroadcastReceiver? = null
    private var timer: CountDownTimer? = null
    private var mPhoneNumber: String? = null
    private var requestCode: String? = null
    private var referralCode: String? = null
    private var maxOtpLength = 4
    private var payableAmount = 0
    private var smsSent = false
    private var isResend = false
    private var oneTapOtpRequest = false
    private var isOTPAutoDetect = false
    private var verifyPhoneCallback: VerifyPhoneCallback? = null
    private var statusBarCallbackCallback: StatusBarCallback? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        unpackBundle(savedInstanceState)
        super.onViewCreated(view, savedInstanceState)
        setupView()
        setupViewModel()
        setClickListeners()
        setObserver()
    }

    fun setObserver(){
        loginVM?.verifyOtpLd?.observe(viewLifecycleOwner) { responseBody: Verification ->
            verifyPhoneCallback?.setReferralCode(referralCode)
            verifyPhoneCallback?.onSuccessResponse(responseBody)
            trackLoginSuccessful(EventConstants.Key.Login.OTP)
            if (!CommonLib.isUserVerifiedByServer(responseBody)) {
                binding.tvToastMessage.visibility = View.VISIBLE
                binding.tvToastMessage.text = responseBody.message
            }
        }
    }

    fun trackLoginSuccessful(loginMode: String) {
        val analyticMap = hashMapOf<String, Any?>()
        analyticMap["login_method"] = loginMode
        analyticMap["user_phone"] = PreferencesManager.get(
            CommonLib.SharedPrefsKeys.USER_PHONE,
            EventConstants.Value.DEFAULT_STRING
        )
        analyticMap["event_name"] = EventConstants.Key.Login.LOGIN_SUCCESSFUL
        InteractionAnalytics.trackAction(analyticMap)
    }

    fun setConfigureStatusBarCallback(statusBarCallback: StatusBarCallback) {
        this.statusBarCallbackCallback = statusBarCallback
    }

    private fun setupViewModel() {
        val supplier = Supplier { LoginVM(LoginRepo()) }
        if (activity != null) {
            loginVM = ViewModelProvider(
                requireActivity(),
                ViewModelProviderFactory(LoginVM::class.java, supplier)
            ).get(
                LoginVM::class.java
            )
        }
    }

    private fun unpackBundle(savedInstanceState: Bundle?) {
        val bundle = savedInstanceState ?: arguments
        if (bundle != null) {
            mPhoneNumber = bundle.getString(ARG_PHONE_NUMBER)
            smsSent = bundle.getBoolean(ARG_SMS_SENT, false)
            isResend = bundle.getBoolean(ARG_RESEND_OTP, false)
            payableAmount = bundle.getInt(CommonLib.BundleConstants.AMOUNT, 0)
            oneTapOtpRequest =
                bundle.getBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false)
            referralCode = bundle.getString(CommonLib.BundleConstants.REFERRAL_CODE)
        }
    }

    fun trackResendOtpClicked() {
        InteractionAnalytics.trackClick(hashMapOf(Pair(EventConstants.Key.PHONE_NUMBER, mPhoneNumber ?: EventConstants.Value.DEFAULT_STRING)))
    }

    private fun setupView() {
        parentActivity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        setHasOptionsMenu(true)
        binding.verificationMsgText.text = Html.fromHtml(resources.getString(R.string.otp_sent, mPhoneNumber))
        showKeyboard(binding.otpEditText)
        binding.otpEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i2: Int, i3: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i2: Int, i3: Int) {
                binding.progress.visibility = View.GONE
                if (charSequence.length == maxOtpLength) {
                    verifyOtp(binding.otpEditText.text.toString())
                }
            }

            override fun afterTextChanged(editable: Editable) {}
        })
        binding.otpEditText.setOnEditorActionListener { _, _, _ ->
            if (binding.otpEditText.text.toString().length == 4) {
                verifyOtp(binding.otpEditText.text.toString())
            }
            true
        }
    }

    private fun updateOtpTextLength() {
        val FilterArray = arrayOfNulls<InputFilter>(1)
        FilterArray[0] = LengthFilter(maxOtpLength)
        binding.otpEditText.filters = FilterArray
    }

    private fun setClickListeners() {
        binding.resendText.setOnClickListener {
            trackResendOtpClicked()
            initOtpRequest()
        }
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        if (activity is ActivityLogin) {
            parentActivity = activity
            verifyPhoneCallback = activity
        } else throw ClassCastException(activity.javaClass.simpleName + " is not parent activity of FragmentCompleteRegistration")
    }

    override fun onResume() {
        super.onResume()
        binding.otpEditText.setNumItems(4)
        val text = binding.otpEditText.text.toString()
        if (text.length in 1 until VERIFICATION_CODE_LENGTH) {
            showKeyboard(binding.otpEditText)
        }
        val telMgr =
            parentActivity?.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val mIsSimPresent = telMgr.simState == TelephonyManager.SIM_STATE_READY
        val code = requireArguments().getString(ActivityLogin.VERIFICATION_CODE)
        if (!TextUtils.isEmpty(code)) {
            verifyOtp(code)
        } else {
            if (mIsSimPresent) {
                registerFilter(IntentFilter("com.google.android.gms.auth.api.phone.SMS_RETRIEVED"))
            }
        }
        if (!smsSent || isResend) {
            initOtpRequest()
        }
    }

    private fun registerFilter(intentFilter: IntentFilter) {
        intentFilter.priority = HIGHEST_PRIORITY
        receiver = SmsListener()
        parentActivity?.registerReceiver(receiver, intentFilter)
    }

    override fun onPause() {
        hideKeyboard(binding.otpEditText)
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (receiver != null) {
            parentActivity?.unregisterReceiver(receiver)
        }
        if (timer != null) timer?.cancel()
    }

    override fun onSaveInstanceState(outstate: Bundle) {
        super.onSaveInstanceState(outstate)
        outstate.putBoolean(ARG_SMS_SENT, smsSent)
        outstate.putBoolean(ARG_RESEND_OTP, isResend)
        outstate.putString(ARG_PHONE_NUMBER, mPhoneNumber)
        outstate.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest)
        outstate.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount)
        outstate.putString(CommonLib.BundleConstants.REFERRAL_CODE, referralCode)
    }

    fun requestOtp() {
        startSmsRetriever()
        isResend = false
    }

    private fun startSmsRetriever() {
        val client = SmsRetriever.getClient(
            requireContext()
        )
        val task = client.startSmsRetriever()
        task.addOnSuccessListener {
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                initiateOtpRequest()
            }}
        task.addOnFailureListener { }
    }

    private fun initiateOtpRequest() {
        requestNormalOtp()
    }

    private fun requestNormalOtp() {
        if (loginVM == null) return
        mPhoneNumber?.let { loginVM?.requestOtp(it) }
        loginVM?.requestOtpLd?.observe(viewLifecycleOwner) { (_, _, message1, isSuccess, isSmsSent, isNewOtpFormat) ->
            if (isSuccess) {
                showAToast(message1)
                smsSent = true
                maxOtpLength =
                    if (isNewOtpFormat) OTP_LENGTH_6 else if (oneTapOtpRequest) ONE_TAP_OTP_LENGTH else OTP_LENGTH_4
                updateOtpTextLength()
            }
            if (!isSuccess || !isSmsSent) {
                binding.progress.visibility = View.GONE
//                binding.progress.text = "unable to request verification code, please retry."
            } else {
                binding.progress.visibility = View.GONE
            }
        }
    }

    private fun verifyOtp() {
        verifyNormalOtp()
    }

    private fun verifyNormalOtp() {
        if (loginVM == null) return
        requestCode?.let { mPhoneNumber?.let { phoneNumber -> loginVM?.verifyOtp(it, phoneNumber) } }
    }

    private fun verifyOtp(otp: String?) {
        if (!TextUtils.isEmpty(otp)) {
            requestCode = otp
            verifyOtp()
        } else if (verifyVerificationCodeLength(binding.otpEditText.text.toString())) {
            requestCode = binding.otpEditText.text.toString().trim { it <= ' ' }
            verifyOtp()
        } else {
            binding.tvToastMessage.visibility = View.VISIBLE
            binding.tvToastMessage.text =
                "please enter a valid verification code of $maxOtpLength digits"
        }
    }

    fun verifyVerificationCodeLength(verificationCode: String): Boolean {
        return verificationCode.trim { it <= ' ' }.length == VERIFICATION_CODE_LENGTH
    }

    fun checkSenderNumberValid(senderNum: String?): Boolean {
        return if (senderNum == null) false else senderNum.contains("GROFRS") || senderNum.contains(
            "LOCODL"
        ) || senderNum.contains(
            "GROFER"
        ) || senderNum.contains("MOBIKW") || senderNum.contains("IPAYTM") || senderNum.contains("Paytm")
    }

    private fun initOtpRequest() {
        restartTimerForOTP()
        requestOtp()
    }

    private fun restartTimerForOTP() {
        binding.resendText.text = resources.getString(R.string.resend_otp_in)
        binding.resendText.setTextColor(resources.getColor(R.color.grey))
        binding.resendText.isEnabled = false
//        tvForward!!.visibility = View.GONE
        timer = object : CountDownTimer(
            RESEND_OTP_TIME_SECONDS * CommonLib.MS_IN_SECOND,
            CommonLib.MS_IN_SECOND
        ) {
            @SuppressLint("StringFormatMatches")
            override fun onTick(millisLeft: Long) {

                if (isResumed) {
                    if (millisLeft / 1000 == 0L) {
                        binding.resendText.text = resources.getString(R.string.resend_sms)
                        context?.let{
                        binding.resendText.setTextColor(
                            ResourceThemeResolver.getThemedColorFromAttr(
                                it, R.attr.themeColor500)
                        )
                    }
                    } else {
                        binding.resendText.text =
                            resources.getString(R.string.resend_sms_in, millisLeft / 1000)
                    }
                    if (millisLeft < CommonLib.MS_IN_SECOND) onFinish() else {
                        binding.tvToastMessage.text =
                            String.format("%d sec", millisLeft / CommonLib.MS_IN_SECOND)
                    }
                }
            }

            override fun onFinish() {
                if (isResumed) {
                    binding.tvToastMessage.text = resources.getString(R.string.didnt_receive_code)
                    binding.tvToastMessage.setTextColor(resources.getColor(R.color.grofers_green))
                    binding.tvToastMessage.text = resources.getString(R.string.resend_otp)
                    binding.resendText.isEnabled = true
                }
//                tvForward!!.visibility = View.VISIBLE
            }
        }.start()
    }

    inner class SmsListener : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val bundle = intent.extras
            if (bundle != null) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION == intent.action) readSmsThroughRetriever(
                    bundle
                )
            }
        }

        private fun readSmsThroughRetriever(bundle: Bundle) {
            val status = bundle[SmsRetriever.EXTRA_STATUS] as Status?
            when (status?.statusCode) {
                CommonStatusCodes.SUCCESS -> {
                    val message = bundle[SmsRetriever.EXTRA_SMS_MESSAGE] as String?
                    if (!TextUtils.isEmpty(message)) {
                        val matcher =
                            Pattern.compile(if (oneTapOtpRequest) ONE_TAP_LOGIN_REGEX else GROFERS_LOGIN_REGEX)
                                .matcher(message)
                        if (matcher.find()) {
                            requestCode = matcher.group().trim { it <= ' ' }
                            binding.otpEditText.setText(requestCode)
                            isOTPAutoDetect = true
                        } else {
                            binding.progress.visibility = View.GONE
                            if (context != null) {
//                                otpError.setText(StringUtils.getString(getContext(), R.string.cant_read_otp));
                            }
                        }
                    }
                }
                CommonStatusCodes.TIMEOUT -> {
                    // Waiting for SMS timed out (5 minutes)
                    binding.progress.visibility = View.GONE
                    if (context != null) {
//                        otpError.setText(StringUtils.getString(getContext(), R.string.request_timed_out));
                    }
                }
            }
        }
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentCompleteregBinding
        get() = FragmentCompleteregBinding::inflate

    override fun setup() {
        statusBarCallbackCallback?.update(
            QdStatusBarConfig(
                QdStatusBarConfig.StatusBarColorType.LIGHT,
                ResourceUtils.getColor(R.color.GRC9)
            )
        )
        return
    }

    override fun getInitialScreenTitle(): String = getString(R.string.otp_verification_title)

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.LoginRegistrationScreen.event
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return hashMapOf(Pair(Constants.PHONE_NUMBER, mPhoneNumber))
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.LoginRegistrationScreen
    }
}