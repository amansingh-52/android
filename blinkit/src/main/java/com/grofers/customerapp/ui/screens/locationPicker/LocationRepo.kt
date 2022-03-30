package com.grofers.customerapp.ui.screens.locationPicker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.service.location.LocationProvider
import com.grofers.customerapp.service.location.LocationService
import com.grofers.customerapp.ui.screens.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.myAddresses.models.AddressList
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

class LocationRepo: BaseRepository<AddressList, LocalityApi>(LocalityApi::class.java) {
     private var deviceLocation = DeviceLocation()
     private var remoteConfigUtils = RemoteConfigUtils()
     private var locationProvider = LocationProvider(remoteConfigUtils, deviceLocation)

    val searchResultsLd: LiveData<List<GooglePlacesLocationObject>>
        get() = _searchResultsLd
    private val _searchResultsLd = MutableLiveData<List<GooglePlacesLocationObject>>()

    val loaderViewLd: LiveData<Boolean>
        get() = _loaderViewLd
    private val _loaderViewLd = MutableLiveData<Boolean>(false)

    private var _getSearchSuggestionsJob: Job? = null

    var locationService: LocationService = locationProvider.getInstance()

//    fun getLocationInfo(id: String?, lat: String?, lon: String?, listener: CustomListener<ApiLocationInfoResponse>, retroErrorListener: RetroErrorListener<Any>) {
//        enqueue(service.getLocationInfo(id, lat, lon), listener, retroErrorListener)
//    }

//    suspend fun getLocationInfo(id: String?, lat: String?, lon: String?): ApiLocationInfoResponse {
//        _loaderViewLd.postValue(true)
//        return suspendCancellableCoroutine {
//            service.getLocationInfo(id, lat, lon).enqueue(getCallback(it))
//        }
//    }

    fun getSearchSuggestionResults(query: String){
        _getSearchSuggestionsJob?.cancel()
        _getSearchSuggestionsJob = CoroutineScope(Dispatchers.IO).launch {
            val response = locationService.getSuggestionsForString(query, PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""), PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""))
            _searchResultsLd.postValue(response)
        }
    }

    fun clearSuggestionResults() {
//        locationService.clearSuggestionResultCallback()
    }

    private fun <T> getCallback(it: CancellableContinuation<T>): Callback<T> {
        return object : Callback<T> {
            override fun onResponse(
                    call: Call<T>,
                    response: Response<T>
            ) {
                _loaderViewLd.value = false
                response.body()?.let { it1 ->
                    it.resumeWith(Result.success(it1))
                    return
                }
                it.resumeWith(Result.failure(Throwable(response.message())))
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                _loaderViewLd.value = false
                it.resumeWith(Result.failure(t))
            }
        }
    }


    private fun  getUserAddressesFetchedCallback(it: CancellableContinuation<AddressList>): Callback<AddressList> {
        return object : Callback<AddressList> {
            override fun onResponse(
                    call: Call<AddressList>,
                    response: Response<AddressList>
            ) {
                _loaderViewLd.value = false
                response.body()?.let { it1 ->
                    when (it1.addresses?.isNotEmpty()){
                        true -> it.resumeWith(Result.success(it1))
                        false -> it.resumeWith(Result.failure(Throwable(LocationConstants.EMPTY_ADDRESS_LIST)))
                    }
                    return
                }
                it.resumeWith(Result.failure(Throwable(response.message())))
            }

            override fun onFailure(call: Call<AddressList>, t: Throwable) {
                _loaderViewLd.value = false
                it.resumeWith(Result.failure(t))
            }
        }
    }

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): AddressList? {
        return when (LoginSignUpUtils.isUserLoggedIn()) {
            true -> {
                _loaderViewLd.postValue(true)
                suspendCancellableCoroutine {
                    service.userAddresses?.enqueue(getUserAddressesFetchedCallback(it))
                }
            }
            false -> {
                null
            }
        }
    }

    override fun transformData(data: AddressList): RvListHolder {
        TODO("Not yet implemented")
    }
}