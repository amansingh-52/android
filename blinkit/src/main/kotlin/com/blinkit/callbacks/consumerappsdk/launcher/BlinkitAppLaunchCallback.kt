package com.blinkit.callbacks.consumerappsdk.launcher

import com.blinkit.R
import com.blinkit.consumerappsdk.init.callbacks.launcher.AppLaunchCallback
import com.blinkit.home.HomeActivity

class BlinkitAppLaunchCallback: AppLaunchCallback {

	override fun getLauncherActivityClass(): Class<*> = HomeActivity::class.java

	override fun getDefaultSplashImage(): Int = R.drawable.app_logo_splash
}
