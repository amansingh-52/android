package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.base.firebase.analytics.FirebaseAnalyticsLogger
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.ProductUtil
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.chatsdk.init.ChatSdk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppLogout {

	private val logoutRepo by lazy { LogoutRepo() }

	suspend fun logoutUser(makeApiCall: Boolean = true, shouldLogoutFromAllDevices: Boolean = false): Boolean {
		var isLogoutSuccessful = true
		if (makeApiCall) {
			isLogoutSuccessful = with(logoutRepo) {
				if (shouldLogoutFromAllDevices) fetchLogoutFromAllDevicesData().success
				else fetchLogoutData().success
			} ?: false
		}
		if (isLogoutSuccessful && LoginSignUpUtils.isUserLoggedIn()) {
			QuickDeliveryLib.logout()
			PreferencesManager.removeNow(NetworkConstants.Headers.ACCESS_TOKEN)
			PreferencesManager.remove(Constants.SharedPrefsKeys.FEEDING_INDIA_BOTTOM_SHEET_STATE_SUBMITTED)
			QuickDeliveryLib.preferencesDBManager.removeItemSuspending(SharedPrefsKeys.CART_SHARE_ICON_PREF_NAME)
			QuickDeliveryLib.preferencesDBManager.removeItemSuspending(SharedPrefsKeys.OFSE_DETAIL_PAGE_DISMISSED_PREF_NAME)
			ConfigCall.invalidate()
			LoginSignUpUtils.logoutUser()
			withContext(Dispatchers.Main) {
				AeroBar.removeAerobarAndNotify()
				AeroBarV2.clearAllAerobarAndObservables()
				ProductUtil.clearNotifyMeData()
				ChatSdk.resetChatSdk()
			}
			BlinkitAnalyticsLibCommunicatorImpl.onAppLogout()
			BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
				UserModel(
					null,
					_androidId = DeviceInfo.getAndroidId()
				)
			)
			FirebaseCrashLogger.resetUserId()
			FirebaseAnalyticsLogger.resetUserId()
		}
		return isLogoutSuccessful
	}
}
