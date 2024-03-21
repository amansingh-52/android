package com.grofers.customerapp.ui.screens.support.utils

import android.util.Pair
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.BuildConfig
import com.zomato.chatsdk.init.ChatSdkNetworkCommunicator

object ChatSdkNetworkCommunicatorImpl: ChatSdkNetworkCommunicator {

	override fun getApiServer(): String? {
		return null
	}

	override fun getZDEVAuth(): Pair<String, String>? {
		return null
	}

	override fun isInternalAppBuild(): Boolean {
		return HostAppHelper.isLoggingEnabled()
	}

	override fun isStagingServerEnabled(): Boolean {
		return PreferencesManager.getBoolean(Common.PREPROD_CHECKED, false)
	}

	override fun stagingServerCookieName(): String {
		return Constants.STAGING_SERVER_COOKIE_NAME
	}

	override fun stagingServerCookieValue(): String {
		return Constants.STAGING_SERVER_COOKIE_VALUE
	}

	override fun getNetworkAppVersion(): Int {
		return BuildConfig.VERSION_CODE_API
	}

	override fun getNetworkClientId(): String {
		return NetworkConstants.HeaderValues.CLIENT_ID
	}
}
