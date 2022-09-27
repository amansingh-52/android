package com.grofers.customerapp.ui.screens.login

import android.content.Context
import android.os.Build
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.truecaller.android.sdk.ITrueCallback
import com.truecaller.android.sdk.TruecallerSDK
import com.truecaller.android.sdk.TruecallerSdkScope
import com.zomato.commons.logging.ZCrashLogger

class TruecallerSdkManager {
    fun initTruecaller(
        context: Context,
        callback: ITrueCallback,
        remoteConfigUtils: RemoteConfigUtils
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            val trueCallerSdkScope = TruecallerSdkScope.Builder(context, callback)
                .consentMode(TruecallerSdkScope.CONSENT_MODE_BOTTOMSHEET)
                .privacyPolicyUrl(remoteConfigUtils.privacyPolicyUrl)
                .termsOfServiceUrl(remoteConfigUtils.termsAndConditionsUrl)
                .build()
            TruecallerSDK.init(trueCallerSdkScope)
        }
    }


    fun trackTruecallerClicked() {
        InteractionAnalytics.trackClick(
            hashMapOf(
                Pair(
                    "event_name",
                    EventConstants.Key.Login.TRUECALLER_LOGIN_TAPPED
                )
            )
        )
    }

    fun onTrueCallerClicked(activity: FragmentActivity) {
        if (!activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        trackTruecallerClicked()
        if (TruecallerSDK.getInstance().isUsable) {
            TruecallerSDK.getInstance()?.getUserProfile(activity)
        }
    }

    fun getTruecallerSdkInstanceSafely(
        context: Context,
        callback: ITrueCallback,
        remoteConfigUtils: RemoteConfigUtils
    ): TruecallerSDK {
        return try {
            TruecallerSDK.getInstance()
        } catch (e: RuntimeException) {
            ZCrashLogger.logAndPrintException(e)
            initTruecaller(context, callback, remoteConfigUtils)
            TruecallerSDK.getInstance()
        }
    }

}