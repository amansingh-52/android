package com.grofers.customerapp.ui.screens.support.utils

import android.util.Pair
import com.zomato.chatsdk.init.ChatSdkNetworkCommunicator

object ChatSdkNetworkCommunicatorImpl: ChatSdkNetworkCommunicator {
    override fun getApiServer(): String? {
       return null
    }

    override fun getZDEVAuth(): Pair<String, String>? {
        return null
    }

    override fun isInternalAppBuild(): Boolean {
        return false
    }

    override fun isStagingServerEnabled(): Boolean {
        return false
    }

    override fun stagingServerCookieName(): String {
       return Constants.STAGING_SERVER_COOKIE_NAME
    }

    override fun stagingServerCookieValue(): String {
       return Constants.STAGING_SERVER_COOKIE_VALUE
    }
}