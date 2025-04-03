package com.blinkit.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.BlinkitApplication
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.core.constants.AppUpdateType
import com.blinkit.appupdate.core.ui.SnackBarConfiguration
import com.blinkit.appupdate.playstore.PlayStoreAppUpdateManager
import com.blinkit.appupdate.playstore.evaluator.base.PlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.playstore.models.PlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.playstore.models.PlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.appupdate.playstore.utils.getUpdateAppVersionCodeIfAvailable
import com.blinkit.appupdate.playstore.utils.isUpdateAvailable
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateInfoListener
import com.blinkit.consumerappsdk.inappupdate.models.BlinkitAppUpdateMeta
import com.blinkit.consumerappsdk.utils.extensions.toHoursFromMillis
import com.zomato.ui.atomiclib.utils.getColorFromData

object InAppUpdateUtils {

	private val appUpdateManager by lazy { PlayStoreAppUpdateManager(BlinkitApplication.getApplicationContext()) }

	var availableAppVersionCode: Long? = null
		private set

	fun checkForUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		with(appUpdateData) {
			val config = config ?: InAppUpdateData.Config()

			invokeCallbackOnAppInfoAvailable(appUpdateData)

			appUpdateManager.checkAndStartUpdateFlow(
				activity = activity,
				appUpdateEvaluator = getPlayStoreAppUpdateEvaluator(config),
				optionalUpdateConfiguration = getOptionalUpdateConfiguration(config),
				meta = BlinkitAppUpdateMeta(source),
				uiConfig = getPlayStoreAppUpdateUIConfig(context = activity, snackBarData = snackBarData)
			)
		}
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		appUpdateManager.handleActivityResult(requestCode, resultCode)
	}

	fun setAvailableAppVersionCode(config: InAppUpdateData.Config) = appUpdateManager.checkForUpdate { appUpdateInfo ->
		availableAppVersionCode = appUpdateInfo.getUpdateAppVersionCodeIfAvailable()?.toLong()
	}

	private fun getPlayStoreAppUpdateEvaluator(config: InAppUpdateData.Config) = object: PlayStoreAppUpdateEvaluator {
		override fun getAppUpdateType(): AppUpdateType = config.updateType ?: AppUpdateType.NONE
	}

	private fun getOptionalUpdateConfiguration(config: InAppUpdateData.Config) = OptionalUpdateConfiguration(
		config.shouldIgnoreChecks ?: false,
		(config.softUpdateThreshold?.toHoursFromMillis()
			?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS)
	)

	private fun invokeCallbackOnAppInfoAvailable(listener: InAppUpdateInfoListener) {
		appUpdateManager.checkForUpdate { appUpdateInfo ->
			if (appUpdateInfo.isUpdateAvailable()) listener.onUpdateAvailable()
			else listener.onUpdateNotAvailable()
		}
	}

	private fun getPlayStoreAppUpdateUIConfig(
		context: Context, snackBarData: InAppUpdateData.SnackBarData?
	): PlayStoreAppUpdateUIConfig = PlayStoreAppUpdateUIConfig(
		optionalUpdateConfig = OptionalUpdateConfig(
			snackBarConfiguration = SnackBarConfiguration(
				shouldShow = snackBarData?.shouldShow ?: true,
				actionColor = context.getColorFromData(snackBarData?.themeColorData)
			)
		)
	)
}
