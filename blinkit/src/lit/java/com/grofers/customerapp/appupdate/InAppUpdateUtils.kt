package com.grofers.customerapp.appupdate

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.core.interfaces.AppUpdateMeta
import com.blinkit.appupdate.nonplaystore.NonPlayStoreAppUpdateManager
import com.blinkit.appupdate.nonplaystore.evaluator.DefaultNonPlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.MandatoryUpdateConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(private val applicationContext: Context) {

	private val appUpdateManager by lazy {
		NonPlayStoreAppUpdateManager(applicationContext, getNonPlayStoreAppUpdateUIConfig())
	}

	fun init(activity: FragmentActivity) {
		appUpdateManager.init(activity)
	}

	fun checkForUpdate(
		config: PrimaryConfigData,
		ignoreChecks: Boolean = false,
		meta: AppUpdateMeta? = null,
		onUpdateAvailable: (() -> Unit) = {}
	) {
		safeLet(config.latestLitAppVersion, config.latestLitAppDownloadUrl) { version, url ->
			appUpdateManager.checkAndStartUpdateFlow(
				DefaultNonPlayStoreAppUpdateEvaluator(
					downloadUrl = url,
					isMandatoryUpdate = config.forceUpdate,
					isOptionalUpdate = config.updateRequired && version > BuildConfig.VERSION_CODE_API
				), OptionalUpdateConfiguration(
					ignoreChecks,
					config.softUpdateThresholdInMs ?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_MILLIS
				), meta, onUpdateAvailable
			)
		}
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {
		appUpdateManager.handleActivityResult(requestCode, resultCode)
	}

	private fun getNonPlayStoreAppUpdateUIConfig(): NonPlayStoreAppUpdateUIConfig = NonPlayStoreAppUpdateUIConfig(
		mandatoryUpdateConfig = MandatoryUpdateConfig(imageDrawableId = R.mipmap.ic_launcher),
		optionalUpdateConfig = OptionalUpdateConfig(imageDrawableId = R.mipmap.ic_launcher)
	)
}
