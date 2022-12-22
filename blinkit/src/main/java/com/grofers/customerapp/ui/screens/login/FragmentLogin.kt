package com.grofers.customerapp.ui.screens.login

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.location.Location
import android.net.Uri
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
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.blinkitCommonsKit.utils.extensions.getQueryParams
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.google.android.gms.auth.api.credentials.Credential
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.ui.screens.support.utils.Constants.B_IN_Z
import com.grofers.customerapp.ui.screens.support.utils.Constants.CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.DEEPLINK_SOURCE
import com.grofers.customerapp.ui.screens.support.utils.Constants.TOKEN
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CONTENT_PROVIDER_LOGIN_BUTTON
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_LOGIN_CONSENT_SCREEN
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_SHOW_LOGIN_BUTTON
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZTOKEN
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.LoginSignUpUtils.RC_HINT
import com.grofers.customerapp.utils.LoginSignUpUtils.fetchLoginHints
import com.grofers.customerapp.utils.LoginSignUpUtils.getIndianMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isSimCardPresent
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidIndiaMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidMobile
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.grofers.quickdelivery.service.store.appsFlyer.selectors.getAppsFlyerDeeplinkState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.atoms.drawables.SushiIconDrawable
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.utils.setIconData
import kotlinx.coroutines.flow.collectLatest


class FragmentLogin : BaseFragment<BFragmentLoginBinding>(), View.OnClickListener {
    private var isPhoneInputFocused = false
    private var mPhone = CommonLib.EMPTY_STRING
    private var loginVM: LoginVM? = null

    private val source by lazy {
        arguments?.getString(CommonLib.BundleConstants.SOURCE)
    }

    private val queryParams by lazy {
        arguments?.getSerializable(CommonLib.BundleConstants.QUERY_PARAMS) as? HashMap<*, *>
    }

    private var clientId: String? = null

    private val zomatoConsentScreenLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.getStringExtra(TOKEN)?.takeIf { it.isNotBlank() }?.let {
                    if (queryParams?.get(DEEPLINK_SOURCE) == B_IN_Z) {
                        detectLocation()
                        setupLoginBottomSheet(it)
                    } else {
                        loginVM?.verifyZlogin(it, null)
                    }
                } ?: run {
                    loginVM?.setButtonLoader(false)
                    activity.showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
                }
            } else if (result.resultCode == Activity.RESULT_CANCELED) {
                loginVM?.setButtonLoader(false)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        unpackBundle(arguments)
        (activity as? ActivityLogin)?.window?.statusBarColor = resources.getColor(R.color.GRO9)
        clientId = queryParams?.get(CLIENT_ID) as? String
        getZToken(queryParams?.get(DEEPLINK_SOURCE) as? String)
    }

    private fun unpackBundle(bundle: Bundle?) {
        mPhone = bundle?.getString(CommonLib.BundleConstants.PHONE, CommonLib.EMPTY_STRING)
            ?: CommonLib.EMPTY_STRING
    }

    private fun setupView() {
        val screenWidth = CommonLib.getScreenWidth(context)
        binding.imageViewLogin.layoutParams.width = screenWidth
        binding.imageViewLogin.layoutParams.height = screenWidth
        LoginSignUpUtils.setClickableTermsOnTextView(
            requireContext(),
            binding.textMainTermsContainer,
            ResourceUtils.getString(R.string.login_terms),
            (context as? ActivityLogin)?.remoteConfigUtils
        )
        binding.zButton.setButtonData(ButtonData().apply {
            text = ResourceUtils.getString(R.string.z_login_text)
            type = ButtonType.SOLID
            size = ButtonSize.LARGE
            bgColor = ColorData(type = ColorName.RED, tint = VariationType.VARIATION_500)
        })
        binding.zButton.showLoader(false)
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
                    if (queryParams?.get(DEEPLINK_SOURCE) != B_IN_Z) {
                        detectLocation()
                    }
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

    override fun onResume() {
        super.onResume()
        setupZButton()
    }

    private fun detectLocation() {
        if (source == LoginEntrySource.APP_LAUNCH.name ) {
            (activity as? ActivityLogin)?.detectLocation(object :
                DeviceLocationResultCallback {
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
            }, LocationUpdateType.ONE_SHOT)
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
                R.id.z_button -> {
                    onZButtonClicked()
                    return
                }
                R.id.truecaller_button -> {
                    if (isTrueCallerPresent()) {
                        getTruecallerSdkManager()?.onTrueCallerClicked(requireActivity())
                    }
                    return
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
        binding.zButton.setOnClickListener(this)
        binding.skipLogin.setOnClickListener(this)
        binding.backButton.setOnClickListener(this)
        binding.inputPhone.setOnFocusChangeListener { v, event ->
            if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && isSimCardPresent(
                    mContext
                ) && !LoginSignUpUtils.isPhoneHintShown
            ) {
                LoginSignUpUtils.isPhoneHintShown = true
                fetchLoginHints(this)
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
                setOnClickListener {
                    text.clear()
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

    private fun setupZButton() {
        if (!BuildConfig.DEBUG && (activity as? ActivityLogin)?.remoteConfigUtils?.isLoginWithZEnabled == true) {
            val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
            val canZomatoAppHandleLoginConsent =
                activity?.packageManager?.let { intent.resolveActivity(it) } != null
            var isUserLoggedInOnZomato = false
            val cursor = activity?.contentResolver?.query(
                Uri.parse(ZOMATO_CONTENT_PROVIDER_LOGIN_BUTTON),
                arrayOf(ZOMATO_SHOW_LOGIN_BUTTON),
                null,
                null,
                null
            )

            cursor?.let {
                if (it.moveToFirst()) {
                    // A MatrixCursor is returned by ZomatoDataContentProvider
                    isUserLoggedInOnZomato = it.getString(0).toBooleanStrictOrNull() ?: false
                }
                it.close()
            }
            if (canZomatoAppHandleLoginConsent && isUserLoggedInOnZomato) {
                // Visibility of button is checked as not visible here because at the time of rendering,
                // the button is in gone state and we change the visibility here, when this method is called again
                // from onResume this code will not execute since the button is in Visible state now
                if (binding.zButton.visibility != View.VISIBLE) {
                    ImpressionAnalytics.viewShown(
                        hashMapOf(
                            Pair(
                                Constants.EVENT_NAME,
                                EventConstants.Key.Login.ZOMATO_LOGIN_SHOWN
                            )
                        )
                    )
                }
                binding.zButton.visibility = View.VISIBLE
                binding.zGroup.visibility = View.VISIBLE
                return
            }
        }
        setDefaultScreen()
    }

    private fun setDefaultScreen() {
        binding.zGroup.visibility = View.GONE
        binding.zButton.visibility = View.INVISIBLE
        setupTrueCaller()
    }

    private fun setupTrueCaller() {
        if ((activity as? ActivityLogin)?.remoteConfigUtils?.isTrueCallerEnabled == true && isTrueCallerPresent() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && BuildConfig.FLAVOR != HostAppFlavor.LIT.flavor) {
            binding.truecallerSection.visibility = View.VISIBLE
        }
    }

    private fun isTrueCallerPresent(): Boolean {
        (activity as? ActivityLogin)?.let {
            return CommonLib.isPackageInstalled(
                getString(R.string.package_name_truecaller),
                mContext
            ) && getTruecallerSdkManager()?.getTruecallerSdkInstanceSafely(
                it,
                it,
                it.remoteConfigUtils
            )?.isUsable ?: false
        }
        return false
    }

    private fun onContinueClicked() {
        onGetOtpAction(null)
    }

    private fun onZButtonClicked() {
        if (NetworkUtils.isNetworkAvailable(activity)) {
            InteractionAnalytics.trackClick(
                hashMapOf(
                    Pair(
                        Constants.EVENT_NAME,
                        EventConstants.Key.Login.ZOMATO_LOGIN_CLICKED
                    ),
                    Pair(
                        EventConstants.Key.CTA_TEXT,
                        binding.zButton.button?.text
                    ),
                    Pair(
                        EventConstants.Key.ENTRY_SOURCE_ID,
                        HostAppType.BLINKIT.type
                    )
                )
            )
            val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
            intent.putExtra(CLIENT_ID, HostAppType.BLINKIT.type)
            binding.zButton.showLoader(true)
            zomatoConsentScreenLauncher.launch(intent)
        } else {
            activity.showGrofersToast(ResourceUtils.getString(R.string.emptycases_no_internet))
        }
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
        setupViewModel()
        setupListener()
        initListeners()
        setupEditTextView()
    }

    private fun getZToken(deeplinkEntrySource: String?) {
        if ((activity as? ActivityLogin)?.remoteConfigUtils?.isLoginWithZEnabled == true && deeplinkEntrySource == B_IN_Z) {
            val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
            intent.putExtra(CLIENT_ID, clientId)
            zomatoConsentScreenLauncher.launch(intent)
        }
    }


    private fun setupLoginBottomSheet(ztoken : String) {
        val bundle = Bundle()
        val extraParams: HashMap<String, Any?> = HashMap()
        extraParams[CLIENT_ID] = clientId
        extraParams[ZTOKEN] = ztoken
        bundle.putSerializable(
            CommonLib.BundleConstants.QUERY_PARAMS, extraParams
        )
        ZUserDetailsLoginBottomSheetFragment.newInstance(bundle).show(
            childFragmentManager,
            ZUserDetailsLoginBottomSheetFragment.Z_LOGIN_BOTTOM_SHEET_TAG
        )
    }

    private fun setupListener() {
        loginVM?.showLoader?.observe(this) {
            binding.zButton.showLoader(it)
        }
        loginVM?.verifyZloginLd?.observe(this) { verification: Verification? ->
            if (verification?.isVerified == true) {
                (activity as? VerifyPhoneCallback)?.let {
                    it.onSuccessResponse(
                        verification
                    )
                    it.trackLoginSuccessful(EventConstants.Key.Login.ZOMATO)
                }
            } else {
                loginVM?.setButtonLoader(false)
                activity.showGrofersToast(verification?.message)
            }
        }
        loginVM?.isErrorLd?.observe(this) {
            if (it) {
                activity.showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
            }
        }
        val deeplinkFlow = GlobalAppStore.getStore().subscribe(requireActivity()) {
            it.getAppsFlyerDeeplinkState().deeplink
        }.second
        lifecycleScope.launchWhenStarted {
            deeplinkFlow.collectLatest {
                it?.let { deeplink ->
                    if (deeplink.getDeeplinkHostPage() == BlinkitPageConstant.LOGIN) {
                        clientId = deeplink.getQueryParams()[CLIENT_ID]
                        val deeplinkSource = deeplink.getQueryParams()[DEEPLINK_SOURCE]
                        getZToken(deeplinkSource)
                        GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)
                    }
                }
            }
        }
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

