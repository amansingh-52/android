package com.grofers.customerapp.ui.screens.login

import android.content.Context
import android.content.DialogInterface
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.utils.extensions.isAtLeastState
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.blinkit.devicedetails.DeviceDetails
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.R.string
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.FragmentPhoneLoginBottomSheetBinding
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.zomato.commons.helpers.KeyboardUtil
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.CornerRadiusData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.clipView
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setTextData

class PhoneLoginBottomSheetFragment: BaseBottomSheetFragment<FragmentPhoneLoginBottomSheetBinding>() {

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentPhoneLoginBottomSheetBinding
		get() = FragmentPhoneLoginBottomSheetBinding::inflate
	private var loginSharedVM: LoginVM? = null
	private var loginFrag: FragmentLogin? = null
	private var shouldShowKeyBoard = true

	override fun getTheme(): Int {
		return R.style.ZLoginBottomSheetTheme
	}

	override fun afterViewCreated() {
		super.afterViewCreated()
		BottomSheetBehavior.from(binding.root.parent as View).state = BottomSheetBehavior.STATE_EXPANDED
		dialog?.window?.setBackgroundDrawable(ColorDrawable(ResourceUtils.getColor(R.color.black_near_transparent)))
		loginSharedVM = ViewModelProvider(
			requireActivity(),
			ViewModelProviderFactory(LoginVM::class.java) { LoginVM(LoginRepo()) })[LoginVM::class.java]
		setupContainer()
		setupContinueButton()
		setupHeading()
		setupInput()
		setupTnC()
		if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && DeviceDetails.isSimCardPresent() && !LoginSignUpUtils.isPhoneHintShown) {
			shouldShowKeyBoard = false
			LoginSignUpUtils.isPhoneHintShown = true
			loginFrag?.let { LoginSignUpUtils.fetchLoginHints(it) }
		} else {
			showKeyBoard(0)
		}
	}

	override fun onResume() {
		super.onResume()
		if (shouldShowKeyBoard) {
			showKeyBoard()
		} else {
			shouldShowKeyBoard = true
		}
	}

	override fun onDismiss(dialog: DialogInterface) {
		super.onDismiss(dialog)
		loginFrag?.isShowingBottomSheet = false
	}

	private fun setupInput() {
		binding.inputPhone.setOnEditorActionListener(TextView.OnEditorActionListener { v, actionId, _ ->
			if (!isInResumedState()) {
				return@OnEditorActionListener false
			}
			if (actionId == EditorInfo.IME_ACTION_DONE) {
				binding.inputPhone.clearFocus()
				getOtp()
				return@OnEditorActionListener true
			}
			false
		})
		binding.inputPhone.addTextChangedListener(object: TextWatcher {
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
				binding.icCross.visibleIf(enteredPhoneNumber.isNotEmpty())
				if (enteredPhoneNumber.length > CommonLib.PHONE_NUMBER_LENGTH) {
					showGrofersToast(getString(R.string.only_enter_ten_digits))
					editable?.delete(
						CommonLib.PHONE_NUMBER_LENGTH, CommonLib.PHONE_NUMBER_LENGTH + 1
					)
				}
			}
		})
		arguments?.getString(PHONE_NUMBER)?.let {
			binding.inputPhone.setText(it)
			binding.inputPhone.setSelection(binding.inputPhone.length())
		}

		binding.icCross.setOnClickListener {
			binding.inputPhone.text.clear()
			showKeyBoard()
		}
	}

	fun showKeyBoard(delayMillis: Long = 50) {
		binding.inputPhone.postDelayed({
			if (isAtLeastState(State.CREATED).not())
				return@postDelayed

			binding.inputPhone.requestFocus()
			KeyboardUtil.showKeyboard(binding.inputPhone)
			dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
		}, delayMillis)
	}

	private fun getOtp() {
		trackOtpTapped()
		loginFrag?.startVerificationProcess(binding.inputPhone.text.toString().trim { it <= ' ' })?.takeIf { it }?.let {
			loginFrag?.phoneNumber = binding.inputPhone.text.toString().trim { it <= ' ' }
			dismiss()
		} ?: kotlin.run {
			binding.inputPhone.requestFocus()
		}
	}

	private fun trackOtpTapped() {
		val analyticsData = hashMapOf<String, Any?>()
		analyticsData[EventConstants.Key.PHONE_NUMBER] = binding.inputPhone.text.toString().trim { it <= ' ' }
		analyticsData["event_name"] = EventConstants.Key.Login.SEND_OTP_TAPPED
		InteractionAnalytics.trackAction(analyticsData)
	}

	private fun setupHeading() {
		binding.loginSignup.setTextData(
			ZTextData.create(
				ZTextViewType.EXTRABOLD_600, TextData(
					ResourceUtils.getString(string.login_signup_heading),
					color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
					font = TextSizeData(
						weight = FontName.EXTRA_BOLD, size = VariationType.VARIATION_600
					)
				)
			)
		)
	}

	private fun setupContinueButton() {
		clipView(binding.continueButton, ResourceUtils.getDimension(dimen.sushi_spacing_base), 0)
		setInactiveContinueButtonStyle()
		binding.continueButton.setOnClickListener { getOtp() }
	}

	private fun setupContainer() {
		binding.root.setOnClickListener { dismiss() }
		binding.container.apply {
			setPartiallyRoundedRectangleBackgroundDrawable(
				ResourceUtils.getColor(R.color.sushi_white),
				CornerRadiusData(isTopLeft = true, isTopRight = true),
				R.dimen.sushi_spacing_extra
			)
			outlineProvider = ViewOutlineProvider.BACKGROUND
			clipToOutline = true
			setOnClickListener(null)
		}
	}

	private fun setupTnC() {
		LoginSignUpUtils.setClickableTermsOnTextView(
			requireContext(),
			binding.textMainTermsContainer,
			ResourceUtils.getString(R.string.login_terms),
			(context as? ActivityLogin)?.remoteConfigUtils
		)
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

	override fun getBaseViewModel(): BaseViewModel? = null

	override fun getScreenVisitMode(): ScreenVisitTrackMode = ScreenVisitTrackMode.AUTO

	override fun getScreenEventName(): String = ScreenEventName.PhoneNumberLoginBottomSheetVisit.event

	override fun getScreenType(): ScreenType = ScreenType.PhoneNumberLoginBottomSheet

	companion object {

		const val PHONE_LOGIN_BOTTOM_SHEET_TAG = "phone_login_bottom_sheet"
		const val PHONE_NUMBER = "phone_number"

		@JvmStatic
		fun newInstance(loginFrag: FragmentLogin?, extras: Bundle? = null) = PhoneLoginBottomSheetFragment().apply {
			arguments = (extras ?: Bundle())
			this.loginFrag = loginFrag
		}
	}
}
