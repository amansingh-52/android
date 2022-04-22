package com.grofers.customerapp.common.configcall

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.models.application.SecondaryConfigData
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

object ConfigCall {

    private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT: Int = 1
    private var refetchLocationChangeConfigCount: Int = 0
    private val configRepo by lazy { ConfigRepo() }

    private val primaryMutableConfigData = MutableLiveData<PrimaryConfigData?>()

    val primaryConfigData: PrimaryConfigData?
        get() = primaryMutableConfigData.value

    private val appConfigRefreshFlow = MutableSharedFlow<PrimaryConfigData?>()

    fun getAppConfigRefreshFlow(): SharedFlow<PrimaryConfigData?> {
        return appConfigRefreshFlow
    }

    private val secondaryMutableConfigFetched = MutableLiveData<Boolean>()

    private val secondaryMutableConfigData = MutableLiveData<SecondaryConfigData?>()

    val secondaryConfigData: LiveData<SecondaryConfigData?>
        get() = secondaryMutableConfigData

    @DelicateCoroutinesApi
    fun invalidate() {
        primaryMutableConfigData.postValue(null)
        GlobalScope.launch {
            appConfigRefreshFlow.emit(null)
        }
    }

    suspend fun fetchPrimaryConfig(
        currentLatLon: LatLon?,
        shouldFetchNearestAddress: Boolean,
        previousLatLon: LatLon?
    ) {
        val headers: MutableMap<String, String> = mutableMapOf<String, String>()
        val currentLat = currentLatLon?.lat
        val currentLon = currentLatLon?.lon

        var previousLat: String? = null
        var previousLon: String? = null
        if (previousLatLon != null) {
            previousLat = previousLatLon.lat
            previousLon = previousLatLon.lon
        }
        if (currentLat != null && currentLon != null) {
            headers[NetworkConstants.Headers.LATITUDE] = currentLat
            headers[NetworkConstants.Headers.LONGITUDE] = currentLon
        }
        val primaryConfigData =
            configRepo.fetchPrimaryConfig(
                headers.toMap(),
                NetworkConstants.HeaderValues.APP_VERSION_STRING,
                shouldFetchNearestAddress,
                previousLat,
                previousLon
            )
        primaryConfigData?.let {
            if (it.isSuccess) {
                if (it.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
                    saveLatLonInPreferences(
                        previousLatLon?.lat.toString(),
                        previousLatLon?.lon.toString()
                    )
                    fetchPrimaryConfig(previousLatLon, false, null)
                    refetchLocationChangeConfigCount++
                } else {
                    primaryMutableConfigData.postValue(primaryConfigData)
                    appConfigRefreshFlow.emit(primaryConfigData)
                }

            } else {
                // todo handle failure
            }
        }
    }

    private fun saveLatLonInPreferences(lat: String, lon: String) {
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LATITUDE, lat)
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LONGITUDE, lon)
    }

    suspend fun fetchSecondaryConfig(params: String) {
        val secondaryConfigData = configRepo.fetchSecondaryConfig(params)
        secondaryConfigData?.let {
            secondaryMutableConfigFetched.postValue(true)
            secondaryMutableConfigData.postValue(secondaryConfigData)
        } ?: run {
            secondaryMutableConfigFetched.postValue(false)
        }
    }

}


