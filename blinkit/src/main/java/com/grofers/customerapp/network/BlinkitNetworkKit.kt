package com.grofers.customerapp.network

import android.content.Context
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.constants.UIEventType
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.constants.UIType
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.BLINKIT_TAG
import com.zomato.commons.common.NetworkCommunicator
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
        FirebaseCrashLogger.dropUIBreadCrumb(
            this.javaClass.name,
            UIType.APPLICATION,
            UIEventType.CREATED
        )
    }
}