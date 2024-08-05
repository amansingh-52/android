package com.grofers.customerapp.utils

import android.content.Context
import android.content.pm.PackageManager
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.devlogging.DevLoggingEvent
import com.blinkit.base.core.application.processobserver.AppStateListenersManager
import com.blinkit.base.utility.extensions.currentTime
import com.blinkit.base.utility.extensions.getStackTrace
import com.blinkit.base.utility.extensions.safeLet
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.ACTIVE_APP_ICONS
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.APP_ICON
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.grofers.blinkitanalytics.events.models.EventConstants.Value
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.models.appIcons.AppIcon
import com.grofers.customerapp.common.models.appIcons.AppIconPayload
import com.grofers.customerapp.common.models.appIcons.toAppIcon

object AppIconUtil {

	val appIcon
		get() = currentAppIconPayload.toAppIcon().takeIf { BuildConfig.FLAVOR != HostAppFlavor.LIT.flavor }
			?: AppIcon.getDefaultEnabledIcon()

	private val currentAppIconPayload
		get() = PreferencesManager.getObject(
			APP_ICON, AppIconPayload::class.java, AppIconPayload.getDefaultAppIconPayload()
		)

	fun initialize(applicationContext: Context) {
		// fallback to enable app icon in case all icon gets stuck in disable state
		enableAppIconIfNoneEnabled(applicationContext)
	}

	fun saveAndUpdateAppIcon(appIconPayload: AppIconPayload, applicationContext: Context) {
		saveAppIconToSharedPref(listOf(appIconPayload))
		checkIsAppForegroundAndUpdateAppIcon(applicationContext)
	}

	fun saveAppIconToSharedPref(appIcons: List<AppIconPayload>?) {
		PreferencesManager.putObjectNowIfDebug(APP_ICON, findActiveAppIcon(appIcons))
	}

	fun updateAppIcon(applicationContext: Context) {
		if (appIcon.isEnabled(applicationContext).not()) {
			switchAppIcon(applicationContext)
		}

		handleMultipleAppIconEnabledState(applicationContext)
	}

	private fun switchAppIcon(applicationContext: Context) {
		disableAppIcons(applicationContext)
		enableIcon(applicationContext)
	}

	private fun findActiveAppIcon(appIcons: List<AppIconPayload>?): AppIconPayload {
		val finalAppIconList = appIcons.orEmpty() + currentAppIconPayload
		val currentTimestamp = currentTime

		return finalAppIconList.filter { it.icon != AppIcon.getDefaultEnabledIcon().key }.firstOrNull { appIcon ->
			safeLet(appIcon.startTimestamp, appIcon.endTimestamp) { startTimestamp, endTimestamp ->
				currentTimestamp in startTimestamp until endTimestamp
			} ?: false
		} ?: AppIconPayload.getDefaultAppIconPayload()
	}

	private fun checkIsAppForegroundAndUpdateAppIcon(applicationContext: Context) {
		if (AppStateListenersManager.isInBackground.value) {
			updateAppIcon(applicationContext)
		}
	}

	private fun enableAppIconIfNoneEnabled(applicationContext: Context) {
		if (AppIcon.entries.none { it.isEnabled(applicationContext) }) {
			updateAppIcon(applicationContext)
		}
	}

	private fun disableAppIcons(applicationContext: Context) {

		val packageManager = applicationContext.packageManager

		AppIcon.entries.filter { it != appIcon }.forEach { icon ->
			packageManager.setComponentEnabledSetting(
				icon.componentName, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP
			)
		}
	}

	private fun enableIcon(applicationContext: Context) {

		val packageManager = applicationContext.packageManager

		packageManager.setComponentEnabledSetting(
			appIcon.componentName, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP
		)
	}

	// fallback to enable only 1 app icon in case multiple icon are enabled
	private fun handleMultipleAppIconEnabledState(applicationContext: Context) {

		val multipleEnabledAppIcons =
			AppIcon.entries.filter { it.isComponentEnabled(applicationContext) }.takeIf { it.size > 1 }?.map { it.key }
				?: return

		trackMultipleActiveAppIcons(multipleEnabledAppIcons)
		switchAppIcon(applicationContext)
	}

	private fun trackMultipleActiveAppIcons(enabledAppIcons: List<String>) {
		val enabledIconsString = enabledAppIcons.sorted().joinToString()
		val prevActiveIcons = PreferencesManager.get(ACTIVE_APP_ICONS, "")

		if (prevActiveIcons != enabledIconsString) {
			PreferencesManager.putString(ACTIVE_APP_ICONS, enabledIconsString)
			val stackTrace = getStackTrace()
			Analytics.JUMBO.trackEvent {
				DevLoggingEvent
					.newBuilder(Value.MULTIPLE_APP_ICONS)
					.setScreenSource(enabledIconsString)
					.setErrorDescription(stackTrace)
					.build()
			}
		}
	}
}

