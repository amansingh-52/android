package com.blinkit.callbacks.monitoring

import com.blinkit.BuildConfig
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerappsdk.monitoring.DroidLibsMonitoringCallback

class BlinkitMonitoringCallback: DroidLibsMonitoringCallback() {

	override fun isDebugLoggingEnabled(): Boolean =
		super.isDebugLoggingEnabled() || BuildConfig.FLAVOR == AppFlavor.DEV.flavor
}
