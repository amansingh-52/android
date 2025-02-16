package com.blinkit.callbacks.consumerappsdk.logging

import com.blinkit.BuildConfig
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerappsdk.init.callbacks.logging.LoggingCallback

class BlinkitLoggingCallback: LoggingCallback {

	override fun isLoggingEnabled(): Boolean = BuildConfig.DEBUG || BuildConfig.FLAVOR == AppFlavor.DEV.flavor
}
