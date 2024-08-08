package com.grofers.customerapp.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.fragment.app.FragmentActivity
import com.blinkit.analytics.jumbo.constants.JumboTable
import com.blinkit.base.core.analytics.ScreenTracker
import com.blinkit.base.utility.activitystackmanager.ActivityStackManager
import com.blinkit.blinkitCommonsKit.base.ui.fragment.BaseFragment
import com.blinkit.blinkitCommonsKit.models.base.QDActivityModel
import com.blinkit.crashmonitoring.CrashMonitoring
import com.blinkit.crashmonitoring.constants.UIEvent
import com.blinkit.crashmonitoring.constants.UIType
import com.blinkit.devicedetails.DeviceDetails
import com.blinkit.performance.Performance
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.networking.AnalyticsConfig
import com.grofers.blinkitanalytics.networking.EventConfig
import com.grofers.blinkitanalytics.networking.IntegrationConfig
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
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
				Constants.APP_INSTALLED to AppInfoUtils.getAppInstalledList().joinToString(","),
				Constants.DATA1 to DeviceDetails.getLocale(),
				Constants.DATA2 to DeviceDetails.getLanguageTag(),
				Constants.DATA3 to DeviceDetails.getTimeZone(),
				Constants.DATA4 to "${DeviceDetails.getNetworkCountryIso()}_${DeviceDetails.getSimCountryIso()}",
			)
		)
	}

	/**
	 * When Process starts from normal scenarios, activity count is 0 and opening activity is SplashActivity
	 * If it's not Launcher Activity, we reset the app by opening home screen.
	 */
	fun isFromProcessDeath(activity: Activity): Boolean =
		ActivityStackManager.getActivityStackCount() == 0 && (activity.intent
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
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.BLINKIT_APP_EVENTS)),
						Destination.CLEVERTAP.name to null,
						Destination.FIREBASE.name to null,
						Destination.APPSFLYER.name to null
					)
				),
				AnalyticsEvent.AppLaunchTraits.event to EventConfig(
					hashMapOf(
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.BLINKIT_APP_EVENTS)),
						Destination.FIREBASE.name to null
					)
				),
				ScreenEventName.Homepage.event to EventConfig(
					hashMapOf(
						Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.BLINKIT_APP_EVENTS)),
						Destination.CLEVERTAP.name to null,
						Destination.FIREBASE.name to null
					)
				),
			)
		)
	}

	fun startAppLaunchTraces() {
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_SPLASH_COMPLETE)
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_FEED_RENDER)
		Performance.FIREBASE.startTrace(AppLaunch.APP_LAUNCH_TO_CONFIG_RESPONSE)
	}

	fun getFragmentFromDeeplink(
		deeplink: String?, isViewPagerFragment: Boolean = false, showLoader: Boolean = true
	): BaseFragment? {
		return deeplink?.takeIf { it.isNotEmpty() }?.let {
			((BlinkitModelFetcher.getModel(it)
				?: QuickDeliveryLib.fetchPageModel(it)) as? QDActivityModel)?.createFragmentInstance(
				isViewPagerFragment, showLoader
			)
		}
	}

	fun getCurrentPageName(): String = with(
		ActivityStackManager.peekRunningActivity()?.get() as? FragmentActivity
	) {
		this?.supportFragmentManager?.fragments
			?.filterNotNull()
			?.find { it.userVisibleHint || it.isVisible }
			?.let { (it as? ScreenTracker)?.getScreenName() } ?: this?.javaClass?.simpleName.orEmpty()
	}

	fun dropBreadCrumb(@UIEvent event: String, description: String? = null) {
		CrashMonitoring.FIREBASE.dropUIBreadCrumb(
			UIType.APPLICATION, event, javaClass.canonicalName ?: javaClass.simpleName, description
		)
	}

	fun isMonitoringEnabled(remoteConfigUtils: RemoteConfigUtils, event: String, defaultValue: Boolean = true) =
		remoteConfigUtils.getConfigJsonString(event)?.toBooleanStrictOrNull() ?: defaultValue

	fun Int.isInternationalCountryCode() = this != 91
}
