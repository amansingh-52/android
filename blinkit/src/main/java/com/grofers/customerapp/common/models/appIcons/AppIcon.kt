package com.grofers.customerapp.common.models.appIcons

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.APP_ICON
import com.blinkit.blinkitCommonsKit.utils.ShareUtils.PlayStore.PLAY_STORE_PACKAGE_NAME
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.BlinkitApplication
import java.io.Serializable

enum class AppIcon(val key: String) {

	DEFAULT("DEFAULT"), HFS("HFS"), CHRISTMAS("CHRISTMAS"), NEW_YEAR("NEW_YEAR");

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

fun AppIconPayload?.toAppIcon() = AppIcon.values().find { it.key == this?.icon }

fun HashMap<String, String>.toAppIconPayload() =
	AppIconPayload(_icon = this[APP_ICON], iconTimestamp = this[AppIconPayload.ICON_TIMESTAMP]?.toLongOrNull())

data class AppIconPayload(
	@SerializedName(APP_ICON) @Expose private val _icon: String? = null,
	@SerializedName(ICON_TIMESTAMP) @Expose val iconTimestamp: Long? = null
): Serializable {

	val icon: String?
		get() = _icon?.uppercase()

	companion object {

		const val ICON_TIMESTAMP = "icon_timestamp"
	}
}


