package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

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

	companion object {

		var availableAppVersionCode: Int? = null
			private set
	}
}
