package com.grofers.customerapp.common.configcall

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.configCall.ConfigRepo
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsCode.common.models.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.commonWidgetizedUiKit.base.models.page.response.CwBasePageResponse
import com.blinkit.commonWidgetizedUiKit.service.models.CwApiConstants
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.feedCall.AppFeedRepo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.RefreshConfigPayload
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.common.helpers.AppConfigHelper
import com.grofers.quickdelivery.ui.screens.feed.models.FeedResponse
import com.zomato.commons.logging.ZCrashLogger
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
    private var appFeed: FeedResponse? = null
    private var cwFeed: CwBasePageResponse? = null

    val mFeedData: FeedResponse?
        get() = appFeed

    val cwFeedData: CwBasePageResponse?
        get() = cwFeed

    val getAppPrimaryConfigData: PrimaryConfigData?
        get() = appPrimaryConfigData

    private val appConfigRefreshFlow = MutableStateFlow<RefreshConfigPayload?>(null)

    fun getAppConfigRefreshFlow(): StateFlow<RefreshConfigPayload?> {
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
        appFeed = null
        cwFeed = null
    }

    //TODO: Shubham, pass remoteConfigUtils using Inject
    /*
    fetchParallelFeed - Describes whether feed to be fetched in parallel with config
    refreshFeedOnConfig - Describes whether feed should be refreshed on config success
     */
    suspend fun fetchPrimaryConfigAndFeed(
        currentLatLon: LatLon?,
        shouldFetchNearestAddress: Boolean,
        selectedAddress: Address?,
        remoteConfigUtils: RemoteConfigUtils,
        fetchParallelFeed: Boolean,
        refreshFeedOnConfig: Boolean,
    ) {
        val headers: MutableMap<String, String> = mutableMapOf()
        val currentLat = currentLatLon?.lat
        val currentLon = currentLatLon?.lon

        var previousLat: String? = null
        var previousLon: String? = null
        selectedAddress?.let {
            previousLat = selectedAddress.lat.toString()
            previousLon = selectedAddress.lon.toString()
        }
        if (currentLat != null && currentLon != null) {
            headers[NetworkConstants.Headers.LATITUDE] = currentLat
            headers[NetworkConstants.Headers.LONGITUDE] = currentLon
        }
        withContext(Dispatchers.IO) {
            val primaryConfiCall = async {
                configRepo.fetchPrimaryConfig(
                    headers.toMap(),
                    HostAppHelper.getApiAppVersion()?.toString().orEmpty(),
                    shouldFetchNearestAddress,
                    previousLat,
                    previousLon
                )
            }
            val feedCall = async {
                if (fetchParallelFeed) {
                    when {
                        AppConfigHelper.getRemoteConfig()
                            .getCwFeedVisibilityFlag() -> AppFeedRepo().fetchCwFeed(
                            ApiParams(url = CwApiConstants.PATH_CW_FEED)
                        )
                        else -> AppFeedRepo().fetchFeed(null)
                    }
                } else {
                    invalidateFeedData()
                    null
                }
            }
            PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
            val primaryConfigData = primaryConfiCall.await()
            val feedData = feedCall.await()
            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
            primaryConfigData?.let {
                if (it.isSuccess) {
                    if (it.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
                        // Update previously selected address back into app
                        LocationHelper.onLocationChanged(selectedAddress, false)
                        fetchPrimaryConfigAndFeed(
                            LatLon(previousLat, previousLon),
                            false,
                            null,
                            remoteConfigUtils,
                            true,
                            false
                        )
                        fetchSecondaryConfig(
                            PreferencesManager.get(
                                CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS,
                                "0"
                            )
                        )
                        refetchLocationChangeConfigCount++
                    } else {
                        appPrimaryConfigData = it
                        if (!isMerchantChanged(it)) {
                            when {
                                AppConfigHelper.getRemoteConfig()
                                    .getCwFeedVisibilityFlag() -> cwFeed =
                                    feedData as? CwBasePageResponse
                                else -> appFeed = feedData as? FeedResponse
                            }
                        }
                        appConfigRefreshFlow.emit(RefreshConfigPayload(it, refreshFeedOnConfig))
                        addEnabledFeaturesInAnalytics(it)
                    }
                    PreferencesManager.putString(CommonLib.MERCHANT_ID, it.merchantId.toString())
                    it.merchantId?.let { merchantId ->
                        QuickDeliveryLib.provideMerchantId(merchantId)
                    }
                    it.searchConfig?.let {
                        QuickDeliveryLib.provideSearchBarHint(it)
                    }
                }
            }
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
                ZCrashLogger.setString(map.key, map.value)
            }
        } ?: run {
            secondaryMutableConfigFetched.postValue(false)
        }
    }

    private fun isMerchantChanged(primaryData: PrimaryConfigData): Boolean {
        primaryData.nearestAddresses?.let {
            if (it.isNotEmpty() && it[0].merchantId != primaryData.merchantId?.toLong())
                return true
        }
        return false
    }

}


