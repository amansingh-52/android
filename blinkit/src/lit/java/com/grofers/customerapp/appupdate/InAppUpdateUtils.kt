package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.configuration.MandatoryUpdateConfiguration
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.nonplaystore.NonPlayStoreAppUpdateManager
import com.blinkit.appupdate.nonplaystore.evaluator.DefaultNonPlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.MandatoryUpdateConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.grofers.customerapp.common.toHoursFromMillis
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

	private val appUpdateManager by lazy {
		NonPlayStoreAppUpdateManager(applicationContext)
	}

	fun checkForUpdate(
		activity: FragmentActivity, appUpdateData: InAppUpdateData
	) {

		with(appUpdateData) {
			val config = this.config ?: return
			safeLet(config.latestLitAppVersion, config.latestLitAppDownloadUrl) { version, url ->
				appUpdateManager.checkAndStartUpdateFlow(
					activity = activity,
					appUpdateEvaluator = DefaultNonPlayStoreAppUpdateEvaluator(
						downloadUrl = url,
						isMandatoryUpdate = config.forceUpdate ?: false,
						isOptionalUpdate = version > BuildConfig.VERSION_CODE_API
					),
					optionalUpdateConfiguration = OptionalUpdateConfiguration(
						config.ignoreChecks ?: false,
						config.softUpdateThresholdInMs?.toHoursFromMillis()
							?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS
					),
					mandatoryUpdateConfiguration = MandatoryUpdateConfiguration(config.forceUpdate ?: false),
					meta = BlinkitAppUpdateMeta(source),
					uiConfig = getNonPlayStoreAppUpdateUIConfig()
				)
			}
		}
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {}

	private fun getNonPlayStoreAppUpdateUIConfig(): NonPlayStoreAppUpdateUIConfig = NonPlayStoreAppUpdateUIConfig(
		mandatoryUpdateConfig = MandatoryUpdateConfig(imageDrawableId = R.mipmap.ic_launcher),
		optionalUpdateConfig = OptionalUpdateConfig(imageDrawableId = R.mipmap.ic_launcher)
	)

	fun setAvailableAppVersionCode(config: InAppUpdateConfigData) {
		availableAppVersionCode = config.latestLitAppVersion?.takeIf { it > BuildConfig.VERSION_CODE_API }
	}

	companion object {

		var availableAppVersionCode: Int? = null
			private set
	}
}
