package com.grofers.customerapp.base.deeplink.analytics.constants

import androidx.annotation.StringDef

@StringDef(DeeplinkType.DEFERRED, DeeplinkType.DIRECT)
annotation class DeeplinkType {

	companion object {

		const val DEFERRED = "DEFERRED"
		const val DIRECT = "DIRECT"
	}
}
