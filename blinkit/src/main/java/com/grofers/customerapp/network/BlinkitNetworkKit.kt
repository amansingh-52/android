package com.grofers.customerapp.network

import android.content.Context
import com.grofers.customerapp.network.NetworkConstants.BLINKIT_TAG
import com.zomato.commons.network.NetworkConfig
import com.zomato.commons.network.NetworkKitInitializer
import com.zomato.commons.network.retrofit.RetrofitHelper

object BlinkitNetworkKit {
    fun initialize(appContext: Context, networkConfig: NetworkConfig) {
        NetworkKitInitializer.initializeLibraryWithoutPinning(
            appContext,
            networkConfig,
            BLINKIT_TAG
        )
    }
}