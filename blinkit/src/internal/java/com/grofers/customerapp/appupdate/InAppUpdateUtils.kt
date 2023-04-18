package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.interfaces.AppUpdateMeta
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

	fun init(activity: FragmentActivity) {
		// no-op
	}

	fun checkForUpdate(
		config: PrimaryConfigData,
		ignoreChecks: Boolean = false,
		meta: AppUpdateMeta? = null,
		onUpdateAvailable: (() -> Unit) = {}
	) {
		// no-op
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		// no-op
	}
}
