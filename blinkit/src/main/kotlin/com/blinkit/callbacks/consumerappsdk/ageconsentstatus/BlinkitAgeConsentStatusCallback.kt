package com.blinkit.callbacks.consumerappsdk.ageconsentstatus

import com.blinkit.BuildConfig
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerappsdk.init.callbacks.ageconsentstatus.AgeConsentStatusCallback

class BlinkitAgeConsentStatusCallback: AgeConsentStatusCallback {

	private var isAgeConsentGranted: Boolean? = null

	override fun getAgeConsentGrantedStatus(): Boolean? = isAgeConsentGranted

	override fun setAgeConsentGrantedStatus(isGranted: Boolean) {
		if (BuildConfig.FLAVOR == AppFlavor.LIT.flavor) isAgeConsentGranted = isGranted
	}
}
