package com.blinkit.appupdate

import androidx.fragment.app.FragmentActivity
import com.blinkit.BlinkitApplication
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.appupdate.core.configuration.MandatoryUpdateConfiguration
import com.blinkit.appupdate.core.configuration.OptionalUpdateConfiguration
import com.blinkit.appupdate.core.constants.AppUpdateType
import com.blinkit.appupdate.nonplaystore.NonPlayStoreAppUpdateManager
import com.blinkit.appupdate.nonplaystore.evaluator.DefaultNonPlayStoreAppUpdateEvaluator
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.MandatoryUpdateConfig
import com.blinkit.appupdate.nonplaystore.models.NonPlayStoreAppUpdateUIConfig.OptionalUpdateConfig
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateInfoListener
import com.blinkit.consumerappsdk.inappupdate.models.BlinkitAppUpdateMeta
import com.blinkit.consumerappsdk.utils.extensions.toHoursFromMillis
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData

object InAppUpdateUtils {

	private val appUpdateManager by lazy { NonPlayStoreAppUpdateManager(BlinkitApplication.getApplicationContext()) }

	var availableAppVersionCode: Long? = null
		private set

	fun checkForUpdate(activity: FragmentActivity, appUpdateData: InAppUpdateData) {
		with(appUpdateData) {
			val config = config.takeIf { it?.litConfig?.downloadUrl != null } ?: return

			invokeCallbackOnAppUpdateInfoAvailable(appUpdateData, config)

			appUpdateManager.checkAndStartUpdateFlow(
				activity = activity,
				appUpdateEvaluator = getNonPlayStoreAppUpdateEvaluator(
					config.litConfig?.downloadUrl.orEmpty(), config.updateType
				),
				optionalUpdateConfiguration = getOptionalUpdateConfiguration(config),
				mandatoryUpdateConfiguration = MandatoryUpdateConfiguration(config.updateType == AppUpdateType.MANDATORY),
				meta = BlinkitAppUpdateMeta(source),
				uiConfig = getNonPlayStoreAppUpdateUIConfig()
			)
		}
	}

	fun handleActivityResult(requestCode: Int, resultCode: Int) {}

	fun setAvailableAppVersionCode(config: InAppUpdateData.Config) {
		availableAppVersionCode = config.litConfig?.latestVersion?.takeIf { it > BuildConfig.VERSION_CODE_API }
	}

	private fun getNonPlayStoreAppUpdateUIConfig(): NonPlayStoreAppUpdateUIConfig {
		val positiveButtonData = ButtonData().apply {
			text = ResourceUtils.getString(com.blinkit.appupdate.nonplaystore.R.string.app_update_positive_action)
			type = ButtonType.SOLID
			size = ButtonSize.LARGE
			bgColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
			color = ColorData(ColorName.WHITE, VariationType.VARIATION_900)
		}
		return NonPlayStoreAppUpdateUIConfig(
			mandatoryUpdateConfig = MandatoryUpdateConfig(
				imageDrawableId = R.mipmap.ic_launcher, buttonData = positiveButtonData
			), optionalUpdateConfig = OptionalUpdateConfig(
				imageDrawableId = R.mipmap.ic_launcher, positiveButtonData = positiveButtonData
			)
		)
	}

	private fun getNonPlayStoreAppUpdateEvaluator(url: String, updateType: AppUpdateType? = null) =
		DefaultNonPlayStoreAppUpdateEvaluator(
			downloadUrl = url,
			isMandatoryUpdate = updateType == AppUpdateType.MANDATORY,
			isOptionalUpdate = updateType == AppUpdateType.OPTIONAL
		)

	private fun getOptionalUpdateConfiguration(config: InAppUpdateData.Config) = OptionalUpdateConfiguration(
		config.shouldIgnoreChecks ?: false,
		config.softUpdateThreshold?.toHoursFromMillis()
			?: OptionalUpdateConfiguration.DEFAULT_APP_UPDATE_THRESHOLD_IN_HOURS
	)

	private fun invokeCallbackOnAppUpdateInfoAvailable(
		listener: InAppUpdateInfoListener, config: InAppUpdateData.Config
	) {
		setAvailableAppVersionCode(config)
		if (availableAppVersionCode != null) listener.onUpdateAvailable() else listener.onUpdateNotAvailable()
	}
}
