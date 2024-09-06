package com.blinkit.callbacks

import com.blinkit.BuildConfig
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.consumerappsdk.monitoring.DroidLibsMonitoringCallback

class BlinkitMonitoringCallback: DroidLibsMonitoringCallback() {

	override fun isDebugLoggingEnabled(): Boolean =
		super.isDebugLoggingEnabled() || BuildConfig.FLAVOR == HostAppFlavor.DEV.flavor
}
