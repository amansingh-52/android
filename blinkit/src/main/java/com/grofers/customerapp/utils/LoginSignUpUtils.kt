package com.grofers.customerapp.utils

import android.content.Context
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
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.product.ProductUtils
import com.google.android.gms.auth.api.credentials.CredentialPickerConfig
import com.google.android.gms.auth.api.credentials.Credentials
import com.google.android.gms.auth.api.credentials.HintRequest
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.R
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.screens.login.FragmentLogin
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.logging.ZCrashLogger
import io.branch.referral.Branch
import payments.zomato.paymentkit.nativeotp.view.DottedUnderlineSpan

object LoginSignUpUtils {

    const val RC_HINT = 6843
    var isPhoneHintShown = false
    const val INDIAN_MOBILE_NUMBER_DIGITS = 10
    const val ZERO_ZERO = "00"
    const val PLUS = "+"
    const val INDIA_TELEPHONY_CODE = "91"
    var requiresLogin: Boolean = false

    @JvmStatic
    fun fetchLoginHints(fragment: Fragment) {
        val credentialPickerConfig = CredentialPickerConfig.Builder()
            .setShowCancelButton(true)
            .setPrompt(CredentialPickerConfig.Prompt.SIGN_IN)
            .build()
        val hintRequest = HintRequest.Builder().setHintPickerConfig(credentialPickerConfig)
            .setPhoneNumberIdentifierSupported(true)
            .build()
        try {
            fragment.activity?.let {
                val intent = Credentials.getClient(it).getHintPickerIntent(hintRequest)
                fragment.startIntentSenderForResult(
                    intent.intentSender,
                    RC_HINT,
                    null,
                    0,
                    0,
                    0,
                    null
                )
            }
            trackPhoneSelectorImpression()
        } catch (e: Exception) {
        }
    }

    private fun trackPhoneSelectorImpression() {
        ImpressionAnalytics.viewShown(hashMapOf(Pair("event_name", EventConstants.Key.Login.PHONE_INPUT_SELECTOR_IMPRESSION)))
    }

    @JvmStatic
    fun getIndianMobileNumber(mobileNumber: String): String {
        return mobileNumber.substring(mobileNumber.length - INDIAN_MOBILE_NUMBER_DIGITS)
    }

    @JvmStatic
    fun isSimCardPresent(context: Context?): Boolean {
        return context?.let { TelephonyManager.SIM_STATE_READY == (it.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager).simState } ?: false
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
        return isMobileNumberLengthWithinRangeInclusive(mobileNumber,
                INDIAN_MOBILE_NUMBER_DIGITS,
                INDIAN_MOBILE_NUMBER_DIGITS)
    }

    private fun isMobileNumberLengthWithinRangeInclusive(
        mobileNumber: String,
        minLength: Int,
        maxLength: Int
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
        return object : ClickableSpan() {
            override fun onClick(widget: View) {
                val bundle = Bundle()
                bundle.putString(CommonLib.BundleConstants.URL, url)
                (context as? ChangeFragment)?.loadFragment(
                    bundle,
                    FragmentLogin.ID_ABOUT_US_DETAIL, null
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
        context: Context,
        textView: TextView,
        terms: String,
        remoteConfigUtils: RemoteConfigUtils?
    ) {
        val termsOfService = ResourceUtils.getString(R.string.terms)
        val privacyPolicy = ResourceUtils.getString(R.string.privacy_policy)
        val finalSpanBuilderStr = SpannableStringBuilder(terms)
        val cs1: ClickableSpan = getClickableSpan(
            context,
            remoteConfigUtils?.privacyPolicyUrl
        )
        val cs2: ClickableSpan = getClickableSpan(
            context,
            remoteConfigUtils?.termsAndConditionsUrl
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

    fun logoutUser(deleteCart: Boolean) {
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_ID)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.SHOW_ONBOARDING)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_PHONE)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_NAME)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_EMAIL)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.USER_IMAGE)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.ORDER_ID)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.WALLET_ID)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.REORDER_ELIGIBLE)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.AUTH_KEY)
        PreferencesManager.remove(CommonLib.SharedPrefsKeys.GAME_IDENTIFIER)
        AeroBar.removeAerobarAndNotify()

        Branch.getInstance().logout()
        ProductUtils.clearNotifyMeData()
        ChatSdk.resetChatSdk()
    }
}