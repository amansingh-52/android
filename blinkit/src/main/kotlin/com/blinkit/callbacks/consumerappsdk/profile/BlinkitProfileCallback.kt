package com.blinkit.callbacks.consumerappsdk.profile

import com.blinkit.R
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.profile.ProfileCallback
import com.blinkit.consumerappsdk.ui.screens.login.utils.LoginSignUpUtils

class BlinkitProfileCallback: ProfileCallback {

	override fun getProfileFooterLogo(): Int = R.drawable.app_logo_grey

	override fun getProfileLoggedInPageJson(): String = Constants.Profile.LOGGED_IN_PAGE_PATH
	override fun getProfileLoggedOutPageJson(): String = Constants.Profile.LOGGED_OUT_PAGE_PATH

	override fun getActionItemSectionBgColorRes(): Int =
		if (LoginSignUpUtils.isUserLoggedIn()) R.color.lemon else R.color.sushi_grey_100
}
