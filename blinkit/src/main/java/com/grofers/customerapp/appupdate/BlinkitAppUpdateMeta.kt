package com.grofers.customerapp.appupdate

import com.blinkit.appupdate.core.interfaces.AppUpdateMeta

/**
 * Used to pass around any meta keys that might be required for analytics through the library
 */
data class BlinkitAppUpdateMeta(val entrySource: String? = null): AppUpdateMeta {

	companion object {

		const val DEFAULT_ENTRY_SOURCE = "in app update"
	}
}
