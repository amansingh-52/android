package com.blinkit.home

import com.blinkit.BuildConfig
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerapp.ui.screens.home.view.BaseHomeActivity
import com.blinkit.quickdelivery.config.ConfigCall

class HomeActivity : BaseHomeActivity() {

	override fun onResume() {
		super.onResume()

		if (BuildConfig.FLAVOR == AppFlavor.LIT.flavor) {
			ConfigCall.primaryConfigData?.let { checkForUpdates(it) }
		}
	}
}
