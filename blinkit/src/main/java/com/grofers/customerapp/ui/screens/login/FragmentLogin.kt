package com.grofers.customerapp.ui.screens.login

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import com.blinkit.blinkitCommonsKit.base.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.common.constants.HostAppFlavor
import com.google.android.gms.auth.api.credentials.Credential
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.LoginSignUpUtils.RC_HINT
import com.grofers.customerapp.utils.LoginSignUpUtils.fetchLoginHints
import com.grofers.customerapp.utils.LoginSignUpUtils.getIndianMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isSimCardPresent
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidIndiaMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidMobile
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.quickDeliveryCrystalPage.base.Provider
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.sushilib.atoms.drawables.SushiIconDrawable
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.utils.setIconData
import payments.zomato.paymentkit.nativeotp.view.DottedUnderlineSpan


class FragmentLogin : BaseFragment<BFragmentLoginBinding>(), View.OnClickListener {
    private var mTrueClient: TrueClient? = null
    private var trueClientCallback: TrueClientCallback? = null
    private var isPhoneInputFocused = false
    private var mPhone = CommonLib.EMPTY_STRING

    private val source by lazy {
        arguments?.getString(CommonLib.BundleConstants.SOURCE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        unpackBundle(arguments)
        (activity as? ActivityLogin)?.window?.statusBarColor = resources.getColor(R.color.GRO9)
    }

    private fun unpackBundle(bundle: Bundle?) {
        mPhone = bundle?.getString(CommonLib.BundleConstants.PHONE, CommonLib.EMPTY_STRING)
            ?: CommonLib.EMPTY_STRING
    }

    private fun setupView() {
        val screenWidth = CommonLib.getScreenWidth(context)
        binding.imageViewLogin.layoutParams.width = screenWidth
        binding.imageViewLogin.layoutParams.height = screenWidth
        setClickableTermsOnTextView(
            binding.textMainTermsContainer,
            ResourceUtils.getString(R.string.login_terms)
        )
        source?.let {
            when (it) {
                LoginEntrySource.PROFILE.name -> {
                    binding.backButton.visibility = View.VISIBLE
                    binding.backButton.setIconData(
                        IconData(ResourceUtils.getString(R.string.qd_icon_font_back_arrow))
                    )
                    binding.skipLogin.visibility = View.GONE
                }
                LoginEntrySource.APP_LAUNCH.name -> {
                    binding.backButton.visibility = View.GONE
                    binding.skipLogin.visibility = View.VISIBLE
                    (activity as? ActivityLogin)?.detectLocation(object :
                        DeviceLocation.DeviceLocationResultCallback {
                        override fun gotLocation(location: Location?) {
                            location?.let {
                                LocationHelper.saveAddress(
                                    Address(
                                        lat = location.latitude,
                                        lon = location.longitude
                                    )
                                )
                            }
                        }
                    }, DeviceLocation.LocationUpdateType.ONE_SHOT)
                }
                else -> {
                    binding.backButton.visibility = View.VISIBLE
                    binding.backButton.setIconData(
                        IconData(ResourceUtils.getString(R.string.qd_icon_font_back))
                    )
                    binding.skipLogin.visibility = View.GONE
                }
            }
        }
    }

    private fun setupEditTextView() {
        if (mPhone != "") {
            binding.inputPhone.setText(mPhone)
        }
    }

    override fun onClick(v: View?) {
        v?.let {
            when (it.id) {
                R.id.continue_button -> {
                    onContinueClicked()
                }
                R.id.truecaller_button -> {
                    getTruecallerSdkManager()?.onTrueCallerClicked(requireActivity())
                }
                R.id.skip_login -> {
                    PreferencesManager.putBooleanNow(
                        CommonLib.SharedPrefsKeys.SHOW_ONBOARDING,
                        false
                    )
                    trackSkipLoginClicked()
                    if (source != LoginEntrySource.PROFILE.name) {
                        activity?.setResult(Activity.RESULT_OK)
                    }
                    activity?.finish()
                }
                R.id.terms_of_service -> {
                    val bundle = Bundle()
                    bundle.putString(
                        CommonLib.BundleConstants.URL,
                        (activity as? ActivityLogin)?.remoteConfigUtils?.termsAndConditionsUrl
                    )
                    (activity as? ActivityLogin)?.loadFragment(
                        bundle,
                        ID_ABOUT_US_DETAIL, null
                    )
                }
                R.id.privacy_policy -> {
                    val bundle = Bundle()
                    bundle.putString(
                        CommonLib.BundleConstants.URL,
                        (activity as? ActivityLogin)?.remoteConfigUtils?.privacyPolicyUrl
                    )
                    (activity as? ActivityLogin)?.loadFragment(
                        bundle,
                        ID_ABOUT_US_DETAIL, null
                    )
                }
                R.id.input_phone -> {
                    if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && isSimCardPresent(
                            mContext
                        )
                    ) {
                        fetchLoginHints(this)
                    } else {
                    }
                }
                R.id.back_button -> {
                    activity?.finish()
                }
                else -> {
                }
            }
        }
    }


    private fun initListeners() {
        binding.continueButton.setOnClickListener(this)
        binding.truecallerButton.setOnClickListener(this)
        binding.skipLogin.setOnClickListener(this)
        binding.backButton.setOnClickListener(this)
        binding.inputPhone.setOnTouchListener { v, event ->
            if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && isSimCardPresent(
                    mContext
                ) && !LoginSignUpUtils.isPhoneHintShown
            ) {
                LoginSignUpUtils.isPhoneHintShown = true
                fetchLoginHints(this)
            }
            true
        }
        binding.inputPhone.setOnEditorActionListener(TextView.OnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.inputPhone.clearFocus()
                onGetOtpAction(null)
                return@OnEditorActionListener true
            }
            false
        })
        binding.inputPhone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(editable: Editable?) {
                setCrossButtonVisibility(binding.inputPhone, editable)
                val enteredPhoneNumber = editable.toString();
                if (enteredPhoneNumber.length > CommonLib.PHONE_NUMBER_LENGTH) {
                    context?.showGrofersToast(getString(R.string.only_enter_ten_digits))
                    editable?.delete(
                        CommonLib.PHONE_NUMBER_LENGTH,
                        CommonLib.PHONE_NUMBER_LENGTH + 1
                    );
                }
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setCrossButtonVisibility(view: EditText, query: Editable?) {
        val iconData = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_cross_filled)
        )
        val show = !query.isNullOrEmpty()
        view.apply {
            if (show) {
                setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    SushiIconDrawable.Builder(requireContext())
                        .setIconChar(iconData.icon)
                        .setIconSize(ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16))
                        .build(),
                    null,
                )
                setOnTouchListener { v, event ->
                    if (event?.action == MotionEvent.ACTION_UP) {
                        if (event.rawX >= (v.right - (v as EditText).compoundDrawables[2].bounds.width())) {
                            v.setText("")
                            true;
                        }
                    }
                    false
                }
            } else {
                requestFocus()
                setOnTouchListener(null)
                setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
            }
        }
    }

    private fun trackSkipLoginClicked() {
        InteractionAnalytics.trackClick(
            hashMapOf(Pair(Constants.EVENT_NAME, EventConstants.Name.SKIP_LOGIN_CLICKED))
        )
    }

    private fun setupTrueCaller() {
        if (isTrueCallerPresent() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && BuildConfig.FLAVOR != HostAppFlavor.LIT.flavor) {
            binding.truecallerSection.visibility = View.VISIBLE
        }
    }

    private fun isTrueCallerPresent(): Boolean {
        return if (mContext != null) {
            CommonLib.isPackageInstalled(getString(R.string.package_name_truecaller), mContext)
        } else false
    }

    private fun onContinueClicked() {
        onGetOtpAction(null)
    }

    private fun onGetOtpAction(actionType: String?) {
        trackOtpTapped(actionType)
        startVerificationProcess()
    }

    private fun trackOtpTapped(actionType: String?) {
        val analyticsData = hashMapOf<String, Any?>()
        analyticsData[EventConstants.Key.PHONE_NUMBER] =
            binding.inputPhone.text.toString().trim { it <= ' ' }
        analyticsData[EventConstants.Key.Login.ACTION_TYPE] = actionType
        analyticsData["event_name"] = EventConstants.Key.Login.SEND_OTP_TAPPED
        InteractionAnalytics.trackAction(analyticsData)
    }


    private fun startVerificationProcess() {
        val bundle = Bundle()
        val mPhoneNumber: String = binding.inputPhone.text.toString().trim { it <= ' ' }
        val imm = requireContext().getSystemService(
            Activity.INPUT_METHOD_SERVICE
        ) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.inputPhone.windowToken, 0)
        if (isValidIndiaMobileNumber(mPhoneNumber)) {
            bundle.putString(CommonLib.BundleConstants.PHONE, mPhoneNumber)
            baseFragmentLoader?.loadFragment(
                bundle,
                ActivityLogin.ID_COMPLETE_REGISTRATION,
                "COMPLETE REGISTRATION"
            )
        } else {
            context?.showGrofersToast("Please enter a valid phone number of 10 digits")
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            RC_HINT -> {
                if (resultCode == Activity.RESULT_OK) {
                    val credential: Credential? = data?.getParcelableExtra(Credential.EXTRA_KEY)
                    if (isValidMobile(credential?.id!!.trim { it <= ' ' })) {
                        binding.inputPhone.setText(getIndianMobileNumber(credential.id.trim { it <= ' ' }))
                        binding.inputPhone.setSelection(binding.inputPhone.text?.length ?: 0)
                        onGetOtpAction(null)
                    } else {
                        context?.showGrofersToast("Please try again with a different mobile number")
                        binding.inputPhone.setSelection(binding.inputPhone.text?.length ?: 0)
                        showKeyboard(binding.inputPhone)
                    }
                } else {
                    showKeyboard(binding.inputPhone)
                    isPhoneInputFocused = true
                }
            }
            else -> {
                super.onActivityResult(requestCode, resultCode, data)
            }
        }
    }

    private fun setClickableTermsOnTextView(
        textView: TextView,
        terms: String,
    ) {
        val termsOfService = ResourceUtils.getString(R.string.terms)
        val privacyPolicy = ResourceUtils.getString(R.string.privacy_policy)
        val finalSpanBuilderStr = SpannableStringBuilder(terms)
        val cs1: ClickableSpan = getClickableSpan(
            (activity as? ActivityLogin)?.remoteConfigUtils?.termsAndConditionsUrl,
        )
        val cs2: ClickableSpan = getClickableSpan(
            (activity as? ActivityLogin)?.remoteConfigUtils?.privacyPolicyUrl
        )
        val dottedUnderlineSpan1 =
            DottedUnderlineSpan(
                ResourceUtils.getColor(R.color.sushi_grey_400),
                privacyPolicy,
                context
            )
        val dottedUnderlineSpan2 =
            DottedUnderlineSpan(
                ResourceUtils.getColor(R.color.sushi_grey_400),
                termsOfService,
                context
            )
        try {
            finalSpanBuilderStr.setSpan(
                cs1,
                terms.indexOf(privacyPolicy),
                terms.indexOf(privacyPolicy) + privacyPolicy.length,
                SpannableString.SPAN_INCLUSIVE_EXCLUSIVE
            )
            finalSpanBuilderStr.setSpan(
                dottedUnderlineSpan1,
                terms.indexOf(privacyPolicy),
                terms.indexOf(privacyPolicy) + privacyPolicy.length,
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE
            )
            finalSpanBuilderStr.setSpan(
                cs2,
                terms.indexOf(termsOfService),
                terms.indexOf(termsOfService) + termsOfService.length,
                SpannableString.SPAN_INCLUSIVE_EXCLUSIVE
            )
            finalSpanBuilderStr.setSpan(
                dottedUnderlineSpan2,
                terms.indexOf(termsOfService),
                terms.indexOf(termsOfService) + termsOfService.length,
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE
            )
        } catch (e: Exception) {
            ZCrashLogger.logAndPrintException(e)
        }
        textView.setText(finalSpanBuilderStr, TextView.BufferType.SPANNABLE)
        textView.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun getClickableSpan(
        url: String?,
    ): ClickableSpan {
        return object : ClickableSpan() {
            override fun onClick(widget: View) {
                val bundle = Bundle()
                bundle.putString(CommonLib.BundleConstants.URL, url)
                (activity as? ActivityLogin)?.loadFragment(
                    bundle,
                    ID_ABOUT_US_DETAIL, null
                )
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ResourceUtils.getColor(R.color.color_transparent)
                ds.bgColor = ResourceUtils.getColor(R.color.color_transparent)
            }
        }
    }

    companion object {
        const val ID_ABOUT_US_DETAIL = 101
        const val TAG = "Take Phone Number"
    }

    override fun setup() {
        setupView()
        initListeners()
        setupTrueCaller()
        setupEditTextView()
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BFragmentLoginBinding
        get() = BFragmentLoginBinding::inflate

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.LoginScreen.event
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.LoginScreen
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }
    private fun getTruecallerSdkManager(): TruecallerSdkManager? {
        return (activity as? Provider)?.get(TruecallerSdkManager::class.java)
    }
}

