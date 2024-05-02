package com.grofers.customerapp.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent.AppLaunchDeviceDetails
import com.blinkit.performance.Performance
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.integrations.jumbo.constants.JumboTable
import com.grofers.blinkitanalytics.networking.AnalyticsConfig
import com.grofers.blinkitanalytics.networking.EventConfig
import com.grofers.blinkitanalytics.networking.IntegrationConfig
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkEventName
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.performance.constants.Traces
import com.grofers.quickdelivery.common.performance.constants.Traces.AppLaunch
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
		QuickDeliveryLib.stackManager.getActivityStackCount() == 0 && (activity.intent
			.hasCategory(Intent.CATEGORY_LAUNCHER)
			.not() && activity !is HomeActivity)

	fun trackLogoutDialogueOptionClick(source: String?) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				Constants.EVENT_NAME to EventConstants.Name.APP_LOGOUT_DIALOGUE_OPTION_CLICK,
				EventConstants.Key.CLICK_SOURCE to source
			)
		)
	}

	fun addDefaultEventDestinations() {
		AnalyticsManager.defaultAnalyticsConfig = AnalyticsConfig(
			hashMapOf(
				AnalyticsEvent.AppLaunch.event to EventConfig(
					hashMapOf(
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.DEFAULT)),
						Destination.CLEVERTAP.name to null,
						Destination.FIREBASE.name to null,
						Destination.APPSFLYER.name to null
					)
				),
				AnalyticsEvent.AppLaunchTraits.event to EventConfig(
					hashMapOf(
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.DEFAULT)),
						Destination.FIREBASE.name to null
					)
				),
				ScreenEventName.Homepage.event to EventConfig(
					hashMapOf(
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.DEFAULT)),
						Destination.CLEVERTAP.name to null,
						Destination.FIREBASE.name to null
					)
				),
				getJumboEventData(AnalyticsEvent.AppLaunchFromProcessDeath.event, JumboTable.APP_ERROR_METRICS),
				getJumboEventData(AppLaunchDeviceDetails.event, JumboTable.APP_ERROR_METRICS),
				getJumboEventData(Traces.ApplicationOnCreate.NAME, JumboTable.APP_METRIC_EVENTS),
				getJumboEventData(EventConstants.Name.APP_STARTUP_ERROR, JumboTable.APP_ERROR_METRICS),
				getJumboEventData(EventConstants.Name.SPLASH_SCREEN_ERROR, JumboTable.APP_ERROR_METRICS),
				getJumboEventData(EventConstants.Name.NO_CONTENT_VIEWED, JumboTable.APP_ERROR_METRICS),
				getJumboEventData(DeeplinkEventName.DEEPLINK_RECEIVED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEEPLINK_PROCESSED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEEPLINK_HANDLED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEEPLINK_FAILED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEFERRED_CLIENT_DEEPLINK_RECEIVED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEFERRED_CLIENT_RESULT_FOUND, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEFERRED_CLIENT_RESULT_ERROR, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.DEFERRED_CLIENT_DEEPLINK_HANDLED, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.APPSFLYER_APP_OPEN_ATTRIBUTION_SUCCESS, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.APPSFLYER_APP_OPEN_ATTRIBUTION_FAILURE, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.APPSFLYER_CONVERSION_SUCCESS, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(DeeplinkEventName.APPSFLYER_CONVERSION_FAILURE, JumboTable.DEEPLINK_EVENTS),
				getJumboEventData(EventConstants.Name.CRASH_DETECTED, JumboTable.APP_ERROR_METRICS),
			)
		)
	}

	fun startAppLaunchTraces() {
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_SPLASH_COMPLETE)
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_FEED_RENDER)
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_CONFIG_RESPONSE)
	}

	private fun getJumboEventData(eventName: String, @JumboTable tableName: String) =
		eventName to EventConfig(hashMapOf(Destination.JUMBO.name to IntegrationConfig(listOf(tableName))))
}
