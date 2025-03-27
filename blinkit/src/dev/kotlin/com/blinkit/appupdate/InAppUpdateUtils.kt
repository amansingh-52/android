package com.blinkit.appupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData

object InAppUpdateUtils {

	var availableAppVersionCode: Long? = null
		private set

	fun checkForUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		// no-op
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		// no-op
	}

	fun setAvailableAppVersionCode(config: InAppUpdateData.Config) {
		// no-op
	}
}
