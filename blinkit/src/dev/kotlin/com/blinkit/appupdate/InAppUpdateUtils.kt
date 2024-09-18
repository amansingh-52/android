package com.blinkit.appupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData

object InAppUpdateUtils {

	var availableAppVersionCode: Int? = null
		private set

	fun checkForUpdate(
		activity: FragmentActivity, appUpdateData: InAppUpdateData
	) {
		// no-op
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		// no-op
	}

	fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		// no-op
	}
}
