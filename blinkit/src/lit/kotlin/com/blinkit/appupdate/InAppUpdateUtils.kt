package com.blinkit.appupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.configuration.MandatoryUpdateConfiguration
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.nonplaystore.NonPlayStoreAppUpdateManager
import com.blinkit.appupdate.nonplaystore.evaluator.DefaultNonPlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.MandatoryUpdateConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.AppUpdateInfoListener
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.BlinkitApplication
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.consumerappsdk.inappupdate.models.BlinkitAppUpdateMeta
import com.blinkit.consumerappsdk.utils.extensions.toHoursFromMillis

object InAppUpdateUtils {

	private val appUpdateManager by lazy {
		NonPlayStoreAppUpdateManager(BlinkitApplication.getApplicationContext())
	}

	var availableAppVersionCode: Int? = null
		private set

	fun checkForUpdate(
		activity: FragmentActivity, appUpdateData: InAppUpdateData
	) {

		with(appUpdateData) {

			val config = this.config ?: return

			invokeCallbackOnAppUpdateInfoAvailable(appUpdateData, config)

			safeLet(config.latestLitAppVersion, config.latestLitAppDownloadUrl) { version, url ->
				appUpdateManager.checkAndStartUpdateFlow(
					activity = activity,
					appUpdateEvaluator = getNonPlayStoreAppUpdateEvaluator(url, version, config),
					optionalUpdateConfiguration = getOptionalUpdateConfiguration(config),
					mandatoryUpdateConfiguration = MandatoryUpdateConfiguration(config.forceUpdate ?: false),
					meta = BlinkitAppUpdateMeta(source),
					uiConfig = getNonPlayStoreAppUpdateUIConfig()
				)
			}
		}
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {}

	fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		availableAppVersionCode = config.latestLitAppVersion?.takeIf { it > BuildConfig.VERSION_CODE_API }
	}

	private fun getNonPlayStoreAppUpdateUIConfig(): NonPlayStoreAppUpdateUIConfig = NonPlayStoreAppUpdateUIConfig(
		mandatoryUpdateConfig = MandatoryUpdateConfig(imageDrawableId = R.mipmap.ic_launcher),
		optionalUpdateConfig = OptionalUpdateConfig(imageDrawableId = R.mipmap.ic_launcher)
	)

	private fun getNonPlayStoreAppUpdateEvaluator(url: String, version: Int, config: InAppUpdateConfigData) =
		DefaultNonPlayStoreAppUpdateEvaluator(
			downloadUrl = url,
			isMandatoryUpdate = config.forceUpdate ?: false,
			isOptionalUpdate = version > BuildConfig.VERSION_CODE_API
		)

	private fun getOptionalUpdateConfiguration(config: InAppUpdateConfigData) = OptionalUpdateConfiguration(
		config.ignoreChecks ?: false,
		config.softUpdateThresholdInMs?.toHoursFromMillis()
			?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS
	)

	private fun invokeCallbackOnAppUpdateInfoAvailable(
		listener: AppUpdateInfoListener, config: InAppUpdateConfigData
	) {
		setAvailableAppVersionCode(config)

		if (availableAppVersionCode != null) listener.onUpdateAvailable()
		else listener.onUpdateNotAvailable()
	}
}
