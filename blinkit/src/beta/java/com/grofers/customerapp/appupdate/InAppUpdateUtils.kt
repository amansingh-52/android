package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.core.ui.SnackBarConfiguration
import com.blinkit.appupdate.playstore.PlayStoreAppUpdateManager
import com.blinkit.appupdate.playstore.evaluator.DefaultPlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.playstore.models.PlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.playstore.models.PlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.appupdate.playstore.utils.getUpdateAppVersionCodeIfAvailable
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.SnackBarData
import com.grofers.customerapp.common.toHoursFromMillis
import com.zomato.ui.atomiclib.utils.getColorFromData
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

	private val appUpdateManager by lazy { PlayStoreAppUpdateManager(applicationContext) }

	fun checkForUpdate(
		activity: FragmentActivity, appUpdateData: InAppUpdateData
	) {

		with(appUpdateData) {
			val config = this.config ?: InAppUpdateConfigData()
			appUpdateManager.checkAndStartUpdateFlow(
				activity = activity, appUpdateEvaluator = DefaultPlayStoreAppUpdateEvaluator(
					isMandatoryUpdate = config.forceUpdate ?: false, isOptionalUpdate = config.updateRequired ?: true
				), optionalUpdateConfiguration = OptionalUpdateConfiguration(
					config.ignoreChecks ?: false,
					(config.softUpdateThresholdInMs?.toHoursFromMillis()
						?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS)
				), meta = BlinkitAppUpdateMeta(source), uiConfig = getPlayStoreAppUpdateUIConfig(
					context = activity, snackBarData = snackBarData
				)
			)
		}
	}

	private fun getPlayStoreAppUpdateUIConfig(
		context: Context, snackBarData: SnackBarData?
	): PlayStoreAppUpdateUIConfig = PlayStoreAppUpdateUIConfig(
		optionalUpdateConfig = OptionalUpdateConfig(
			snackBarConfiguration = SnackBarConfiguration(
				shouldShow = snackBarData?.shouldShow ?: true,
				actionColor = context.getColorFromData(snackBarData?.themeColorData)
			)
		)
	)

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		appUpdateManager.handleActivityResult(requestCode, resultCode)
	}

	fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		return appUpdateManager.checkForUpdate { appUpdateInfo ->
			availableAppVersionCode = appUpdateInfo.getUpdateAppVersionCodeIfAvailable()
		}
	}

	companion object {

		var availableAppVersionCode: Int? = null
			private set
	}
}
