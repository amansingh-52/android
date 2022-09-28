package com.grofers.customerapp.network

import android.content.Context
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.BLINKIT_TAG
import com.zomato.commons.common.NetworkCommunicator
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.NetworkConfig
import com.zomato.commons.network.NetworkKitInitializer

object BlinkitNetworkKit {
    fun initialize(appContext: Context, networkConfig: NetworkConfig) {
        NetworkKitInitializer.initializeAppWithoutPinning(
            appContext,
            networkConfig,
            appContext as NetworkCommunicator,
            BLINKIT_TAG
        )
        ZCrashLogger.dropUIBreadCrumb(
            this.javaClass.name,
            ZCrashLogger.UI_TYPE.APPLICATION,
            ZCrashLogger.UI_EVENT_TYPE.CREATED
        )
    }
}