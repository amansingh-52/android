package com.grofers.customerapp.base.deeplink.analytics.constants

import androidx.annotation.StringDef

@StringDef(DeeplinkMode.DEGRADED, DeeplinkMode.NON_DEGRADED)
annotation class DeeplinkMode {

	companion object {

		// Degraded Mode is when the app skips a few optimisations to respect the degraded mode of backend
		const val DEGRADED = "DEGRADED"

		// Non Degraded Mode is when app performs all the calls and optimisations before performing deeplinking
		const val NON_DEGRADED = "NON_DEGRADED"
	}
}
