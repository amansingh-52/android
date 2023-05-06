package com.grofers.customerapp.common.configcall

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.configCall.ConfigRepo
import com.blinkit.blinkitCommonsCode.common.models.PrefetchMediaData
import com.blinkit.blinkitCommonsCode.common.models.PrefetchMediaType
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsCode.common.models.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.base.api.Constants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.commonWidgetizedUiKit.constants.CwConstants
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.actions.CwCacheAction
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.constants.CwCacheExpiryType
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.feedCall.AppFeedRepo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.cart.appinformation.AppInformationRepository
import com.grofers.quickdelivery.service.store.informationStripRuleset.actions.InformationStripRulesAction
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.helpers.isNullOrEmpty
import com.zomato.ui.lib.utils.ExoPlayerVideoCaching
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

object ConfigCall {

	private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT: Int = 1
	private var refetchLocationChangeConfigCount: Int = 0
	private val configRepo by lazy { ConfigRepo() }
	private var appPrimaryConfigData: PrimaryConfigData? = null
	const val SHOW_FAVOURITES = "show-favourites"

	val getAppPrimaryConfigData: PrimaryConfigData?
		get() = appPrimaryConfigData

	private var prefetchJob: Job? = null

	private val appConfigRefreshFlow = MutableStateFlow<Pair<PrimaryConfigData, FetchConfigState>?>(null)

	fun getAppConfigRefreshFlow(): StateFlow<Pair<PrimaryConfigData, FetchConfigState>?> {
		return appConfigRefreshFlow
	}

	val secondaryMutableConfigFetched = MutableLiveData(false)

	private val secondaryMutableConfigData = MutableLiveData<SecondaryConfigData?>()

	val secondaryConfigData: LiveData<SecondaryConfigData?>
		get() = secondaryMutableConfigData

	@DelicateCoroutinesApi
	fun invalidate() {
		appPrimaryConfigData = null
		GlobalScope.launch {
			appConfigRefreshFlow.emit(null)
		}
	}

	private suspend fun getFeed(feedApiParams: ApiParams): CwBasePageResponse? =
		AppFeedRepo().fetchCwFeed(feedApiParams)

	private suspend fun getConfig(
		shouldFetchAddressInConfig: Boolean, selectedAddress: Address?
	): PrimaryConfigData? {
		var previousLat: String? = null
		var previousLon: String? = null

		selectedAddress?.let {
			previousLat = selectedAddress.lat.toString()
			previousLon = selectedAddress.lon.toString()
		}

		return configRepo.fetchPrimaryConfig(
			mapOf(
				NetworkConstants.Headers.LATITUDE to LocationHelper.getCurrentLat(),
				NetworkConstants.Headers.LONGITUDE to LocationHelper.getCurrentLong()
			),
			HostAppHelper.getApiAppVersion()?.toString().orEmpty(),
			shouldFetchAddressInConfig,
			previousLat,
			previousLon
		)
	}

	suspend fun fetchPrimaryConfigAndFeed(
		fetchConfigState: FetchConfigState, selectedAddress: Address?
	) {
		BlinkitCommonsKitInit.blinkitCommonsKitCallback.doOnRefresh()
		withContext(Dispatchers.IO) {
			PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
			val primaryConfigCall = async { getConfig(shouldFetchAddressInConfig(fetchConfigState), selectedAddress) }
			val feedApiParams = ApiParams(url = CwConstants.Api.FEED_PATH, showLoader = false)
			prefetchJob?.cancel()
			prefetchJob = launch { prefetchLayoutData(fetchConfigState) }
			val feedCall = async {
				if (shouldFetchFeedInParallelWithConfig(fetchConfigState)) {
					getFeed(feedApiParams)
				} else {
					null
				}
			}
			val primaryConfigData = primaryConfigCall.await()
			val feedData = feedCall.await()
			PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
			PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
			primaryConfigData?.let {
				if (it.isSuccess) {
					onConfigSuccess(it, feedData, selectedAddress, fetchConfigState, feedApiParams)
				}
			}
		}
	}

	private fun shouldFetchFeedInParallelWithConfig(fetchConfigState: FetchConfigState): Boolean {
		return fetchConfigState in listOf(
			FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS,
			FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE,
			FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION,
			FetchConfigState.LOCATION_PERMISSION_ERROR,
			FetchConfigState.APP_RESTART_ON_ERROR
		)
	}

	private fun shouldFetchAddressInConfig(fetchConfigState: FetchConfigState): Boolean {
		return fetchConfigState in listOf(
			FetchConfigState.PROFILE_LOGIN,
			FetchConfigState.LOGOUT,
			FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS,
			FetchConfigState.ONBOARDING_LOGIN,
			FetchConfigState.LOCATION_PERMISSION_ERROR,
			FetchConfigState.APP_RESTART_ON_ERROR
		)
	}

	private suspend fun onConfigSuccess(
		configData: PrimaryConfigData,
		feedData: Any?,
		selectedAddress: Address?,
		fetchConfigState: FetchConfigState,
		feedApiParams: ApiParams
	) {
		if (configData.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
			handleNsaConfig(selectedAddress)
		} else {
			handleServiceableConfig(configData, feedData, fetchConfigState, feedApiParams)
		}
	}

	private suspend fun handleNsaConfig(
		selectedAddress: Address?
	) {
		// Update previously selected address back into app
		LocationHelper.saveAddress(selectedAddress)
		fetchPrimaryConfigAndFeed(
			FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION,
			null,
		)
		fetchSecondaryConfig(
			PreferencesManager.get(
				CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS, "0"
			)
		)
		refetchLocationChangeConfigCount++
	}

	private suspend fun handleServiceableConfig(
		configData: PrimaryConfigData, feedData: Any?, fetchConfigState: FetchConfigState, feedApiParams: ApiParams
	) {
		appPrimaryConfigData = configData
		if (isConfigMerchantSameAsNearestAddress(configData) || configData.nearestAddresses.isNullOrEmpty()) {
			// cache feed if merchant has not changed in nearest address selection
			// or no nearest address is selected by auto selection
			(feedData as? CwBasePageResponse)?.let {
				GlobalAppStore.getStore().dispatch(
					CwCacheAction.AddWithApiParams(
						feedApiParams, it, CwCacheExpiryType.DEFAULT
					)
				)
			}
		}
		preCacheVideos(configData.prefetchMediaData)
		appConfigRefreshFlow.emit(Pair(configData, fetchConfigState))
		triggerAppRefresh(fetchConfigState)
		addEnabledFeaturesInAnalytics(configData)
		PreferencesManager.putString(CommonLib.MERCHANT_ID, configData.merchantId.toString())
		configData.merchantId?.let { merchantId ->
			QuickDeliveryLib.provideMerchantId(merchantId)
		}
		configData.searchConfig?.let {
			QuickDeliveryLib.provideSearchBarHint(it)
		}
		configData.enabledFeatures?.let {
			QuickDeliveryLib.provideEnabledFeaturesList(it)
		}
	}

	private fun preCacheVideos(prefetchMediaDataList: List<PrefetchMediaData>?) {
		try {
			val prefetchVideoUrlList = prefetchMediaDataList
				?.filter { it.mediaType == PrefetchMediaType.VIDEO }
				?.reduce { acc, prefetchMediaData ->
					PrefetchMediaData(acc.mediaType, acc.urls.orEmpty() + prefetchMediaData.urls.orEmpty())
				}?.urls?.toMutableList()
			ExoPlayerVideoCaching.preCacheVideos(prefetchVideoUrlList)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private suspend fun prefetchLayoutData(fetchConfigState: FetchConfigState) {
		withContext(Dispatchers.IO) {
			try {
				launch {
					fetchCategoryGridLayout()
				}
				launch {
					fetchEmptySearch()
				}
			} catch (e: Exception) {
				Timber.e(e)
			}
		}
		globalStore.dispatch(InformationStripRulesAction.MakeAppInfoCall(CartDataProvider.getCartId()))
	}

	private fun shouldPrefetchLayouts(fetchConfigState: FetchConfigState): Boolean {
		return (fetchConfigState in listOf(
			FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION,
			FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS,
			FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE,
			FetchConfigState.ONBOARDING_LOGIN,
			FetchConfigState.ONBOARDING_LOCATION,
		))
	}

	private suspend fun fetchEmptySearch() {
		try {
			val responseData = AppInformationRepository().fetchApiData(Constants.EMPTY_SEARCH_PAGE_URL)
			responseData?.let {
				GlobalAppStore.getStore().dispatch(
					CwCacheAction.AddWithApiParams(
						ApiParams(url = Constants.EMPTY_SEARCH_PAGE_URL), it, CwCacheExpiryType.DEFAULT
					)
				)
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private suspend fun fetchCategoryGridLayout() {
		try {
			val responseData = AppInformationRepository().fetchApiData(Constants.CATEGORY_GRID_LAYOUT_URL)
			responseData?.let {
				GlobalAppStore.getStore().dispatch(
					CwCacheAction.AddWithApiParams(
						ApiParams(url = Constants.CATEGORY_GRID_LAYOUT_URL), it, CwCacheExpiryType.DEFAULT
					)
				)
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private fun triggerAppRefresh(fetchConfigState: FetchConfigState) {
		when (fetchConfigState) {
			FetchConfigState.MANUAL_LOCATION_UPDATE, FetchConfigState.LOCATION_PERMISSION_ERROR -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.MANUAL_LOCATION_CHANGE, LocationAndAddressAppRefresh(
						AddressAndLocationHelper.getCurrentLocation(),
						AddressAndLocationHelper.getCurrentAddress(),
						AppRefreshState.TRIGGERED
					)
				)
			}
			FetchConfigState.LOGOUT -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.LOGOUT, AppRefreshData(AppRefreshState.TRIGGERED)
				)
			}
			FetchConfigState.PROFILE_LOGIN -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.ACCESS_TOKEN_REFRESH, AppRefreshData(AppRefreshState.TRIGGERED)
				)
			}
			FetchConfigState.APP_RESTART_ON_ERROR -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.APP_RESTART_ON_ERROR
				)
			}
			else -> {}
		}
	}

	private fun addEnabledFeaturesInAnalytics(configData: PrimaryConfigData) {
		val analyticsMap: HashMap<String, Any?> = HashMap()
		analyticsMap[EventConstants.Key.ENABLED_FEATURES_APP_LEVEL] = configData.enabledFeatures
		BlinkitAnalyticsLibCommunicatorImpl.onBackendAttributesChanged(analyticsMap)
	}

	suspend fun fetchSecondaryConfig(params: String) {
		val secondaryConfigData = configRepo.fetchSecondaryConfig(params)
		secondaryConfigData?.let {
			secondaryMutableConfigFetched.postValue(true)
			secondaryMutableConfigData.postValue(secondaryConfigData)
			it.userLogProperties?.forEach { map ->
				FirebaseCrashLogger.setKey(map.key, map.value)
			}
		} ?: run {
			secondaryMutableConfigFetched.postValue(false)
		}
	}

	private fun isConfigMerchantSameAsNearestAddress(primaryData: PrimaryConfigData): Boolean {
		return primaryData.nearestAddresses?.getSafely(0)?.merchantId == primaryData.merchantId?.toLong()
	}
}


