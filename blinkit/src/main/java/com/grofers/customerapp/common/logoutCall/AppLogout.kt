package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppLogout {

    private val logoutRepo by lazy { LogoutRepo() }

    suspend fun logoutUser(makeApiCall: Boolean = true): Boolean {
        var isLogoutSuccessful: Boolean = true
        if (makeApiCall) {
            isLogoutSuccessful = logoutRepo.fetchLogoutData().success ?: false
        }
        if (isLogoutSuccessful && LoginSignUpUtils.isUserLoggedIn()) {
            QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
            PreferencesManager.remove(NetworkConstants.Headers.ACCESS_TOKEN)
            ConfigCall.invalidate()
            withContext(Dispatchers.Main) {
                LoginSignUpUtils.logoutUser(false)
            }
            BlinkitAnalyticsLibCommunicatorImpl.onAppLogout()
            BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
                UserModel(
                    null
                )
            )
            FirebaseCrashLogger.setUserId("null")
            FirebaseCrashLogger.setKey(CommonLib.SharedPrefsKeys.USER_ID, "null")
        }
        return isLogoutSuccessful
    }
}