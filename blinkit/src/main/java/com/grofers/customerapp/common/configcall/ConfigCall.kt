package com.grofers.customerapp.common.configcall

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.configCall.ConfigRepo
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsCode.common.models.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.base.api.Constants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.commonWidgetizedUiKit.base.globalAppStore.pageContainer.PageContainerActions
import com.blinkit.commonWidgetizedUiKit.service.models.CwApiConstants
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.feedCall.AppFeedRepo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.cart.appinformation.AppInformationRepository
import com.grofers.quickdelivery.common.helpers.AppConfigHelper
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.helpers.isNullOrEmpty
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object ConfigCall {

    private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT: Int = 1
    private var refetchLocationChangeConfigCount: Int = 0
    private val configRepo by lazy { ConfigRepo() }
    private var appPrimaryConfigData: PrimaryConfigData? = null
    private var feedData: Any? = null
    const val SHOW_FAVOURITES = "show-favourites"

    val mFeedData: Any?
        get() = feedData

    val getAppPrimaryConfigData: PrimaryConfigData?
        get() = appPrimaryConfigData

    private val appConfigRefreshFlow = MutableStateFlow<Pair<PrimaryConfigData,FetchConfigState>?>(null)

    fun getAppConfigRefreshFlow(): StateFlow<Pair<PrimaryConfigData,FetchConfigState>?> {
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

    fun invalidateFeedData() {
        feedData = null
    }

    private suspend fun getFeed(): Any? {
        return if (AppConfigHelper.getRemoteConfig().getCwFeedVisibilityFlag()) {
            AppFeedRepo().fetchCwFeed(ApiParams(url = CwApiConstants.PATH_CW_FEED))
        } else {
            AppFeedRepo().fetchFeed(null)
        }
    }

    suspend fun getConfig(
        shouldFetchAddressInConfig: Boolean,
        selectedAddress: Address?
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
        fetchConfigState: FetchConfigState,
        selectedAddress: Address?
    ) {
        withContext(Dispatchers.IO) {
            PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
            val primaryConfigCall =
                async { getConfig(shouldFetchAddressInConfig(fetchConfigState), selectedAddress) }
            val feedCall = async {
                if (shouldFetchFeedInParallelWithConfig(fetchConfigState)) {
                    getFeed()
                } else {
                    // invalidate feed cache so new feed gets fetched
                    invalidateFeedData()
                    null
                }
            }
            val primaryConfigData = primaryConfigCall.await()
            val feedData = feedCall.await()
            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
            primaryConfigData?.let {
                if (it.isSuccess) {
                    onConfigSuccess(it, feedData, selectedAddress, fetchConfigState)
                }
            }
        }
    }

    private fun shouldFetchFeedInParallelWithConfig(fetchConfigState: FetchConfigState): Boolean {
        return fetchConfigState in listOf(
            FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS,
            FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE,
            FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION
        )
    }

    private fun shouldFetchAddressInConfig(fetchConfigState: FetchConfigState): Boolean {
        return fetchConfigState in listOf(
            FetchConfigState.PROFILE_LOGIN,
            FetchConfigState.LOGOUT,
            FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS,
            FetchConfigState.ONBOARDING_LOGIN
        )
    }

    private suspend fun onConfigSuccess(
        configData: PrimaryConfigData,
        feedData: Any?,
        selectedAddress: Address?,
        fetchConfigState: FetchConfigState
    ) {
        if (configData.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
            handleNsaConfig(selectedAddress)
        } else {
            handleServiceableConfig(configData, feedData, fetchConfigState)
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
                CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS,
                "0"
            )
        )
        refetchLocationChangeConfigCount++
    }

    private suspend fun handleServiceableConfig(
        configData: PrimaryConfigData,
        feedData: Any?,
        fetchConfigState: FetchConfigState
    ) {
        appPrimaryConfigData = configData
        if (isConfigMerchantSameAsNearestAddress(configData) || configData.nearestAddresses.isNullOrEmpty()) {
            // cache feed if merchant has not changed in nearest address selection
            // or no nearest address is selected by auto selection
            this.feedData = feedData
        }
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

        fetchEmptySearch()
    }

    private suspend fun fetchEmptySearch() {
        val responseData =
            AppInformationRepository().fetchApiData(Constants.EMPTY_SEARCH_PAGE_URL)

        GlobalAppStore.getStore()
            .dispatch(PageContainerActions.Update(identifier = Constants.EMPTY_SEARCH_PAGE_URL,
                payload = responseData))
    }

    private fun triggerAppRefresh(fetchConfigState: FetchConfigState) {
        when (fetchConfigState) {
            FetchConfigState.MANUAL_LOCATION_UPDATE -> {
                AppRefreshHelper.triggerAppRefresh(
                    AppRefreshTrigger.MANUAL_LOCATION_CHANGE,
                    LocationAndAddressAppRefresh(
                        AddressAndLocationHelper.getCurrentLocation(),
                        AddressAndLocationHelper.getCurrentAddress(),
                        AppRefreshState.TRIGGERED
                    )
                )
            }
            FetchConfigState.LOGOUT -> {
                AppRefreshHelper.triggerAppRefresh(
                    AppRefreshTrigger.LOGOUT,
                    AppRefreshData(AppRefreshState.TRIGGERED)
                )
            }
            FetchConfigState.PROFILE_LOGIN -> {
                AppRefreshHelper.triggerAppRefresh(
                    AppRefreshTrigger.ACCESS_TOKEN_REFRESH,
                    AppRefreshData(AppRefreshState.TRIGGERED)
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


