package com.blinkit.callbacks.consumerappsdk.appicon

import com.blinkit.BuildConfig
import com.blinkit.constants.appicon.BlinkitAppIcon
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerapp.appicon.base.AppIcon
import com.blinkit.consumerapp.init.callbacks.appicon.AppIconCallback

class BlinkitAppIconCallback : AppIconCallback {

	override fun isAppIconSwitcherEnabled(): Boolean = BuildConfig.FLAVOR != AppFlavor.LIT.flavor

	override fun getDefaultAppIcon(): AppIcon = BlinkitAppIcon.DEFAULT
	override fun getAppIconList(): List<AppIcon> = BlinkitAppIcon.entries
}
