package com.grofers.customerapp.utils

import android.content.Context
import android.content.pm.PackageManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.APP_ICON
import com.blinkit.blinkitCommonsKit.utils.helpers.AppForegroundTriggerManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.models.appIcons.AppIcon
import com.grofers.customerapp.common.models.appIcons.AppIconPayload
import com.grofers.customerapp.common.models.appIcons.toAppIcon

object AppIconUtil {

	private val appIcon
		get() = currentAppIconPayload.toAppIcon().takeIf { BuildConfig.FLAVOR != HostAppFlavor.LIT.flavor }
			?: AppIcon.getDefaultEnabledIcon()

	private val currentAppIconPayload
		get() = PreferencesManager.getObject(APP_ICON, AppIconPayload::class.java, AppIconPayload())

	fun initialize(applicationContext: Context) {
		// fallback to enable app icon in case all icon gets stuck in disable state
		enableAppIconIfNoneEnabled(applicationContext)
	}

	fun saveAndUpdateAppIcon(appIconPayload: AppIconPayload, applicationContext: Context) {
		saveAppIconToSharedPref(appIconPayload)
		checkIsAppForegroundAndUpdateAppIcon(applicationContext)
	}

	fun saveAppIconToSharedPref(appIconPayload: AppIconPayload?) {
		if (shouldPutAppIconPayloadInSharedPref(appIconPayload).not()) return

		PreferencesManager.putObject(APP_ICON, appIconPayload)
	}

	fun updateAppIcon(applicationContext: Context) {
		if (appIcon.isEnabled(applicationContext).not()) {
			disableAppIcons(applicationContext)
			enableIcon(applicationContext)
		}
	}

	private fun shouldPutAppIconPayloadInSharedPref(appIconPayload: AppIconPayload?): Boolean = when {

		appIconPayload?.icon.isNullOrBlank() || appIconPayload?.iconTimestamp == null -> false

		(currentAppIconPayload.iconTimestamp ?: 0L) >= appIconPayload.iconTimestamp -> false

		else -> true
	}

	private fun checkIsAppForegroundAndUpdateAppIcon(applicationContext: Context) {
		if (AppForegroundTriggerManager.isInBackground) {
			updateAppIcon(applicationContext)
		}
	}

	private fun enableAppIconIfNoneEnabled(applicationContext: Context) {
		if (AppIcon.values().none { it.isEnabled(applicationContext) }) {
			updateAppIcon(applicationContext)
		}
	}

	private fun disableAppIcons(applicationContext: Context) {

		val packageManager = applicationContext.packageManager

		AppIcon.values().filter { it != appIcon }.forEach { icon ->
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
}

