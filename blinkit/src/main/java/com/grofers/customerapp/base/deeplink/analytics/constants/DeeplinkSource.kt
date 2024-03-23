package com.grofers.customerapp.base.deeplink.analytics.constants

import androidx.annotation.StringDef

@StringDef(
	DeeplinkSource.APPSFLYER,
	DeeplinkSource.CLEVERTAP,
	DeeplinkSource.FIREBASE,
	DeeplinkSource.WEB,
	DeeplinkSource.APP_LINK
)
annotation class DeeplinkSource {

	companion object {

		const val APPSFLYER = "APPSFLYER"
		const val CLEVERTAP = "CLEVERTAP"
		const val FIREBASE = "FIREBASE"
		const val WEB = "WEB"
		const val APP_LINK = "APP_LINK"
	}
}
