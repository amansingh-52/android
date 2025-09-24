package com.blinkit.constants.appicon

import android.content.ComponentName
import com.blinkit.BlinkitApplication
import com.blinkit.constants.Constants
import com.blinkit.consumerapp.appicon.base.AppIcon

enum class BlinkitAppIcon : AppIcon {

	DEFAULT,
	HFS,
	NAVARATRI,
	DIWALI;

	override val key: String = name

	override val componentName by lazy {
		ComponentName(BlinkitApplication.getApplicationContext(), "${Constants.PLAY_STORE_PACKAGE_NAME}.${key}")
	}
}
