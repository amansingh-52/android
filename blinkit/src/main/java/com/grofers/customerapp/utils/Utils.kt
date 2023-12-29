package com.grofers.customerapp.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.blinkit.blinkitCommonsKit.utils.DeeplinkSource
import com.blinkit.blinkitCommonsKit.utils.helpers.ScreenMetricsHelper
import com.blinkit.deviceperformancemanager.DevicePerformanceManager
import com.blinkit.deviceperformancemanager.constants.PerformanceClass
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Name
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.isFromWeb
import com.grofers.customerapp.base.fcm.NotificationUtil
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants
import com.grofers.customerapp.common.isAppFlyersLink
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.ui.screens.splash.SplashActivity
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.init.QuickDeliveryLib

object Utils {

	private const val PACKAGE = "package"

	fun launchSystemSettingsDialog(activity: BaseActivity<*>, requestCode: Int) {
		val dialogBox: CustomDialogBox =
			activity.supportFragmentManager.findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as CustomDialogBox
		dialogBox.dismiss()
		val intent = Intent()
		intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
		intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
		val uri = Uri.fromParts(
			PACKAGE, activity.packageName, null
		)
		intent.data = uri
		activity.startActivityForResult(
			intent, requestCode
		)
	}

	fun putAttributeInAppLaunchTraces(attribute: String, value: String) {
		PerformanceMonitoringManager.putAttribute(
			PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER, attribute, value
		)
		PerformanceMonitoringManager.putAttribute(
			PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE, attribute, value
		)
		PerformanceMonitoringManager.putAttribute(
			PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE, attribute, value
		)
	}

	fun Int.displayVersionName(): String {
		// 280150531
		val visibleVersion = this % 10000000   // 0150531
		val major = visibleVersion / 10000     // 015
		val minor = ((visibleVersion % 10000) / 10)   // 053
		val patch = (visibleVersion % 10)  // 1

		return "v$major.$minor.$patch"  // v15.53.1
	}

	fun trackAppLaunchEvents() {
		InteractionAnalytics.trackAction(hashMapOf(Constants.EVENT_NAME to AnalyticsEvent.AppLaunch.event))

		InteractionAnalytics.trackAction(
			hashMapOf(
				Constants.EVENT_NAME to AnalyticsEvent.AppLaunchDeviceDetails.event,

				Constants.CPU_LEVEL to DevicePerformanceManager.getPerformanceType(PerformanceClass.CPU).name,
				Constants.MEMORY_LEVEL to DevicePerformanceManager.getPerformanceType(PerformanceClass.MEMORY).name,
				Constants.STORAGE_LEVEL to DevicePerformanceManager.getPerformanceType(PerformanceClass.STORAGE).name,
				Constants.NETWORK_LEVEL to DevicePerformanceManager.getPerformanceType(PerformanceClass.NETWORK).name,
				Constants.BATTERY_LEVEL to DevicePerformanceManager.getPerformanceType(PerformanceClass.BATTERY).name,

				Constants.HEIGHT_IN_PX to ScreenMetricsHelper.screenHeight.toString(),
				Constants.WIDTH_IN_PX to ScreenMetricsHelper.screenWidth.toString(),

				Constants.FONT_SCALE to ScreenMetricsHelper.fontScale.toString(),
				Constants.ZOOM_SCALE to ScreenMetricsHelper.zoomScale.toString(),

				Constants.DEFAULT_DENSITY to ScreenMetricsHelper.defaultDensity.toString(),
				Constants.CURRENT_DENSITY to ScreenMetricsHelper.screenDensityDpi.toString()
			)
		)
	}

	fun trackAppLaunchFromProcessDeath(source: String) {
		InteractionAnalytics.trackAction(
			hashMapOf(
				Constants.EVENT_NAME to AnalyticsEvent.AppLaunchFromProcessDeath.event,
				Constants.SCREEN_SOURCE to source
			)
		)
	}

	fun Intent.getDeeplinkString(): String? = dataString ?: getStringExtra(BundleConstants.DEEPLINK_URI)

	fun setAppEntrySourceForHeaders(intent: Intent?) {
		val entrySource =
			if (intent?.getDeeplinkString() == null) HeaderValues.ENTRY_SOURCE_DEFAULT else HeaderValues.ENTRY_SOURCE_EXTERNAL
		KeyValueCacheUtils.setAppEntrySource(entrySource)
	}

	/**
	 * When Process starts from normal scenarios, activity count is 0 and opening activity is SplashActivity
	 * If it's not Splash Activity, we reset the app by opening home screen.
	 */
	fun isFromProcessDeath(activity: Activity): Boolean =
		QuickDeliveryLib.stackManager.getActivityStackCount() == 0 && activity !is SplashActivity

	fun trackLogoutDialogueOptionClick(source: String?) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				Constants.EVENT_NAME to Name.APP_LOGOUT_DIALOGUE_OPTION_CLICK, EventConstants.Key.CLICK_SOURCE to source
			)
		)
	}

	@DeeplinkSource
	fun getDeeplinkSourceFromBundle(context: Context?, intent: Intent?) = when {
		intent?.getDeeplinkString().isAppFlyersLink(context) -> DeeplinkSource.APPSFLYER
		CleverTapAPI.getNotificationInfo(intent?.extras).fromCleverTap -> DeeplinkSource.CLEVERTAP
		NotificationUtil.isFromNotification(intent) -> DeeplinkSource.FIREBASE
		intent?.isFromWeb() == true -> DeeplinkSource.WEB
		else -> DeeplinkSource.DEFAULT
	}
}
