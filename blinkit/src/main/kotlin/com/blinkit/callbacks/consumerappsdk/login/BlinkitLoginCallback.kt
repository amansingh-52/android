package com.blinkit.callbacks.consumerappsdk.login

import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.blinkit.constants.Constants
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerappsdk.init.callbacks.login.LoginCallback
import com.blinkit.consumerappsdk.init.callbacks.login.LoginCallback.LoginUIConfig
import com.blinkit.consumerappsdk.init.callbacks.login.LoginCallback.LoginVersion
import com.blinkit.consumerappsdk.init.callbacks.login.LoginCallback.ZomatoLoginConfig
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.utils.BaseThemeUtils
import com.zomato.ui.lib.data.media.Media

class BlinkitLoginCallback: LoginCallback {

	override fun getLoginVersion(): String = LoginVersion.V1

	override fun getLoginUIConfig(): LoginUIConfig = LoginUIConfig(
		R.drawable.app_logo_rounded, HostAppType.BLINKIT.type, Media(
			Media.MEDIA_TYPE_LOTTIE, AnimationData(
				imageName = if (BaseThemeUtils.isDarkThemeEnabled()) Constants.Login.LOTTIE_NAME_DARK else Constants.Login.LOTTIE_NAME,
				heightRatio = Constants.Login.LOTTIE_ASPECT_RATIO,
				repeat = true
			)
		)
	)

	override fun getZomatoLoginConfig(): ZomatoLoginConfig = ZomatoLoginConfig(true, getZomatoLoginClientId())

	private fun getZomatoLoginClientId(): String =
		if (BuildConfig.FLAVOR == AppFlavor.LIT.flavor) Constants.Login.LIT_LOGIN_CLIENT_ID else Constants.Login.DEFAULT_LOGIN_CLIENT_ID
}
