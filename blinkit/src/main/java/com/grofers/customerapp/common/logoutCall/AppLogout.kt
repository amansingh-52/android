package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.logging.ZCrashLogger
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
            AppRefreshHelper.triggerAppRefresh(
                AppRefreshTrigger.LOGOUT,
                AppRefreshData(AppRefreshState.TRIGGERED)
            )
            ConfigCall.invalidate()
            withContext(Dispatchers.Main) {
                LoginSignUpUtils.logoutUser(false)
            }
            BlinkitAnalyticsLibCommunicatorImpl.onAppLogout()
            BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
                UserModel(
                    null,
                    AnalyticsDefaultValue.STRING.value,
                    AnalyticsDefaultValue.STRING.value
                )
            )
            ZCrashLogger.setUserIdentifier("null")
            ZCrashLogger.setString(CommonLib.SharedPrefsKeys.USER_ID, "null")
        }
        return isLogoutSuccessful
    }
}