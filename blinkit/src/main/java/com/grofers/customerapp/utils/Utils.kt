package com.grofers.customerapp.utils

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.util.Consumer
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Name
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.ui.screens.splash.SplashActivity
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.init.QuickDeliveryLib
import timber.log.Timber

object Utils {

	private const val PACKAGE = "package"
	private const val WORK_MANAGER_DB = "androidx.work.util.preferences"
	private const val WORK_MANGER_SHARED_PREF = "androidx.work.util.preferences"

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

	fun getWorkManagerInitializationExceptionHandler(
		context: Application, initialize: () -> Unit
	): Consumer<Throwable> = object: Consumer<Throwable> {

		var retryCount = 0

		override fun accept(t: Throwable) {

			if (retryCount < 3) {

				retryCount++

				// Ref: https://stackoverflow.com/a/77458951
				with(context) {
					deleteDatabase(WORK_MANAGER_DB)
					getSharedPreferences(
						WORK_MANGER_SHARED_PREF, android.content.Context.MODE_PRIVATE
					)?.edit()?.clear()?.apply()
					initialize()
				}
			} else {
				Timber.e(t)
				throw t
			}
		}
	}
}
