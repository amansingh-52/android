package com.grofers.customerapp.common.models.appIcons

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.blinkit.blinkitCommonsKit.utils.ShareUtils.PlayStore.PLAY_STORE_PACKAGE_NAME
import com.grofers.customerapp.BlinkitApplication

enum class AppIcon(val key: String) {

	DEFAULT("DEFAULT"), HFS("HFS"), INDEPENDENCE("INDEPENDENCE"), RAKHI("RAKHI");

	val componentName by lazy {
		ComponentName(BlinkitApplication.getApplicationContext(), "$PLAY_STORE_PACKAGE_NAME.$key")
	}

	companion object {

		// Need to update this and Remote Config Default value if Default Icon changed from Manifest
		fun getDefaultEnabledIcon() = DEFAULT
	}

	fun isEnabled(applicationContext: Context): Boolean {
		val iconEnabledState = applicationContext.packageManager.getComponentEnabledSetting(this.componentName)
		return (iconEnabledState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED || (iconEnabledState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && this == getDefaultEnabledIcon()))
	}
}

fun String?.toAppIcon(): AppIcon {
	return AppIcon.values().find { it.key == this } ?: AppIcon.getDefaultEnabledIcon()
}
