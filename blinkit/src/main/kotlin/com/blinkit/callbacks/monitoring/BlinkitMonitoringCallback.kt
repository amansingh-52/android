package com.blinkit.callbacks.monitoring

import com.blinkit.BuildConfig
import com.blinkit.commons.ui.base.preferences.constants.Constants.Common.ENABLE_RV_LOGGING
import com.blinkit.commons.core.utils.sharedPreferencesManager
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerapp.monitoring.DroidLibsMonitoringCallback

class BlinkitMonitoringCallback: DroidLibsMonitoringCallback() {

	override fun isDebugLoggingEnabled(): Boolean =
		super.isDebugLoggingEnabled() || BuildConfig.FLAVOR == AppFlavor.DEV.flavor

	override fun shouldEnableRvLogging(): Boolean = sharedPreferencesManager.getBoolean(ENABLE_RV_LOGGING, false)
}
