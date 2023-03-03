package com.grofers.customerapp.ui.screens.login

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.graphics.Typeface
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
import android.view.ViewTreeObserver
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.util.Supplier
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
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
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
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
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants.Value.LOGIN_WITH_ZOMATO
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.ui.screens.login.utils.ControlFocusInsetsAnimationCallback
import com.grofers.customerapp.ui.screens.login.utils.RootViewDeferringInsetsCallback
import com.grofers.customerapp.ui.screens.login.utils.TranslateDeferringInsetsAnimationCallback
import com.grofers.customerapp.ui.screens.support.utils.Constants.BLINKIT_IN_ZOMATO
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
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.clipView
import com.zomato.ui.atomiclib.utils.getScreenWidth
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData
import kotlinx.coroutines.flow.collectLatest
import payments.zomato.setBottomMargin

class FragmentLogin : BaseFragment<BFragmentLoginBinding>(), View.OnClickListener {
    private var isPhoneInputFocused = false
    private var mPhone = CommonLib.EMPTY_STRING
    private var loginVM: LoginVM? = null
    private var lottieProgress = 0f
    private var onGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private var isKeyboardShown = false
    private var valueAnimator: ValueAnimator? = null

    private val source by lazy {
        arguments?.getString(CommonLib.BundleConstants.SOURCE)
    }

    private val queryParams by lazy {
        arguments?.getSerializable(CommonLib.BundleConstants.QUERY_PARAMS) as? HashMap<*, *>
    }

    private var clientId: String? = null

    private val isLoginWithZEnabled by lazy {
        !BuildConfig.DEBUG && (activity as? ActivityLogin)?.remoteConfigUtils?.isLoginWithZEnabled == true
    }

    private val zomatoConsentScreenLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.getStringExtra(TOKEN)?.takeIf { it.isNotBlank() }?.let {
                    loginVM?.verifyZlogin(it, null)
                } ?: run {
                    loginVM?.setButtonLoader(false)
                    activity.showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
                }
            } else if (result.resultCode == Activity.RESULT_CANCELED) {
                loginVM?.setButtonLoader(false)
            }
        }


    private val zomatoLoginBottomSheetLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.getStringExtra(TOKEN)?.takeIf { it.isNotBlank() }?.let {
                    detectLocation()
                    setupLoginBottomSheet(it)
                } ?: run {
                    activity.showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        unpackBundle(arguments)
        (activity as? ActivityLogin)?.window?.statusBarColor =
            resources.getColor(R.color.sushi_white)
        clientId = queryParams?.get(CLIENT_ID) as? String
        getZToken(queryParams?.get(DEEPLINK_SOURCE) as? String)
    }

    private fun unpackBundle(bundle: Bundle?) {
        mPhone = bundle?.getString(CommonLib.BundleConstants.PHONE, CommonLib.EMPTY_STRING)
            ?: CommonLib.EMPTY_STRING
    }

    private fun setupView() {
        clipView(binding.continueButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base), 0)
        clipView(binding.loginButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base), 0)
        setInactiveContinueButtonStyle()
        binding.lottie.layoutParams = ViewGroup.LayoutParams(
            getScreenWidth(), (getScreenWidth() / LOTTIE_ASPECT_RATIO).toInt()
        ).apply {
            (this as? ConstraintLayout.LayoutParams)?.let {
                topToTop = binding.root.id
            }
        }
        binding.tvHeader.setTextData(
            ZTextData.create(
                ZTextViewType.EXTRABOLD_800,
                TextData(
                    ResourceUtils.getString(R.string.login_intent),
                    color = ColorData(ColorName.BLACK, VariationType.VARIATION_500),
                    font = TextSizeData(
                        weight = FontName.EXTRA_BOLD,
                        size = VariationType.VARIATION_800
                    )
                )
            )
        )
        binding.loginSignup.setTextData(
            ZTextData.create(
                ZTextViewType.SEMIBOLD_400,
                TextData(
                    ResourceUtils.getString(R.string.login_signup_heading),
                    color = ColorData(ColorName.GREY, VariationType.VARIATION_900),
                    font = TextSizeData(
                        weight = FontName.SEMI_BOLD,
                        size = VariationType.VARIATION_400
                    )
                )
            )
        )
        LoginSignUpUtils.setClickableTermsOnTextView(
            requireContext(),
            binding.textMainTermsContainer,
            ResourceUtils.getString(R.string.login_terms),
            (context as? ActivityLogin)?.remoteConfigUtils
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
                    if (!(canFetchZToken() && shouldShowLoginBottomSheet(queryParams?.get(DEEPLINK_SOURCE) as? String))) {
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

    private fun shouldShowLoginBottomSheet(deeplinkEntrySource: String?) =
        deeplinkEntrySource == B_IN_Z || source == LoginEntrySource.APP_LAUNCH.name

    override fun onResume() {
        super.onResume()
        activity?.let {
            // to avoid the framework not fit the content view to the insets and just pass through the WindowInsetsCompat(keyboard) to the content view.
            WindowCompat.setDecorFitsSystemWindows(it.window, false)
        }
        binding.lottie.apply {
            progress = lottieProgress
            // added delay to avoid sudden jerk in lottie animation at starting when fragment comes to foreground
            postDelayed(
                {
                    resumeBgLottieAnimation()
                }, 200
            )
        }
        setupZButton()
    }

    private fun resumeBgLottieAnimation(){
        if(!isKeyboardShown && isInResumedState()){
            binding.lottie.resumeAnimation()
        }
    }

    override fun onPause() {
        super.onPause()
        binding.lottie.apply {
            pauseAnimation()
            lottieProgress = progress
        }
    }

    private fun detectLocation() {
        if (source == LoginEntrySource.APP_LAUNCH.name) {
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
                R.id.ic_cross -> {
                    binding.inputPhone.text.clear()
                    showKeyboardAndFocusInputPhone()
                }
                else -> {
                }
            }
        }
    }


    private fun initListeners() {
        binding.continueButton.setOnClickListener(this)
        binding.skipLogin.setOnClickListener(this)
        binding.backButton.setOnClickListener(this)
        binding.icCross.setOnClickListener(this)
        binding.inputPhone.setOnFocusChangeListener { v, event ->
            if (!isInResumedState()) {
                return@setOnFocusChangeListener
            }
            if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && isSimCardPresent(
                    mContext
                ) && !LoginSignUpUtils.isPhoneHintShown
            ) {
                binding.inputPhone.showSoftInputOnFocus = false
                LoginSignUpUtils.isPhoneHintShown = true
                fetchLoginHints(this)
            } else {
                binding.inputPhone.showSoftInputOnFocus = true
            }
        }
        binding.inputPhone.setOnEditorActionListener(TextView.OnEditorActionListener { v, actionId, _ ->
            if (!isInResumedState()) {
                return@OnEditorActionListener false
            }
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
                context?.let {
                    binding.inputPhone.typeface = if (p0.isNullOrEmpty()) {
                        getInputHintTypeface(it)
                    } else {
                        getInputTextTypeface(it)
                    }
                }

                if (p0 == null || p0.length != 10) {
                    setInactiveContinueButtonStyle()
                } else {
                    setActiveContinueButtonStyle()
                }
            }

            override fun afterTextChanged(editable: Editable?) {
                val enteredPhoneNumber = editable.toString()
                setCrossButtonVisibility(enteredPhoneNumber.length)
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

    private fun setCrossButtonVisibility(inputTextLength: Int) {
        binding.icCross.visibleIf(inputTextLength > 0)
    }

    private fun getInputTextTypeface(context: Context): Typeface {
        return Typeface.create(
            ResourceThemeResolver.getThemedFontFromAttr(
                context,
                R.attr.fontFamilySemiBold
            ), ResourceUtils.getColor(R.color.black)
        )
    }

    private fun getInputHintTypeface(context: Context): Typeface {
        return Typeface.create(
            ResourceThemeResolver.getThemedFontFromAttr(
                context,
                R.attr.fontFamilyMedium
            ), ResourceUtils.getColor(R.color.sushi_grey_600)
        )
    }

    private fun setActiveContinueButtonStyle() {
        binding.continueButton.roundedRectBgDrawableWithStrokeAndFeedback(
            backgroundColor = ResourceUtils.getColor(R.color.sushi_green_700),
            cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
            strokeColor = ResourceUtils.getColor(R.color.sushi_green_700),
            rippleColor = ResourceUtils.getColor(R.color.sushi_green_800)
        )
    }

    private fun setInactiveContinueButtonStyle() {
        binding.continueButton.roundedRectBgDrawableWithStrokeAndFeedback(
            backgroundColor = ResourceUtils.getColor(R.color.sushi_grey_500),
            cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
            strokeColor = ResourceUtils.getColor(R.color.sushi_grey_500),
            rippleColor = ResourceUtils.getColor(R.color.sushi_grey_600)
        )
    }

    private fun trackSkipLoginClicked() {
        InteractionAnalytics.trackClick(
            hashMapOf(Pair(Constants.EVENT_NAME, EventConstants.Name.SKIP_LOGIN_CLICKED))
        )
    }

    private fun canLoginWithZomato(): Boolean {
        try {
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
                    isUserLoggedInOnZomato =
                        it.getString(0).toBooleanStrictOrNull() ?: false
                }
                it.close()
            }
            return canZomatoAppHandleLoginConsent && isUserLoggedInOnZomato
        } catch (e: Exception) {
            ZCrashLogger.logAndPrintException(e)
        }
        return false
    }

    private fun canFetchZToken(): Boolean {
        return isLoginWithZEnabled && canLoginWithZomato()
    }

    private fun getZToken(deeplinkEntrySource: String?) {
        if (canFetchZToken() && shouldShowLoginBottomSheet(deeplinkEntrySource)) {
            if (clientId == null) {
                clientId = BLINKIT_IN_ZOMATO
            }
            val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
            intent.putExtra(CLIENT_ID, clientId)
            zomatoLoginBottomSheetLauncher.launch(intent)
        }
    }

    private fun setupZButton() {
        if (canFetchZToken()) {
            // Visibility of button is checked as not visible here because at the time of rendering,
            // the button is in gone state and we change the visibility here, when this method is called again
            // from onResume this code will not execute since the button is in Visible state now
            if (binding.loginButton.visibility != View.VISIBLE) {
                ImpressionAnalytics.viewShown(
                    hashMapOf(
                        Pair(
                            Constants.EVENT_NAME,
                            EventConstants.Key.Login.ZOMATO_LOGIN_SHOWN
                        )
                    )
                )
            }

            binding.loginButton.setOnClickListener {
                onZButtonClicked()
            }
            binding.loginButton.visibility = View.VISIBLE
            binding.middleText.visibility = View.VISIBLE
            binding.zHelpText.visibility = View.VISIBLE
            setBottomMargin(
                binding.continueButton,
                ResourceUtils.getDimension(R.dimen.sushi_spacing_base)
            )
            binding.loginButton.roundedRectBgDrawableWithStrokeAndFeedback(
                backgroundColor = ResourceUtils.getColor(R.color.sushi_red_500),
                cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
                strokeColor = ResourceUtils.getColor(R.color.sushi_red_500),
                rippleColor = ResourceUtils.getColor(R.color.sushi_red_600)
            )
            binding.loginButtonImage.setImageDrawable(ResourceUtils.getDrawable(R.drawable.zomato))
            return
        }
        setDefaultScreen()
    }

    private fun setDefaultScreen() {
        binding.middleText.visibility = View.GONE
        binding.loginButton.visibility = View.GONE
        setBottomMargin(binding.continueButton, ResourceUtils.getDimension(R.dimen.dimen_24))
        context?.let {
            binding.inputPhone.typeface = if (binding.inputPhone.text.isNotEmpty()) {
                getInputTextTypeface(it)
            } else {
                getInputHintTypeface(it)
            }
        }
        if (binding.inputPhone.text.length == 10) {
            setActiveContinueButtonStyle()
        } else {
            setInactiveContinueButtonStyle()
        }
        setupTrueCaller()
    }

    private fun setupTrueCaller() {
        if ((activity as? ActivityLogin)?.remoteConfigUtils?.isTrueCallerEnabled == true && isTrueCallerPresent() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 && BuildConfig.FLAVOR != HostAppFlavor.LIT.flavor) {
            binding.loginButton.visibility = View.VISIBLE
            binding.middleText.visibility = View.VISIBLE
            binding.loginButton.roundedRectBgDrawableWithStrokeAndFeedback(
                backgroundColor = ResourceUtils.getColor(R.color.sushi_blue_500),
                cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
                strokeColor = ResourceUtils.getColor(R.color.sushi_blue_500),
                rippleColor = ResourceUtils.getColor(R.color.sushi_blue_600)
            )
            setBottomMargin(binding.continueButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base))
            setBottomMargin(binding.loginButton, ResourceUtils.getDimension(R.dimen.dimen_24))
            binding.loginButtonImage.setImageDrawable(ResourceUtils.getDrawable(R.drawable.truecaller))
            binding.loginButton.setOnClickListener {
                if (isTrueCallerPresent()) {
                    getTruecallerSdkManager()?.onTrueCallerClicked(requireActivity())
                }
            }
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
                        LOGIN_WITH_ZOMATO
                    ),
                    Pair(
                        EventConstants.Key.ENTRY_SOURCE_ID,
                        HostAppType.BLINKIT.type
                    )
                )
            )
            val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
            intent.putExtra(CLIENT_ID, HostAppType.BLINKIT.type)
            binding.pbLoginButton.visibility = View.VISIBLE
            loginVM?.setShowLoaderValue(true)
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


    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        when (requestCode) {
            RC_HINT -> {
                if (resultCode == Activity.RESULT_OK) {
                    val credential: Credential? = data?.getParcelableExtra(Credential.EXTRA_KEY)
                    credential?.id?.takeIf { id -> isValidMobile(id.trim { it <= ' ' }) }?.let {
                        binding.inputPhone.apply {
                            setText(getIndianMobileNumber(it))
                            setSelection(
                                text?.length ?: 0
                            )
                        }
                        onGetOtpAction(null)
                    } ?: run {
                        context?.showGrofersToast("Please try again with a different mobile number")
                        binding.inputPhone.setSelection(
                            binding.inputPhone.text?.length ?: 0
                        )
                        showKeyboard(binding.inputPhone)
                    }
                } else {
                    showKeyboard(binding.inputPhone)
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
        const val KEYBOARD_ANIM_DURATION = 80L
        const val LOTTIE_ASPECT_RATIO = 0.81
    }

    override fun setup() {
        setupView()
        setupViewModel()
        setupListener()
        initListeners()
        setupEditTextView()
        addInsetsListener()
    }

    private fun setupLoginBottomSheet(ztoken: String) {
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
            if (it) {
                binding.apply {
                    loginButtonImage.visibility = View.INVISIBLE
                    loginButtonText.visibility = View.INVISIBLE
                    pbLoginButton.visibility = View.VISIBLE
                }
            } else {
                binding.apply {
                    loginButtonImage.visibility = View.VISIBLE
                    loginButtonText.visibility = View.VISIBLE
                    pbLoginButton.visibility = View.GONE
                }
            }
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
        loginVM?.getZBottomSheetLoginAction?.observe(this) {
            when (it) {
                 ZBottomSheetLoginAction.LOGIN_WITH_PHONE_NUMBER -> {
                    binding.inputPhone.requestFocus()
                }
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
                        GlobalAppStore.getStore()
                            .dispatch(AppsFlyerDeeplinkAction.ClearState)
                    }
                }
            }
        }
    }

    override
    val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BFragmentLoginBinding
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

    private fun addGlobalLayoutListener() {
        onGlobalLayoutListener?.let {
            binding.root.viewTreeObserver?.addOnGlobalLayoutListener(it)
        }
    }

    private fun addInsetsListener() {
        val deferringInsetsListener = RootViewDeferringInsetsCallback(
            persistentInsetTypes = WindowInsetsCompat.Type.systemBars(),
            deferredInsetTypes = WindowInsetsCompat.Type.ime(),
            isInResumeStateCallback = { isInResumedState() }
        )
        ViewCompat.setWindowInsetsAnimationCallback(binding.root, deferringInsetsListener)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root, deferringInsetsListener)

        ViewCompat.setWindowInsetsAnimationCallback(
            binding.continueButton,
            TranslateDeferringInsetsAnimationCallback(
                view = binding.bgView,
                persistentInsetTypes = WindowInsetsCompat.Type.systemBars(),
                deferredInsetTypes = WindowInsetsCompat.Type.ime(),
                dispatchMode = WindowInsetsAnimationCompat.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE
            ) { valueAnimate() }
        )

        ViewCompat.setWindowInsetsAnimationCallback(
            binding.inputPhone,
            ControlFocusInsetsAnimationCallback(binding.inputPhone)
        )
    }

    private fun valueAnimate() {
        if (!isInResumedState()) {
            return
        }
        binding.apply {
            val r = Rect()
            root.getWindowVisibleDisplayFrame(r)
            val height = root.context.resources.displayMetrics.heightPixels
            val diff = height - r.height()
            if (diff > 0.15 * height) {
                if (!isKeyboardShown) {
                    val heightDiff =
                        ResourceUtils.getDimensionPixelSize(R.dimen.qd_negative_90) +
                                ResourceUtils.getDimensionPixelSize(if (!binding.zHelpText.isVisible) R.dimen.dimen_24 else R.dimen.dimen_0)
                    setupValueAnimator(heightDiff)
                    isKeyboardShown = true
                    valueAnimator?.start()
                    lottie.pauseAnimation()
                    lottieProgress = lottie.progress
                    setBottomMargin(
                        binding.continueButton,
                        ResourceUtils.getDimension(R.dimen.dimen_24)
                    )
                }
            }
        }
    }

    private fun createGlobalLayoutListener() {
        if (onGlobalLayoutListener == null) {
            binding.apply {
                onGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
                    if (!isInResumedState())
                        return@OnGlobalLayoutListener
                    val r = Rect()
                    root.getWindowVisibleDisplayFrame(r)
                    val height = root.context.resources.displayMetrics.heightPixels
                    val diff = height - r.height()
                    if (diff <= 0.15 * height && isKeyboardShown) {
                        valueAnimator?.addUpdateListener { animation: ValueAnimator ->
                            if (!isInResumedState())
                                return@addUpdateListener
                            setBottomMargin(
                                loginButton,
                                (animation.animatedValue as Int + ResourceUtils.getDimension(if (binding.zHelpText.isVisible) R.dimen.size_6 else R.dimen.dimen_24))
                            )
                            setBottomMargin(
                                continueButton,
                                ResourceUtils.getDimension(if (binding.loginButton.isVisible) R.dimen.sushi_spacing_base else R.dimen.dimen_24)
                            )
                            middleText.updatePadding(bottom = animation.animatedValue as Int)
                            zHelpText.updatePadding(bottom = animation.animatedValue as Int)
                            textMainTermsContainer.updatePadding(
                                bottom = ((animation.animatedValue as Int) + ResourceUtils.getDimension(
                                    R.dimen.size_8
                                )).toInt()
                            )
                        }
                        valueAnimator?.reverse()
                        isKeyboardShown = false
                        lottie.progress = lottieProgress
                        resumeBgLottieAnimation()
                    }
                }
            }
        }
    }

    private fun setupValueAnimator(heightDiff: Int) {
        valueAnimator = ValueAnimator.ofInt(0, heightDiff)?.apply {
            duration = KEYBOARD_ANIM_DURATION
            addUpdateListener { animation: ValueAnimator ->
                if (!isInResumedState())
                    return@addUpdateListener

                binding.apply {
                    setBottomMargin(loginButton, (animation.animatedValue as Int).toFloat())
                    setBottomMargin(
                        continueButton,
                        ResourceUtils.getDimension(R.dimen.dimen_24)
                    )
                    middleText.updatePadding(bottom = animation.animatedValue as Int)
                    zHelpText.updatePadding(bottom = animation.animatedValue as Int)
                    textMainTermsContainer.updatePadding(bottom = animation.animatedValue as Int)
                }
            }
        }
    }

    private fun removeGlobalLayoutListener() {
        if (onGlobalLayoutListener != null) {
            binding.root.viewTreeObserver?.removeOnGlobalLayoutListener(onGlobalLayoutListener)
            onGlobalLayoutListener = null
        }
    }

    override fun onStart() {
        super.onStart()
        createGlobalLayoutListener()
        addGlobalLayoutListener()
    }

    override fun onStop() {
        super.onStop()
        removeGlobalLayoutListener()
        loginVM?.resetRequestOtp()
    }
}

