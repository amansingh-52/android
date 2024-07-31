package com.grofers.customerapp.common.models.appIcons

import android.content.ComponentName
import android.content.Context
import android.content.pm.ComponentInfo
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.APP_ICON
import com.blinkit.blinkitCommonsKit.utils.ShareUtils.PlayStore.PLAY_STORE_PACKAGE_NAME
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.BlinkitApplication
import java.io.Serializable
import java.util.Collections

enum class AppIcon(val key: String) {

	DEFAULT("DEFAULT"), HFS("HFS"), RAKHI("RAKHI"), INDEPENDENCE_DAY("INDEPENDENCE_DAY");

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

	fun isComponentEnabled(applicationContext: Context): Boolean {
		val pm = applicationContext.packageManager
		val componentEnabledSetting = pm.getComponentEnabledSetting(componentName)
		return when (componentEnabledSetting) {
			PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
			PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
			else -> try {
				val packageInfo = pm.getPackageInfo(applicationContext.packageName, PackageManager.GET_ACTIVITIES)

				val components = arrayListOf<ComponentInfo>()
				if (packageInfo.activities != null) Collections.addAll(components, *packageInfo.activities)

				components.find { it.name == componentName.className }?.isEnabled ?: false
			} catch (e: NameNotFoundException) {
				false
			}
		}
	}
}

fun AppIconPayload?.toAppIcon() = AppIcon.entries.find { it.key == this?.icon }

fun getAppIconPayload(map: HashMap<String, String>) = AppIconPayload(
	_icon = map[APP_ICON],
	startTimestamp = map[AppIconPayload.START_TIMESTAMP]?.toLongOrNull(),
	endTimestamp = map[AppIconPayload.END_TIMESTAMP]?.toLongOrNull()
)

/**
 * startTimestamp & endTimestamp expects Epoch timestamp (GMT) in millis
 */
data class AppIconPayload(
	@SerializedName(APP_ICON) @Expose private val _icon: String? = null,
	@SerializedName(START_TIMESTAMP) @Expose val startTimestamp: Long? = null,
	@SerializedName(END_TIMESTAMP) @Expose val endTimestamp: Long? = null
): Serializable {

	val icon: String?
		get() = _icon?.uppercase()

	companion object {

		const val START_TIMESTAMP = "start_timestamp"
		const val END_TIMESTAMP = "end_timestamp"

		fun getDefaultAppIconPayload() = AppIconPayload(
			_icon = AppIcon.getDefaultEnabledIcon().key, startTimestamp = 0L, endTimestamp = Long.MAX_VALUE
		)
	}
}


