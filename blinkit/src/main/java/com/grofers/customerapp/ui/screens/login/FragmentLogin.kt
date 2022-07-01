package com.grofers.customerapp.ui.screens.login

import android.app.Activity
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import com.blinkit.blinkitCommonsKit.base.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.google.android.gms.auth.api.credentials.Credential
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.blinkit.blinkitCommonsKit.common.constants.HostAppFlavor
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.utils.LoginSignUpUtils.RC_HINT
import com.grofers.customerapp.utils.LoginSignUpUtils.fetchLoginHints
import com.grofers.customerapp.utils.LoginSignUpUtils.getIndianMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isSimCardPresent
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidIndiaMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidMobile
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.quickDeliveryCrystalPage.base.Provider
import com.truecaller.android.sdk.TruecallerSDK
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.utils.setIconData

class FragmentLogin : BaseFragment<BFragmentLoginBinding>(), View.OnClickListener {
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
        binding.inputPhone.setSelection(0)
        binding.inputPhone.callOnClick()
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
        binding.termsOfService.setOnClickListener(this)
        binding.privacyPolicy.setOnClickListener(this)
        binding.inputPhone.setOnClickListener(this)
        binding.inputPhone.setOnFocusChangeListener { _, hasFocus ->
            if (!isPhoneInputFocused) {
                if (activity != null && hasFocus && !isPhoneInputFocused && isSimCardPresent(
                        mContext
                    )
                ) {
                    fetchLoginHints(this)
                    isPhoneInputFocused = true
                }
            }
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
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(editable: Editable?) {
                val enteredPhoneNumber = editable.toString()
                if (enteredPhoneNumber.length > CommonLib.PHONE_NUMBER_LENGTH) {
                    context?.showGrofersToast(getString(R.string.only_enter_ten_digits))
                    editable?.delete(
                        CommonLib.PHONE_NUMBER_LENGTH,
                        CommonLib.PHONE_NUMBER_LENGTH + 1
                    )
                }
            }
        })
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
        return context!= null && CommonLib.isPackageInstalled(getString(R.string.package_name_truecaller), mContext) &&
                TruecallerSDK.getInstance().isUsable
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

    fun showKeyboardAndFocusInputPhone() {
        showKeyboard(binding.inputPhone)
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

