package com.grofers.customerapp.ui.screens.login

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.graphics.Typeface
import android.location.Location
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
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.blinkit.base.core.extensions.performHapticFeedback
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.ui.snippets.typeChipSnippet.ChipBackgroundData
import com.blinkit.blinkitCommonsKit.ui.snippets.typeChipSnippet.ChipSnippetData
import com.blinkit.blinkitCommonsKit.utils.Alignment
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.blinkitCommonsKit.utils.extensions.getQueryParams
import com.blinkit.blinkitCommonsKit.utils.extensions.isAtLeastState
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.blinkit.commonWidgetizedUiKit.models.actions.base.SizeConfig
import com.blinkit.commonWidgetizedUiKit.models.actions.base.config.BaseDialogConfig.Companion.defaultOuterIcon
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.OpenCwBottomSheetDataV2
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.CwBottomSheetConfig
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.CwBottomSheetConfig.PageType
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.base.BaseBottomSheetConfig.HeightConfig
import com.blinkit.devicedetails.DeviceDetails
import com.google.android.gms.auth.api.credentials.Credential
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Name.COUNTRY_PICKER_ICON_CLICKED
import com.grofers.blinkitanalytics.events.models.EventConstants.Name.COUNTRY_PICKER_ICON_SHOWN
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.R.color
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants.Value.LOGIN_WITH_ZOMATO
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.blinkit.commonWidgetizedUiKit.models.actions.CountryCode
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.login.models.UserDetails
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.ui.screens.login.utils.ControlFocusInsetsAnimationCallback
import com.grofers.customerapp.ui.screens.login.utils.RootViewDeferringInsetsCallback
import com.grofers.customerapp.ui.screens.login.utils.TranslateDeferringInsetsAnimationCallback
import com.grofers.customerapp.ui.screens.login.utils.ZLoginUtil
import com.grofers.customerapp.ui.screens.login.utils.ZOMATO_LOGIN_TAG
import com.grofers.customerapp.ui.screens.support.utils.Constants.BLINKIT_IN_ZOMATO
import com.grofers.customerapp.ui.screens.support.utils.Constants.CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.LIT_CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.TOKEN
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_LOGIN_CONSENT_SCREEN
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.LoginSignUpUtils.RC_HINT
import com.grofers.customerapp.utils.LoginSignUpUtils.fetchLoginHints
import com.grofers.customerapp.utils.LoginSignUpUtils.getIndianMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidMobile
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidPhoneNumberLength
import com.grofers.customerapp.utils.LoginSignUpUtils.setup
import com.grofers.customerapp.utils.Utils.isInternationalCountryCode
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.grofers.quickdelivery.service.store.appsFlyer.selectors.getAppsFlyerDeeplinkState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.clipView
import com.zomato.ui.atomiclib.utils.getScreenWidth
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setTextData
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import payments.zomato.paymentkit.ui.setBottomMargin
import timber.log.Timber

private const val INDIA_FLAG_URL = "https://cdn.grofers.com/layout-engine/v2/2024-08/country_1.png"

class FragmentLogin: BaseFragment<BFragmentLoginBinding>(), View.OnClickListener, GenericActionsCallback {

	private var mPhone = CommonLib.EMPTY_STRING
	private var countryCode = CommonLib.EMPTY_STRING
	private var loginVM: LoginVM? = null
	private var lottieProgress = 0f
	private var onGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
	private var isKeyboardShown = false
	private var valueAnimator: ValueAnimator? = null
	var isShowingBottomSheet = false
	var phoneNumber: String? = null

	private val source by lazy {
		arguments?.getString(CommonLib.BundleConstants.SOURCE)
	}

	private val queryParams by lazy {
		arguments?.getSerializable(CommonLib.BundleConstants.QUERY_PARAMS) as? HashMap<*, *>
	}

	private var clientId: String? = null
	private var zToken: String? = null

	private val isLoginWithZEnabled by lazy {
		(activity as? ActivityLogin)?.remoteConfigUtils?.isLoginWithZEnabled == true
	}

	private val zLoginUtil by lazy {
		ZLoginUtil(isLoginWithZEnabled)
	}

	private val isInternationFlowEnabled by lazy {
		UserDetailsHelper.isInternationalUserFlowEnabled()
	}

	private val zomatoConsentScreenLauncher =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			try {
				if (result.resultCode == Activity.RESULT_OK) {
					result.data?.getStringExtra(TOKEN)?.takeIf { it.isNotBlank() }?.let {
						loginVM?.verifyZlogin(it, null)
					} ?: run {
						loginVM?.setButtonLoader(false)
						showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
					}
				} else if (result.resultCode == Activity.RESULT_CANCELED) {
					loginVM?.setButtonLoader(false)
				}
			} catch (t: Throwable) {
				Timber.e(Throwable("${ZOMATO_LOGIN_TAG}: ${t.message}", t))
				loginVM?.setButtonLoader(false)
			}
		}

	private val zomatoLoginLauncher =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			hideProgressOverlay()
			try {
				if (result.resultCode == Activity.RESULT_OK) {
					result.data?.getStringExtra(TOKEN)?.takeIf { it.isNotBlank() }?.let {
						detectLocation()
						LoginSignUpUtils.zLoginEnabled = true
						zToken = it
						showZLoginView()
						binding.zomatoLoginCard.shimmer.visibility = View.VISIBLE
						fetchZDetails()
					} ?: run {
						showGrofersToast(ResourceUtils.getString(R.string.error_try_again))
					}
				} else {
					setDefaultScreen()
				}
			} catch (t: Throwable) {
				Timber.e(Throwable("${ZOMATO_LOGIN_TAG}: ${t.message}", t))
				setDefaultScreen()
			}
		}

	private fun hideProgressOverlay() {
		binding.nitroOverlay.apply {
			visibility = View.GONE
			setItem(NitroOverlayData().apply {
				overlayType = OverlayType.NONE
			})
		}
	}

	private fun showZLoginView() {
		binding.zomatoLoginCard.root.visibility = View.VISIBLE
		binding.clPhone.root.isVisible = false
	}

	private fun fetchZDetails() {
		safeLet(
			zToken, clientId
		) { ztoken, clientId ->
			loginVM?.fetchUserDetails(ztoken, clientId)
		}
	}

	private fun setZDetails(userDetails: UserDetails) {
		binding.zomatoLoginCard.apply {
			titleText.text = userDetails.name
			subtitleText.text = userDetails.phoneNumber
			shimmer.visibility = View.GONE
			container.visibility = View.VISIBLE
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		unpackBundle(arguments)
		(activity as? ActivityLogin)?.window?.statusBarColor = resources.getColor(R.color.sushi_white)
		LoginSignUpUtils.zLoginEnabled = false
		clientId = queryParams?.get(CLIENT_ID) as? String
	}

	private fun unpackBundle(bundle: Bundle?) {
		mPhone = bundle?.getString(CommonLib.BundleConstants.PHONE, CommonLib.EMPTY_STRING) ?: CommonLib.EMPTY_STRING
		countryCode =
			bundle?.getString(CommonLib.BundleConstants.COUNTRY_CODE, CommonLib.EMPTY_STRING) ?: CommonLib.EMPTY_STRING
	}

	private fun setupView() {
		getZToken()
		BlinkitCommonsKitInit.claritySdkHandler?.maskView(binding.zomatoLoginCard.titleText)
		clipView(binding.clPhone.continueButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base), 0)
		clipView(binding.clPhone.loginButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base), 0)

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
				ZTextViewType.EXTRABOLD_800, TextData(
					ResourceUtils.getString(R.string.login_intent),
					color = ColorData(ColorName.BLACK, VariationType.VARIATION_500),
					font = TextSizeData(
						weight = FontName.EXTRA_BOLD, size = VariationType.VARIATION_800
					)
				)
			)
		)
		binding.clPhone.loginSignup.setTextData(
			ZTextData.create(
				ZTextViewType.SEMIBOLD_400, TextData(
					ResourceUtils.getString(R.string.login_signup_heading),
					color = ColorData(ColorName.GREY, VariationType.VARIATION_900),
					font = TextSizeData(
						weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
					)
				)
			)
		)

		if (isInternationFlowEnabled) {
			binding.clPhone.phoneNumberHolder.setMargin(marginStart = R.dimen.margin_12)
			binding.clPhone.flag.visibility = View.VISIBLE
			binding.clPhone.flag.setData(getFlagData())
			ImpressionAnalytics.viewShown(hashMapOf(EventConstants.Name.EVENT_NAME to COUNTRY_PICKER_ICON_SHOWN))
		} else {
			binding.clPhone.phoneNumberHolder.setMargin(marginStart = R.dimen.qd_margin_16)
			binding.clPhone.flag.visibility = View.GONE
		}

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
					lifecycleScope.launch {
						zLoginUtil.canFetchZToken(context, onTrue = { // do nothing
						}, onFalse = {
							lifecycleSafeRun { detectLocation() }
						})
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

	private fun resumeBgLottieAnimation() {
		if (!isKeyboardShown && isInResumedState()) {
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
			(activity as? ActivityLogin)?.detectLocation(object: DeviceLocationResultCallback {
				override fun gotLocation(location: Location) {
					LocationHelper.saveAddress(
						Address(
							lat = location.latitude, lon = location.longitude
						)
					)
				}
			}, LocationUpdateType.ONE_SHOT)
		}
	}

	private fun setupEditTextView() {
		if (mPhone != "") {
			binding.clPhone.inputPhone.setText(mPhone)
		}

		if (countryCode.isBlank().not()) {
			binding.clPhone.tvIsdInd.text = countryCode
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
						CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, false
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
					binding.clPhone.inputPhone.text.clear()
					showKeyboardAndFocusInputPhone()
				}
				else -> {
				}
			}
		}
	}

	private fun initListeners() {
		binding.clPhone.continueButton.setOnClickListener(this)
		binding.skipLogin.setOnClickListener(this)
		binding.backButton.setOnClickListener(this)
		binding.clPhone.icCross.setOnClickListener(this)
		binding.clPhone.inputPhone.setOnFocusChangeListener { v, event ->
			if (!isInResumedState()) {
				return@setOnFocusChangeListener
			}
			if (activity != null && TextUtils.isEmpty(binding.clPhone.inputPhone.text) && DeviceDetails.isSimCardPresent() && !LoginSignUpUtils.isPhoneHintShown) {
				binding.clPhone.inputPhone.showSoftInputOnFocus = false
				LoginSignUpUtils.isPhoneHintShown = true
				fetchLoginHints(this)
			} else {
				binding.clPhone.inputPhone.showSoftInputOnFocus = true
			}
		}
		binding.clPhone.inputPhone.setOnEditorActionListener(TextView.OnEditorActionListener { v, actionId, _ ->
			if (!isInResumedState()) {
				return@OnEditorActionListener false
			}
			if (actionId == EditorInfo.IME_ACTION_DONE) {
				binding.clPhone.inputPhone.clearFocus()
				onGetOtpAction(null)
				return@OnEditorActionListener true
			}
			false
		})

		if (isInternationFlowEnabled) {
			binding.clPhone.flag.setOnClickListener {
				it.performHapticFeedback()
				loginVM?.getCountrySelectionData(
					(activity as? ActivityLogin)?.remoteConfigUtils?.getLoginDisabledCountries().orEmpty()
				)
				InteractionAnalytics.trackClick(hashMapOf(EventConstants.Name.EVENT_NAME to COUNTRY_PICKER_ICON_CLICKED))
			}
		}

		binding.clPhone.inputPhone.addTextChangedListener(object: TextWatcher {
			override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
			}

			override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
				context?.let {
					binding.clPhone.inputPhone.typeface = if (p0.isNullOrEmpty()) {
						getInputHintTypeface(it)
					} else {
						getInputTextTypeface(it)
					}
				}

				if (p0 == null || checkForValidPhoneNumberLength(p0).not()) {
					setInactiveContinueButtonStyle()
				} else {
					setActiveContinueButtonStyle()
				}
			}

			override fun afterTextChanged(editable: Editable?) {
				val enteredPhoneNumber = editable.toString()

				setCrossButtonVisibility(enteredPhoneNumber.length)

				val phoneNumberMaxLength: Int
				val toastMsg: String

				if (getSelectedCountryCode().isInternationalCountryCode().not()) {
					phoneNumberMaxLength = CommonLib.PHONE_NUMBER_LENGTH
					toastMsg = getString(R.string.only_enter_ten_digits)
				} else {
					phoneNumberMaxLength = CommonLib.PHONE_NUMBER_MAX_LENGTH_INTERNATIONAL
					toastMsg = getString(R.string.enter_valid_phone_number)
				}

				if (enteredPhoneNumber.length > phoneNumberMaxLength) {
					showGrofersToast(toastMsg)
					editable?.delete(phoneNumberMaxLength, phoneNumberMaxLength + 1)
				}
			}
		})
	}

	private fun checkForValidPhoneNumberLength(enteredPhoneNumber: CharSequence?): Boolean {
		return isValidPhoneNumberLength(getSelectedCountryCode(), enteredPhoneNumber.toString())
	}

	private fun getSelectedCountryCode(): Int = binding.clPhone.tvIsdInd.text.trim('+', ' ').toString().toInt()

	private fun setCrossButtonVisibility(inputTextLength: Int) {
		binding.clPhone.icCross.visibleIf(inputTextLength > 0)
	}

	private fun getInputTextTypeface(context: Context): Typeface {
		return Typeface.create(
			ResourceThemeResolver.getThemedFontFromAttr(
				context, R.attr.fontFamilyBold
			), ResourceUtils.getColor(R.color.black)
		)
	}

	private fun getInputHintTypeface(context: Context): Typeface {
		return Typeface.create(
			ResourceThemeResolver.getThemedFontFromAttr(
				context, R.attr.fontFamilyMedium
			), ResourceUtils.getColor(R.color.sushi_grey_600)
		)
	}

	private fun setActiveContinueButtonStyle() {
		binding.clPhone.continueButton.roundedRectBgDrawableWithStrokeAndFeedback(
			backgroundColor = ResourceUtils.getColor(R.color.sushi_green_700),
			cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
			strokeColor = ResourceUtils.getColor(R.color.sushi_green_700),
			rippleColor = ResourceUtils.getColor(R.color.sushi_green_800)
		)
	}

	private fun setInactiveContinueButtonStyle() {
		binding.clPhone.continueButton.roundedRectBgDrawableWithStrokeAndFeedback(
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

	private fun getZToken() {
		binding.nitroOverlay.apply {
			visibility = View.VISIBLE
			setItem(NitroOverlayData().apply {
				overlayType = OverlayType.SHIMMER_VIEW
				overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
				progressBarSizeType = ProgressBarSizeType.DEFAULT
				shimmerLayoutID = R.layout.default_shimmer
			})
		}
		lifecycleScope.launch {
			val onFalse = { lifecycleSafeRun { hideProgressOverlay() } }
			zLoginUtil.canFetchZToken(context, onTrue = {
				lifecycleSafeRun {
					setupZLoginCard()
					if (!LoginSignUpUtils.zLoginEnabled) {
						if (clientId == null) {
							clientId = getClientID(BLINKIT_IN_ZOMATO)
						}
						try {
							val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
							intent.putExtra(HIDE_LOADER, true)
							intent.putExtra(DISMISS_ON_ERROR, true)
							intent.putExtra(CLIENT_ID, clientId)
							zomatoLoginLauncher.launch(intent)
						} catch (t: Throwable) {
							Timber.e(Throwable("${ZOMATO_LOGIN_TAG}: ${t.message}", t))
							onFalse()
						}
					} else {
						showZLoginView()
						loginVM?.fetchUserDetailsLd?.value?.data?.userDetails?.let { setZDetails(it) }
						phoneNumber?.let {
							showPhoneLoginBottomSheet(Bundle().apply {
								putString(
									PhoneLoginBottomSheetFragment.PHONE_NUMBER, it
								)
							})
						}
						hideProgressOverlay()
					}
				}
			}, onFalse)
		}
	}

	private fun setupZLoginCard() {
		binding.zomatoLoginCard.setup(zLoginButtonClickListener = {
			trackZLoginClicked(clientId ?: getClientID(BLINKIT_IN_ZOMATO))
			safeLet(
				zToken, clientId
			) { ztoken, clientId ->
				loginVM?.verifyZlogin(ztoken, clientId)
			}
		}, phoneLoginTextClickListener = {
			if (!isShowingBottomSheet) {
				showPhoneLoginBottomSheet()
			}
		})
	}

	private fun trackZLoginClicked(entrySourceId: String) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				Pair(
					Constants.EVENT_NAME, EventConstants.Key.Login.ZOMATO_LOGIN_CLICKED
				), Pair(
					EventConstants.Key.CTA_TEXT, LOGIN_WITH_ZOMATO
				), Pair(
					EventConstants.Key.ENTRY_SOURCE_ID, entrySourceId
				)
			)
		)
	}

	private fun showPhoneLoginBottomSheet(args: Bundle? = null) {
		isShowingBottomSheet = true
		PhoneLoginBottomSheetFragment.newInstance(this@FragmentLogin, args).showSafely(
			childFragmentManager, PhoneLoginBottomSheetFragment.PHONE_LOGIN_BOTTOM_SHEET_TAG
		)
	}

	private fun setupZButton() {
		if (LoginSignUpUtils.zLoginEnabled) {
			binding.zomatoLoginCard.zLoginButton.visibility = View.VISIBLE
			return
		}

		viewLifecycleOwner.lifecycleScope.launch {
			zLoginUtil.canFetchZToken(context, onTrue = {
				lifecycleSafeRun {
					// Visibility of button is checked as not visible here because at the time of rendering,
					// the button is in gone state and we change the visibility here, when this method is called again
					// from onResume this code will not execute since the button is in Visible state now
					if (binding.clPhone.loginButton.visibility != View.VISIBLE || binding.zomatoLoginCard.zLoginButton.visibility != View.VISIBLE) {
						ImpressionAnalytics.viewShown(
							hashMapOf(
								Pair(
									Constants.EVENT_NAME, EventConstants.Key.Login.ZOMATO_LOGIN_SHOWN
								)
							)
						)
					}

					binding.clPhone.loginButton.setOnClickListener {
						onZButtonClicked()
					}
					binding.clPhone.loginButton.visibility = View.VISIBLE
					binding.zomatoLoginCard.zLoginButton.visibility = View.VISIBLE
					binding.clPhone.middleText.visibility = View.VISIBLE
					binding.clPhone.zHelpText.visibility = View.VISIBLE
					setBottomMargin(
						binding.clPhone.continueButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base)
					)
					binding.clPhone.loginButton.roundedRectBgDrawableWithStrokeAndFeedback(
						backgroundColor = ResourceUtils.getColor(color.sushi_red_500),
						cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
						strokeColor = ResourceUtils.getColor(color.sushi_red_500),
						rippleColor = ResourceUtils.getColor(color.sushi_red_600)
					)
					binding.clPhone.loginButtonImage.setImageDrawable(ResourceUtils.getDrawable(R.drawable.zomato))
				}
			}, onFalse = {
				lifecycleSafeRun { setDefaultScreen() }
			})
		}
	}

	private fun setDefaultScreen() {
		binding.clPhone.root.visibility = View.VISIBLE
		binding.zomatoLoginCard.root.visibility = View.GONE
		binding.clPhone.middleText.visibility = View.GONE
		binding.clPhone.loginButton.visibility = View.GONE
		setBottomMargin(binding.clPhone.continueButton, ResourceUtils.getDimension(R.dimen.dimen_24))
		context?.let {
			binding.clPhone.inputPhone.typeface = if (binding.clPhone.inputPhone.text.isNotEmpty()) {
				getInputTextTypeface(it)
			} else {
				getInputHintTypeface(it)
			}
		}
		if (binding.clPhone.inputPhone.text.length == 10) {
			setActiveContinueButtonStyle()
		} else {
			setInactiveContinueButtonStyle()
		}
	}

	private fun onContinueClicked() {
		onGetOtpAction(null)
	}

	private fun onZButtonClicked() {
		if (NetworkUtils.isNetworkAvailable(activity)) {
			val clientId = getClientID(HostAppType.BLINKIT.type)
			trackZLoginClicked(clientId)
			try {
				val intent = Intent(ZOMATO_LOGIN_CONSENT_SCREEN)
				intent.putExtra(CLIENT_ID, clientId)
				binding.clPhone.pbLoginButton.visibility = View.VISIBLE
				loginVM?.setShowLoaderValue(true)
				zomatoConsentScreenLauncher.launch(intent)
			} catch (t: Throwable) {
				Timber.e(Throwable("${ZOMATO_LOGIN_TAG}: ${t.message}", t))
			}
		} else {
			showGrofersToast(ResourceUtils.getString(R.string.emptycases_no_internet))
		}
	}

	private fun onGetOtpAction(actionType: String?) {
		trackOtpTapped(actionType)
		startVerificationProcess()
	}

	private fun trackOtpTapped(actionType: String?) {
		val analyticsData = hashMapOf<String, Any?>()
		analyticsData[EventConstants.Key.PHONE_NUMBER] = binding.clPhone.inputPhone.text.toString().trim { it <= ' ' }
		analyticsData[EventConstants.Key.COUNTRY_CODE] = binding.clPhone.tvIsdInd.text.toString().trim { it <= ' ' }
		analyticsData[EventConstants.Key.Login.ACTION_TYPE] = actionType
		analyticsData["event_name"] = EventConstants.Key.Login.SEND_OTP_TAPPED
		InteractionAnalytics.trackAction(analyticsData)
	}

	fun startVerificationProcess(phoneNumber: String? = null, countryCode: String? = null): Boolean {
		val bundle = Bundle()

		val mPhoneNumber: String = phoneNumber ?: binding.clPhone.inputPhone.text.toString().trim { it <= ' ' }
		val mCountryCode: String = countryCode ?: binding.clPhone.tvIsdInd.text.toString().trim { it <= ' ' }

		val imm = requireContext().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager

		imm.hideSoftInputFromWindow(binding.clPhone.inputPhone.windowToken, 0)

		return if (checkForValidPhoneNumberLength(mPhoneNumber)) {
			bundle.putString(CommonLib.BundleConstants.PHONE, mPhoneNumber)
			bundle.putString(CommonLib.BundleConstants.COUNTRY_CODE, mCountryCode)
			baseFragmentLoader?.loadFragment(
				bundle, ActivityLogin.ID_COMPLETE_REGISTRATION, "COMPLETE REGISTRATION"
			)
			true
		} else {
			val toastMsg =
				if (getSelectedCountryCode().isInternationalCountryCode().not()) getString(R.string.only_enter_ten_digits) else getString(
					R.string.enter_valid_phone_number
				)

			showGrofersToast(toastMsg)
			false
		}
	}

	private fun setupViewModel() {
		val supplier = Supplier { LoginVM(LoginRepo()) }
		if (activity != null) {
			loginVM = ViewModelProvider(
				requireActivity(), ViewModelProviderFactory(LoginVM::class.java, supplier)
			).get(
				LoginVM::class.java
			)
		}
	}

	override fun onActivityResult(
		requestCode: Int, resultCode: Int, data: Intent?
	) {
		when (requestCode) {
			RC_HINT -> {
				if (isAtLeastState(State.CREATED).not()) return

				if (resultCode == Activity.RESULT_OK) {
					val credential: Credential? = data?.getParcelableExtra(Credential.EXTRA_KEY)
					credential?.id?.takeIf { id -> isValidMobile(id.trim { it <= ' ' }) }?.let {
						binding.clPhone.inputPhone.apply {
							setText(getIndianMobileNumber(it))
							setSelection(
								text?.length ?: 0
							)
						}
						phoneNumber = getIndianMobileNumber(it)
						(childFragmentManager.findFragmentByTag(PhoneLoginBottomSheetFragment.PHONE_LOGIN_BOTTOM_SHEET_TAG) as? PhoneLoginBottomSheetFragment)?.dismiss()
						onGetOtpAction(null)
					} ?: run {
						showGrofersToast("Please try again with a different mobile number")
						if (binding.clPhone.root.visibility == View.VISIBLE) {
							binding.clPhone.inputPhone.setSelection(
								binding.clPhone.inputPhone.text?.length ?: 0
							)
							showKeyboard(binding.clPhone.inputPhone)
						}
					}
				} else if (binding.clPhone.root.visibility == View.VISIBLE) {
					showKeyboard(binding.clPhone.inputPhone)
				}
				(childFragmentManager.findFragmentByTag(PhoneLoginBottomSheetFragment.PHONE_LOGIN_BOTTOM_SHEET_TAG) as? PhoneLoginBottomSheetFragment)?.showKeyBoard()
			}
			else -> {
				super.onActivityResult(requestCode, resultCode, data)
			}
		}
	}

	fun showKeyboardAndFocusInputPhone() {
		if (binding.clPhone.root.isVisible) showKeyboard(binding.clPhone.inputPhone)
	}

	companion object {

		const val ID_ABOUT_US_DETAIL = 101
		const val TAG = "Take Phone Number"
		const val KEYBOARD_ANIM_DURATION = 80L
		const val LOTTIE_ASPECT_RATIO = 0.81
		const val HIDE_LOADER = "hide_loader"
		const val DISMISS_ON_ERROR = "dismiss_on_error"
	}

	override fun setup(savedInstanceState: Bundle?) {
		setupView()
		setupViewModel()
		setupListener()
		initListeners()
		setupEditTextView()
		addInsetsListener()
	}

	private fun setupListener() {
		loginVM?.showLoader?.observeNullable(this) {
			if (it) {
				binding.clPhone.apply {
					loginButtonImage.visibility = View.INVISIBLE
					loginButtonText.visibility = View.INVISIBLE
					pbLoginButton.visibility = View.VISIBLE
				}
				binding.zomatoLoginCard.apply {
					loginButtonImage.visibility = View.INVISIBLE
					loginButtonText.visibility = View.INVISIBLE
					pbLoginButton.visibility = View.VISIBLE
				}
			} else {
				binding.clPhone.apply {
					loginButtonImage.visibility = View.VISIBLE
					loginButtonText.visibility = View.VISIBLE
					pbLoginButton.visibility = View.GONE
				}
				binding.zomatoLoginCard.apply {
					loginButtonImage.visibility = View.VISIBLE
					loginButtonText.visibility = View.VISIBLE
					pbLoginButton.visibility = View.GONE
				}
			}
		}
		loginVM?.verifyZloginLd?.observeNullable(this) { verification: Verification? ->
			if (verification?.isVerified == true) {
				(activity as? VerifyPhoneCallback)?.onSuccessResponse(verification, EventConstants.Key.Login.ZOMATO)
			} else {
				loginVM?.setButtonLoader(false)
				showGrofersToast(verification?.message)
			}
		}
		loginVM?.isErrorLd?.observeNullable(this) {
			if (it) {
				setDefaultScreen()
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
						getZToken()
						GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)
					}
				}
			}
		}
		loginVM?.fetchUserDetailsLd?.observeNullable(viewLifecycleOwner) {
			it.data?.userDetails?.let { details ->
				setZDetails(details)
			} ?: kotlin.run {
				binding.zomatoLoginCard.root.visibility = View.GONE
				binding.clPhone.root.isVisible = true
			}
		}

		loginVM?.countrySelectionBSLd?.observe(viewLifecycleOwner) {
			ActionManager.performActions(
				activity, listOf(
					ActionItemData(
						actionType = QdActionItemsConstant.OPEN_BOTTOM_SHEET_V2, actionData = OpenCwBottomSheetDataV2(
							data = it, config = CwBottomSheetConfig(pageType = PageType.COUNTRY_CODE_SELECTION).copyV2(
								heightConfig = HeightConfig(
									shouldWrap = false,
									defaultHeightConfig = SizeConfig(screenFactor = 0.9f),
									minHeightConfig = SizeConfig(screenFactor = 0.9f),
								), outerIcon = defaultOuterIcon()
							)
						)
					)
				)
			)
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

	override fun getScreenEventName(): String {
		return ScreenEventName.LoginScreen.event
	}

	override fun getScreenType(): ScreenType {
		return ScreenType.LoginScreen
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?>? {
		return null
	}

	private fun addGlobalLayoutListener() {
		onGlobalLayoutListener?.let {
			binding.root.viewTreeObserver?.addOnGlobalLayoutListener(it)
		}
	}

	private fun addInsetsListener() {
		val deferringInsetsListener =
			RootViewDeferringInsetsCallback(persistentInsetTypes = WindowInsetsCompat.Type.systemBars(),
				deferredInsetTypes = WindowInsetsCompat.Type.ime(),
				isInResumeStateCallback = { isInResumedState() })
		ViewCompat.setWindowInsetsAnimationCallback(binding.root, deferringInsetsListener)
		ViewCompat.setOnApplyWindowInsetsListener(binding.root, deferringInsetsListener)

		ViewCompat.setWindowInsetsAnimationCallback(binding.clPhone.continueButton,
			TranslateDeferringInsetsAnimationCallback(
				view = binding.bgView,
				persistentInsetTypes = WindowInsetsCompat.Type.systemBars(),
				deferredInsetTypes = WindowInsetsCompat.Type.ime(),
				dispatchMode = WindowInsetsAnimationCompat.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE
			) { valueAnimate() })

		ViewCompat.setWindowInsetsAnimationCallback(
			binding.clPhone.inputPhone, ControlFocusInsetsAnimationCallback(binding.clPhone.inputPhone)
		)
	}

	private fun getClientID(defaultID: String) =
		if (BuildConfig.FLAVOR == HostAppFlavor.LIT.flavor) LIT_CLIENT_ID else defaultID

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
						ResourceUtils.getDimensionPixelSize(R.dimen.qd_negative_90) + ResourceUtils.getDimensionPixelSize(
							if (!binding.clPhone.zHelpText.isVisible) R.dimen.dimen_24 else R.dimen.dimen_0
						)
					setupValueAnimator(heightDiff)
					isKeyboardShown = true
					valueAnimator?.start()
					lottie.pauseAnimation()
					lottieProgress = lottie.progress
					setBottomMargin(
						binding.clPhone.continueButton, ResourceUtils.getDimension(R.dimen.dimen_24)
					)
				}
			}
		}
	}

	private fun createGlobalLayoutListener() {
		if (onGlobalLayoutListener == null) {
			binding.apply {
				onGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
					if (!isInResumedState()) return@OnGlobalLayoutListener
					val r = Rect()
					root.getWindowVisibleDisplayFrame(r)
					val height = root.context.resources.displayMetrics.heightPixels
					val diff = height - r.height()
					if (diff <= 0.15 * height && isKeyboardShown) {
						valueAnimator?.addUpdateListener { animation: ValueAnimator ->
							if (!isInResumedState()) return@addUpdateListener
							setBottomMargin(
								clPhone.loginButton,
								(animation.animatedValue as Int + ResourceUtils.getDimension(if (binding.clPhone.zHelpText.isVisible) R.dimen.size_6 else R.dimen.dimen_24))
							)
							setBottomMargin(
								clPhone.continueButton,
								ResourceUtils.getDimension(if (binding.clPhone.loginButton.isVisible) R.dimen.sushi_spacing_base else R.dimen.dimen_24)
							)
							clPhone.middleText.updatePadding(bottom = animation.animatedValue as Int)
							clPhone.zHelpText.updatePadding(bottom = animation.animatedValue as Int)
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
				if (!isInResumedState()) return@addUpdateListener

				binding.apply {
					setBottomMargin(clPhone.loginButton, (animation.animatedValue as Int).toFloat())
					setBottomMargin(
						clPhone.continueButton, ResourceUtils.getDimension(R.dimen.dimen_24)
					)
					clPhone.middleText.updatePadding(bottom = animation.animatedValue as Int)
					clPhone.zHelpText.updatePadding(bottom = animation.animatedValue as Int)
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

	private inline fun lifecycleSafeRun(block: () -> Unit) {
		if (isAtLeastState(State.CREATED).not()) return

		block()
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

	override fun onDestroy() {
		zLoginUtil.close()
		super.onDestroy()
	}

	override fun handleAction(actionItem: ActionItemData?): Boolean {
		return when (val actionData = actionItem?.actionData) {
			is CountryCode -> {
				updateCountry(actionData)
				true
			}
			else -> false
		}
	}

	private fun updateCountry(actionData: CountryCode) {
		binding.clPhone.flag.setData(actionData.url?.let { getFlagData(it) })
		binding.clPhone.tvIsdInd.text = "+${actionData.code.toString()}"
		binding.clPhone.inputPhone.text.clear()
	}

	private fun getFlagData(flagUrl: String = INDIA_FLAG_URL): ChipSnippetData {
		return ChipSnippetData(
			suffixIcon = IconData(_code = "e874", size = 22),
			prefixImage = ImageData(
				url = flagUrl, placeHolderColor = ColorData(ColorName.GREY, VariationType.VARIATION_600)
			),
			backgroundData = ChipBackgroundData(padding = "2,0,0,0"),
			isSelected = true,
			chipLayoutData = CommonUtils.convertSpacingStringToLayoutConfig(margin = "0,0,0,0", padding = "0,0,0,0"),
			alignment = Alignment.CENTER
		)
	}
}

