package com.grofers.customerapp.base.deeplink.analytics.constants

import androidx.annotation.StringDef

@StringDef(
	DeeplinkErrorType.NOT_WHITELISTED_URL,

	DeeplinkErrorType.EXTERNAL_UNSUPPORTED,
	DeeplinkErrorType.IN_APP_LINK_UNSUPPORTED,

	DeeplinkErrorType.WEB_LINK_CANNOT_BE_PARSED,
	DeeplinkErrorType.WEB_LINK_UNSUPPORTED_ROUTE,
	DeeplinkErrorType.WEB_LINK_UNRESOLVED,
	DeeplinkErrorType.WEB_LINK_EXCEPTION,

	DeeplinkErrorType.APPSFLYER_ERROR_STATUS,
	DeeplinkErrorType.APPSFLYER_EXCEPTION,
)
annotation class DeeplinkErrorType {

	companion object {

		const val NOT_WHITELISTED_URL = "NOT_WHITELISTED_URL"

		const val EXTERNAL_UNSUPPORTED = "EXTERNAL_UNSUPPORTED"
		const val IN_APP_LINK_UNSUPPORTED = "IN_APP_LINK_UNSUPPORTED"

		const val WEB_LINK_CANNOT_BE_PARSED = "WEB_LINK_CANNOT_BE_PARSED"
		const val WEB_LINK_UNSUPPORTED_ROUTE = "WEB_LINK_UNSUPPORTED_ROUTE"
		const val WEB_LINK_UNRESOLVED = "WEB_LINK_UNRESOLVED"
		const val WEB_LINK_EXCEPTION = "WEB_LINK_EXCEPTION"

		const val APPSFLYER_ERROR_STATUS = "APPSFLYER_ERROR_STATUS"
		const val APPSFLYER_EXCEPTION = "APPSFLYER_EXCEPTION"
	}
}
