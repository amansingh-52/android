package com.blinkit.callbacks

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.appupdate.InAppUpdateUtils
import com.blinkit.base.utility.extensions.runSafelyWithLog
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.consumerappsdk.init.callbacks.ConsumerAppSdkCallback
import com.blinkit.home.HomeActivity
import com.zomato.commons.helpers.ResourceUtils
import okhttp3.Interceptor

class BlinkitConsumerAppSdkCallback(private val context: Context): ConsumerAppSdkCallback {

	override fun getApplicationContext(): Context = context

	// Launcher Callbacks
	override fun getLauncherActivityClass(): Class<*> = HomeActivity::class.java

	// Secrets Callbacks
	override fun getAppsflyerSdkKey(): String = BuildConfig.APPS_FLYER_KEY
	override fun getMicrosoftClaritySdkProjectId(): String = BuildConfig.CLARITY_SDK_PROJECT_ID
	override fun getGoogleMapsAPIKey(): String = ResourceUtils.getString(R.string.maps_api_key)

	// In App Update Callbacks
	override fun checkForInAppUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		InAppUpdateUtils.checkForUpdate(activity, appUpdateData)
	}

	override fun handleLauncherActivityResult(requestCode: Int, resultCode: Int) {
		InAppUpdateUtils.handleActivityResult(requestCode, resultCode)
	}

	override fun getAvailableAppVersionCode(): Int? = InAppUpdateUtils.availableAppVersionCode
	override fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		InAppUpdateUtils.setAvailableAppVersionCode(config)
	}

	// Network Callbacks
	override fun getCustomLoggingInterceptor(): Interceptor? = runSafelyWithLog {
		Class
			.forName("com.blinkit.network.NetworkLogger")
			.getMethod("getNetworkLoggerInstance", Context::class.java)
			.invoke(null, context) as Interceptor?
	}

	// Notification Callbacks
	override fun getNotificationIcon(): Int = R.mipmap.ic_launcher
}
