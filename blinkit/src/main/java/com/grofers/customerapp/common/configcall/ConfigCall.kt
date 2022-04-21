package com.grofers.customerapp.common.configcall

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.models.application.SecondaryConfigData
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

object ConfigCall {

    private val configRepo by lazy { ConfigRepo() }

    private val _primaryConfigData = MutableLiveData<PrimaryConfigData?>()

    private val appConfigRefreshFlow = MutableSharedFlow<PrimaryConfigData?>()

    fun getAppConfigRefreshFlow(): SharedFlow<PrimaryConfigData?> {
        return appConfigRefreshFlow
    }

    val primaryConfigDataLD: LiveData<PrimaryConfigData?>
        get() = _primaryConfigData

    val primaryConfigData: PrimaryConfigData?
        get() = _primaryConfigData.value

    private val _secondaryConfigFetched = MutableLiveData<Boolean>()

    private val _secondaryConfigData = MutableLiveData<SecondaryConfigData?>()

    val secondaryConfigData: LiveData<SecondaryConfigData?>
        get() = _secondaryConfigData


    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e(this::class.simpleName, "ConifgCall", throwable)
        doOnError()
    }

    fun doOnError() {

    }

    @DelicateCoroutinesApi
    fun invalidate() {
        _primaryConfigData.postValue(null)
        GlobalScope.launch {
            appConfigRefreshFlow.emit(null)
        }
    }

    fun fetchPrimaryConfig(
        currentLatLon: LatLon?,
        shouldFetchNearestAddress: Boolean,
        previousLatLon: LatLon?
    ) {
        //TODO : EXPECTION HANDLING
        runBlocking(exceptionHandler) {
            val headers: MutableMap<String, String> = mutableMapOf<String, String>()
            var currentLat = currentLatLon?.lat
            var currentLon = currentLatLon?.lon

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
                _primaryConfigData.postValue(primaryConfigData)
                appConfigRefreshFlow.emit(primaryConfigData)
            }
        }
    }

    suspend fun fetchSecondaryConfig(params: String) {
        //TODO : EXPECTION HANDLING
        withContext(Dispatchers.IO + exceptionHandler) {
            val secondaryConfigData = configRepo.fetchSecondaryConfig(params)
            secondaryConfigData?.let {
                _secondaryConfigFetched.postValue(true)
                _secondaryConfigData.postValue(secondaryConfigData)
            } ?: run {
                _secondaryConfigFetched.postValue(false)
            }
        }
    }

}


