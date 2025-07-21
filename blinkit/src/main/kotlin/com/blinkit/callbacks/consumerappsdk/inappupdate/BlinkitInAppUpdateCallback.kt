package com.blinkit.callbacks.consumerappsdk.inappupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.InAppUpdateUtils
import com.blinkit.commons.ui.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.consumerapp.init.callbacks.inappupdate.InAppUpdateCallback

class BlinkitInAppUpdateCallback : InAppUpdateCallback {

	override fun checkForInAppUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		InAppUpdateUtils.checkForUpdate(activity, appUpdateData)
	}

	override fun handleLauncherActivityResult(requestCode: Int, resultCode: Int) {
		InAppUpdateUtils.handleActivityResult(requestCode, resultCode)
	}

	override fun getAvailableAppVersionCode(): Long? = InAppUpdateUtils.availableAppVersionCode
	override fun setAvailableAppVersionCode(config: InAppUpdateData.Config) {
		InAppUpdateUtils.setAvailableAppVersionCode(config)
	}
}
