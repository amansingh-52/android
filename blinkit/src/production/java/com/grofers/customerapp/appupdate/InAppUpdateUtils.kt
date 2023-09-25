package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.configuration.MandatoryUpdateConfiguration
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.core.interfaces.AppUpdateMeta
import com.blinkit.appupdate.playstore.PlayStoreAppUpdateManager
import com.blinkit.appupdate.playstore.evaluator.DefaultPlayStoreAppUpdateEvaluator
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.grofers.customerapp.common.toHoursFromMillis
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

	private val appUpdateManager by lazy { PlayStoreAppUpdateManager(applicationContext) }

	fun init(activity: FragmentActivity) {
		appUpdateManager.init(activity)
	}

	fun checkForUpdate(
		config: PrimaryConfigData,
		ignoreChecks: Boolean = false,
		meta: AppUpdateMeta? = null,
		onUpdateAvailable: (() -> Unit) = {}
	) {
		appUpdateManager.checkAndStartUpdateFlow(
			DefaultPlayStoreAppUpdateEvaluator(
				isMandatoryUpdate = config.forceUpdate, isOptionalUpdate = config.updateRequired
			), OptionalUpdateConfiguration(
				ignoreChecks,
				config.softUpdateThresholdInMs?.toHoursFromMillis()
					?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS,
				false
			), MandatoryUpdateConfiguration(), meta, onUpdateAvailable
		)
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		appUpdateManager.handleActivityResult(requestCode, resultCode)
	}
}
