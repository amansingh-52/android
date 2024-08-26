package com.blinkit.callbacks

import android.content.Context
import com.blinkit.BuildConfig
import com.blinkit.analytics.constants.AppType
import com.blinkit.consumerappsdk.analytics.callbacks.DroidLibsAnalyticsCallback

class BlinkitAnalyticsCallback(context: Context): DroidLibsAnalyticsCallback(context) {

	override fun getAppType(): String = AppType.BLINKIT_ANDROID
	override fun getAppVersionName(): String = BuildConfig.VERSION_NAME
	override fun getAppVersionCode(): Int = BuildConfig.VERSION_CODE
	override fun getAppFlavor(): String = BuildConfig.FLAVOR
}
