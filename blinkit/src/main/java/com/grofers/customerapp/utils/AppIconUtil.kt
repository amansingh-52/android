package com.grofers.customerapp.utils

import android.content.Context
import android.content.pm.PackageManager
import com.grofers.customerapp.common.models.appIcons.AppIcon

object AppIconUtil {

	fun initialize(applicationContext: Context) {
		// fallback to enable app icon in case all icon gets stuck in disable state
		enableAppIconIfNoneEnabled(applicationContext)
	}

	private fun enableAppIconIfNoneEnabled(applicationContext: Context) {
		if (AppIcon.values().none { it.isEnabled(applicationContext) }) {
			setAppIcon(applicationContext, AppIcon.getDefaultEnabledIcon())
		}
	}

	fun setAppIcon(applicationContext: Context, newIcon: AppIcon) {
		if (newIcon.isEnabled(applicationContext).not()) {
			disableAppIcons(applicationContext, newIcon)
			enableIcon(applicationContext, newIcon)
		}
	}

	private fun disableAppIcons(applicationContext: Context, newIcon: AppIcon) {

		val packageManager = applicationContext.packageManager

		AppIcon.values().filter { it != newIcon }.forEach { icon ->

			packageManager.setComponentEnabledSetting(
				icon.componentName,
				PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
				PackageManager.DONT_KILL_APP
			)
		}
	}

	private fun enableIcon(applicationContext: Context, newIcon: AppIcon) {
		val packageManager = applicationContext.packageManager

		packageManager.setComponentEnabledSetting(
			newIcon.componentName,
			PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
			PackageManager.DONT_KILL_APP
		)
	}
}

