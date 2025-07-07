package com.blinkit.callbacks.consumerappsdk.network

import android.content.Context
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.base.utility.extensions.runSafelyWithLog
import com.blinkit.callbacks.consumerappsdk.network.repository.DynamicAPIHostRepository
import com.blinkit.commons.core.models.ApiParams
import com.blinkit.commons.core.utils.PageConstant
import com.blinkit.commons.core.utils.hostapp.HostAppHelper
import com.blinkit.commons.core.utils.sharedPreferencesManager
import com.blinkit.commons.ui.base.preferences.constants.Constants.Common
import com.blinkit.commonwidgetized.core.constants.CwConstants
import com.blinkit.constants.Constants
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerapp.init.callbacks.network.NetworkCallback
import com.blinkit.consumerapp.network.dynamicapi.models.DynamicAPIHostData
import com.blinkit.devicedetails.DeviceDetails
import com.blinkit.quickdelivery.config.helper.PageCallsHelper
import com.blinkit.quickdelivery.config.response.SecondaryConfigResponse
import com.zomato.commons.helpers.ResourceUtils
import okhttp3.Interceptor

class BlinkitNetworkCallback(private val context: Context) : NetworkCallback {

	private val dynamicAPIHostRepository by lazy { DynamicAPIHostRepository() }

	override fun getAppClient(): String = Constants.Network.APP_CLIENT

	@Suppress("ktlint:standard:max-line-length")
	override fun getApiEndpoint(): String =
		if (HostAppHelper.isLoggingEnabled() && (isPreProdEnv() || isShadowPreProdEnv() || isStablePreProdEnv())) Constants.Network.API_ENDPOINT_PREPROD
		else Constants.Network.API_ENDPOINT

	override fun isBeta(): Boolean = BuildConfig.FLAVOR == AppFlavor.BETA.flavor

	override fun getStaticHeaders(): Map<String, String> = buildMap {
		AppFlavor.current.takeIf { it.shouldSendInHeaders }?.let {
			put(Constants.Network.Headers.APP_FLAVOR, it.flavor)
		}
	}

	override fun getDynamicHeaders(): Map<String, String> = buildMap {
		put(
			Constants.Network.Headers.X_BISTRO_INSTALLED,
			DeviceDetails.isPackageInstalled(packageName = ResourceUtils.getString(R.string.package_name_bistro)).toString()
		)
	}

	override fun getCustomLoggingInterceptor(): Interceptor? = runSafelyWithLog {
		Class
			.forName(Constants.Network.LoggingInterceptor.CLASS_NAME)
			.getMethod(Constants.Network.LoggingInterceptor.METHOD_NAME, Context::class.java)
			.invoke(null, context) as Interceptor?
	}

	override fun getDefaultAppStartPrefetchConfigData(): Map<String, SecondaryConfigResponse.PrefetchConfigData> = buildMap {
		put(
			PageConstant.EMPTY_SEARCH,
			SecondaryConfigResponse.PrefetchConfigData(
				apiParamsList = listOf(CwConstants.Api.EMPTY_SEARCH_PATH).map {
					PageCallsHelper.updatePageApiParams(
						ApiParams(it)
					)
				}
			)
		)
	}

	override fun isDynamicAPIHostEnabled(): Boolean = true
	override fun getDynamicAPIHostConfigEndpoint(): String = Constants.Network.DYNAMIC_API_HOST_CONFIG_ENDPOINT
	override suspend fun getDynamicAPIHostDataMap(): Map<String, DynamicAPIHostData?>? = dynamicAPIHostRepository.getAPIHostDataMap()

	private fun isPreProdEnv(): Boolean = sharedPreferencesManager.getBoolean(Common.PREPROD_CHECKED, false)

	private fun isShadowPreProdEnv(): Boolean = sharedPreferencesManager.getBoolean(Common.SHADOW_PREPROD_CHECKED, false)

	private fun isStablePreProdEnv(): Boolean = sharedPreferencesManager.getBoolean(Common.STABLE_PREPROD_CHECKED, false)
}
