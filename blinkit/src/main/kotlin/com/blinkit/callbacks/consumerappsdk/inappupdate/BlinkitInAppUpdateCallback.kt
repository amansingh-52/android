package com.blinkit.callbacks.consumerappsdk.inappupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.InAppUpdateUtils
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.consumerappsdk.init.callbacks.inappupdate.InAppUpdateCallback

class BlinkitInAppUpdateCallback: InAppUpdateCallback {

	override fun checkForInAppUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		InAppUpdateUtils.checkForUpdate(activity, appUpdateData)
	}

	override fun handleLauncherActivityResult(requestCode: Int, resultCode: Int) {
		InAppUpdateUtils.handleActivityResult(requestCode, resultCode)
	}

	override fun getAvailableAppVersionCode(): Int? = InAppUpdateUtils.availableAppVersionCode
	override fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		InAppUpdateUtils.setAvailableAppVersionCode(config)
	}
}
