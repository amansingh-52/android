package com.grofers.customerapp.uikit

import android.app.Application
import com.grofers.quickdelivery.QuickDeliveryLib
import com.zomato.ui.lib.init.UIKit

fun initialize(application: Application) {
    UIKit.initialize(
        application,
        QuickDeliveryLib.getQuickDeliveryCommunicator()
            .getUIKitBridgeProvider(UIKitBridgeProviderImpl)
    )
}