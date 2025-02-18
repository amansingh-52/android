package com.blinkit.callbacks.consumerappsdk.profile

import com.blinkit.R
import com.blinkit.blinkitCommonsKit.ui.data.BColorToken
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.profile.ProfileCallback
import com.blinkit.consumerappsdk.ui.screens.login.utils.LoginSignUpUtils
import com.zomato.ui.atomiclib.data.BaseColorToken

class BlinkitProfileCallback: ProfileCallback {

	override fun getProfileFooterLogo(): Int = R.drawable.app_logo_grey

	override fun getProfileLoggedInPageJson(): String = Constants.Profile.LOGGED_IN_PAGE_PATH
	override fun getProfileLoggedOutPageJson(): String = Constants.Profile.LOGGED_OUT_PAGE_PATH

	override fun getActionItemSectionBgColorToken(): BaseColorToken =
		if (LoginSignUpUtils.isUserLoggedIn()) BColorToken.COLOR_SURFACE_ACCENT else BColorToken.COLOR_SURFACE_GREY_INTENSE
}
