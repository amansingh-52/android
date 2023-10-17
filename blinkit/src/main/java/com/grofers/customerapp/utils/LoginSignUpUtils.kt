package com.grofers.customerapp.utils

import android.content.Context
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Bundle
import android.telephony.TelephonyManager
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Patterns
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.models.LocationDetails
import com.blinkit.blinkitCommonsKit.models.UserAddress
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.google.android.gms.auth.api.credentials.CredentialPickerConfig
import com.google.android.gms.auth.api.credentials.Credentials
import com.google.android.gms.auth.api.credentials.HintRequest
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.R.color
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.R.string
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.ZomatoLoginCardLayoutBinding
import com.grofers.customerapp.ui.screens.login.FragmentLogin
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.CornerRadiusData
import com.zomato.ui.atomiclib.utils.clipView
import com.zomato.ui.atomiclib.utils.getCornerArray
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import payments.zomato.paymentkit.nativeotp.view.DottedUnderlineSpan
import timber.log.Timber

object LoginSignUpUtils {

	const val RC_HINT = 6843
	var isPhoneHintShown = false
	const val INDIAN_MOBILE_NUMBER_DIGITS = 10
	const val ZERO_ZERO = "00"
	const val PLUS = "+"
	const val INDIA_TELEPHONY_CODE = "91"
	var requiresLogin: Boolean = false
	var zLoginEnabled = false

	@JvmStatic
	fun fetchLoginHints(fragment: Fragment) {
		val credentialPickerConfig = CredentialPickerConfig
			.Builder()
			.setShowCancelButton(true)
			.setPrompt(CredentialPickerConfig.Prompt.SIGN_IN)
			.build()
		val hintRequest = HintRequest
			.Builder()
			.setHintPickerConfig(credentialPickerConfig)
			.setPhoneNumberIdentifierSupported(true)
			.build()
		try {
			fragment.activity?.let {
				val intent = Credentials.getClient(it).getHintPickerIntent(hintRequest)
				fragment.startIntentSenderForResult(
					intent.intentSender, RC_HINT, null, 0, 0, 0, null
				)
			}
			trackPhoneSelectorImpression()
		} catch (e: Exception) {
		}
	}

	private fun trackPhoneSelectorImpression() {
		ImpressionAnalytics.viewShown(
			hashMapOf(
				Pair(
					"event_name", EventConstants.Key.Login.PHONE_INPUT_SELECTOR_IMPRESSION
				)
			)
		)
	}

	@JvmStatic
	fun getIndianMobileNumber(mobileNumber: String): String {
		return mobileNumber.substring(mobileNumber.length - INDIAN_MOBILE_NUMBER_DIGITS)
	}

	@JvmStatic
	fun isSimCardPresent(context: Context?): Boolean {
		return context?.let { TelephonyManager.SIM_STATE_READY == (it.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager).simState }
			?: false
	}

	@JvmStatic
	fun isValidMobile(pMobileNumber: String): Boolean {
		var mobileNumber = pMobileNumber
		if (TextUtils.isEmpty(mobileNumber)) {
			return false
		}
		var result = Patterns.PHONE.matcher(mobileNumber).matches()

		//Additional check for length - India & Other countries
		if (result) {
			mobileNumber = mobileNumber.trim { it <= ' ' }
			if (mobileNumber.startsWith(PLUS + INDIA_TELEPHONY_CODE)) {
				result = isValidIndiaMobileNumber(mobileNumber.substring(3))
			} else if (mobileNumber.startsWith(ZERO_ZERO + INDIA_TELEPHONY_CODE)) {
				result = isValidIndiaMobileNumber(mobileNumber.substring(4))
			}
		}
		return result
	}

	@JvmStatic
	fun isValidIndiaMobileNumber(mobileNumber: String): Boolean {
		return isMobileNumberLengthWithinRangeInclusive(
			mobileNumber, INDIAN_MOBILE_NUMBER_DIGITS, INDIAN_MOBILE_NUMBER_DIGITS
		)
	}

	private fun isMobileNumberLengthWithinRangeInclusive(
		mobileNumber: String, minLength: Int, maxLength: Int
	): Boolean {
		return mobileNumber.length in minLength..maxLength
	}

	@JvmStatic
	fun isUserLoggedIn(): Boolean {
		val userPhone = PreferencesManager.get(CommonLib.SharedPrefsKeys.USER_PHONE, "")
		return userPhone.isNotEmpty()
	}

	private fun getClickableSpan(
		context: Context,
		url: String?,
	): ClickableSpan {
		return object: ClickableSpan() {
			override fun onClick(widget: View) {
				val bundle = Bundle()
				bundle.putString(CommonLib.BundleConstants.URL, url)
				(context as? ChangeFragment)?.loadFragment(
					bundle, FragmentLogin.ID_ABOUT_US_DETAIL, null
				)
			}

			override fun updateDrawState(ds: TextPaint) {
				super.updateDrawState(ds)
				ds.color = ResourceUtils.getColor(R.color.color_transparent)
				ds.bgColor = ResourceUtils.getColor(R.color.color_transparent)
			}
		}
	}

	fun setClickableTermsOnTextView(
		context: Context, textView: TextView, terms: String, remoteConfigUtils: RemoteConfigUtils?
	) {
		val termsOfService = ResourceUtils.getString(R.string.terms)
		val privacyPolicy = ResourceUtils.getString(R.string.privacy_policy)
		val finalSpanBuilderStr = SpannableStringBuilder(terms)
		val cs1: ClickableSpan = getClickableSpan(
			context, remoteConfigUtils?.privacyPolicyUrl
		)
		val cs2: ClickableSpan = getClickableSpan(
			context, remoteConfigUtils?.termsAndConditionsUrl
		)
		val dottedUnderlineSpan1 = DottedUnderlineSpan(
			ResourceUtils.getColor(R.color.sushi_grey_400), privacyPolicy, context
		)
		val dottedUnderlineSpan2 = DottedUnderlineSpan(
			ResourceUtils.getColor(R.color.sushi_grey_400), termsOfService, context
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
			Timber.e(e)
		}
		textView.setText(finalSpanBuilderStr, TextView.BufferType.SPANNABLE)
		textView.movementMethod = LinkMovementMethod.getInstance()
	}

	fun ZomatoLoginCardLayoutBinding.setup(zLoginButtonClickListener: View.OnClickListener, phoneLoginTextClickListener: View.OnClickListener) {
		container.apply {
			setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
				ResourceUtils.getColor(R.color.sushi_color_white),
				getCornerArray(
					CornerRadiusData(isRounded = true),
					cornerRadius = ResourceUtils.getDimension(dimen.sushi_spacing_base)
				),
				ResourceUtils.getColor(R.color.sushi_grey_200),
				ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_point_five)
			)
			clipView(this, ResourceUtils.getDimension(dimen.sushi_spacing_base), 0)
			outlineProvider = ViewOutlineProvider.BACKGROUND
			clipToOutline = true
			elevation = ResourceUtils.getDimension(R.dimen.dimen_2)
			if (VERSION.SDK_INT >= VERSION_CODES.P) {
				outlineSpotShadowColor = ResourceUtils.getColor(R.color.sushi_grey_200)
				elevation = ResourceUtils.getDimension(R.dimen.sushi_spacing_base)
			}
		}

		shimmer.apply {
			elevation = container.elevation + 1
			if (VERSION.SDK_INT >= VERSION_CODES.P) {
				outlineSpotShadowColor = ResourceUtils.getColor(R.color.sushi_grey_200)
			}
			background = container.background
		}

		loginButtonImage.setImageDrawable(ResourceUtils.getDrawable(R.drawable.zomato))

		zLoginButton.apply {
			roundedRectBgDrawableWithStrokeAndFeedback(
				backgroundColor = ResourceUtils.getColor(color.sushi_red_500),
				cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
				strokeColor = ResourceUtils.getColor(color.sushi_red_500),
				rippleColor = ResourceUtils.getColor(color.sushi_red_600)
			)
			clipView(this, ResourceUtils.getDimension(dimen.sushi_spacing_base), 0)
			setOnClickListener(zLoginButtonClickListener)
		}

		phonenumberLogin.apply {
			val dottedUnderlineSpan = DottedUnderlineSpan(
				ResourceUtils.getColor(color.sushi_green_700),
				ResourceUtils.getString(string.phone_number_choice_text),
				context
			)
			val finalSpanBuilderStr = SpannableStringBuilder(ResourceUtils.getString(string.phone_number_choice_text))
			finalSpanBuilderStr.setSpan(
				dottedUnderlineSpan,
				0,
				ResourceUtils.getString(string.phone_number_choice_text).length,
				Spanned.SPAN_INCLUSIVE_EXCLUSIVE
			)
			setText(finalSpanBuilderStr, TextView.BufferType.SPANNABLE)
			setOnClickListener(phoneLoginTextClickListener)
		}

	}

	fun logoutUser() {
		/** Use remove now for the objects which are critically important to be removed from the pref before the api call*/
		PreferencesManager.removeNow(CommonLib.SharedPrefsKeys.USER_ID)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.SHOW_ONBOARDING)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_PHONE)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_NAME)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_EMAIL)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_IMAGE)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.ORDER_ID)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.WALLET_ID)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.REORDER_ELIGIBLE)
		PreferencesManager.removeNow(CommonLib.SharedPrefsKeys.AUTH_KEY)
		PreferencesManager.remove(CommonLib.SharedPrefsKeys.GAME_IDENTIFIER)
		PreferencesManager.removeNow(LocationHelper.CURRENT_ADDRESS_ID)
		QuickDeliveryLib.setNewAddress(
			UserAddress(
				addressId = -1, label = null, location = LocationDetails(
					latitude = LocationHelper.getCurrentLat().toDouble(),
					longitude = LocationHelper.getCurrentLong().toDouble(),
					displayLocation = LocationHelper.getCurrentAddress()
				)
			),
		)
	}

	fun isLoginWithZEnabledFlavour(): Boolean {
		return when (BuildConfig.FLAVOR) {
			HostAppFlavor.LIT.flavor -> false
			else -> true
		}
	}
}
