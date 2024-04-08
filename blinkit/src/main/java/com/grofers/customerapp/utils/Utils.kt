package com.grofers.customerapp.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Name
import com.grofers.blinkitanalytics.screen.ScreenEventName.Homepage
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.ui.screens.home.HomeActivity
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

	fun Int.displayVersionName(): String {
		// 280150531
		val visibleVersion = this % 10000000   // 0150531
		val major = visibleVersion / 10000     // 015
		val minor = ((visibleVersion % 10000) / 10)   // 053
		val patch = (visibleVersion % 10)  // 1

		return "v$major.$minor.$patch"  // v15.53.1
	}

	fun trackAppLaunchEvents() {
		InteractionAnalytics.trackAction(
			hashMapOf(
				Constants.EVENT_NAME to AnalyticsEvent.AppLaunch.event,
				Constants.APP_INSTALLED to AppInfoUtils.getAppInstalledList().joinToString(",")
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

	/**
	 * When Process starts from normal scenarios, activity count is 0 and opening activity is SplashActivity
	 * If it's not Launcher Activity, we reset the app by opening home screen.
	 */
	fun isFromProcessDeath(activity: Activity): Boolean =
		QuickDeliveryLib.stackManager.getActivityStackCount() == 0 && (activity.intent.hasCategory(Intent.CATEGORY_LAUNCHER).not() && activity !is HomeActivity)

	fun trackLogoutDialogueOptionClick(source: String?) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				Constants.EVENT_NAME to Name.APP_LOGOUT_DIALOGUE_OPTION_CLICK, EventConstants.Key.CLICK_SOURCE to source
			)
		)
	}

	fun addDefaultEventDestinations() {
		AnalyticsManager.addDefaultEventDestinations(
			hashMapOf(
				AnalyticsEvent.AppLaunch.event to arrayListOf(
					Destination.JUMBO.name,
					Destination.CLEVERTAP.name,
					Destination.FIREBASE.name,
					Destination.APPSFLYER.name
				),
				AnalyticsEvent.AppLaunchTraits.event to arrayListOf(
					Destination.JUMBO.name,
					Destination.FIREBASE.name
				),
				Homepage.event to arrayListOf(
					Destination.JUMBO.name,
					Destination.CLEVERTAP.name,
					Destination.FIREBASE.name),
			)
		)
	}

	fun startAppLaunchTraces() {
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE)
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER)
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
	}

}
