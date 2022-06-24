package com.grofers.customerapp.common.configcall

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.models.application.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.common.helpers.HostAppConstantsHelper
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.network.NetworkConstants
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.zomato.commons.logging.ZCrashLogger
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object ConfigCall {

    private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT: Int = 1
    private var refetchLocationChangeConfigCount: Int = 0
    private val configRepo by lazy { ConfigRepo() }

    private var appPrimaryConfigData: PrimaryConfigData? = null

    val getAppPrimaryConfigData: PrimaryConfigData?
        get() = appPrimaryConfigData

    private val appConfigRefreshFlow = MutableStateFlow<PrimaryConfigData?>(null)

    fun getAppConfigRefreshFlow(): StateFlow<PrimaryConfigData?> {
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

    //TODO: Shubham, pass remoteConfigUtils using Inject
    suspend fun fetchPrimaryConfig(
        currentLatLon: LatLon?,
        shouldFetchNearestAddress: Boolean,
        selectedAddress: Address?,
        remoteConfigUtils: RemoteConfigUtils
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
        PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
        val primaryConfigData =
            configRepo.fetchPrimaryConfig(
                headers.toMap(),
                HostAppConstantsHelper.getApiAppVersion()?.toString().orEmpty(),
                shouldFetchNearestAddress,
                previousLat,
                previousLon
            )
        PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
        PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.CONFIG_CALL_START_TO_FETCH)
        primaryConfigData?.let {
            if (it.isSuccess) {
                if (it.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
                    LocationHelper.saveAddress(selectedAddress)
                    fetchPrimaryConfig(LatLon(previousLat, previousLon), false, null, remoteConfigUtils)
                    fetchSecondaryConfig(PreferencesManager.get(
                        CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS,
                        "0"
                    ))
                    refetchLocationChangeConfigCount++
                } else {
                    appPrimaryConfigData = it
                    appConfigRefreshFlow.emit(it)
                    remoteConfigUtils.savePrimaryConfig(it)
                    addEnabledFeaturesInAnalytics(it)
                }
                PreferencesManager.putString(CommonLib.MERCHANT_ID, it.merchantId.toString())
                it.merchantId?.let { merchantId ->
                    QuickDeliveryLib.provideMerchantId(merchantId)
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

}


