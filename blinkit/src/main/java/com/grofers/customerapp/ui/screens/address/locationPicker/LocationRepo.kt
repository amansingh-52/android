package com.grofers.customerapp.ui.screens.address.locationPicker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.service.location.LocationProvider
import com.grofers.customerapp.service.location.LocationService
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.base.exception.ExceptionHandlerHelper
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LocationRepo : BaseRepository<AddressList, LocalityApi>(LocalityApi::class.java, NetworkConstants.BLINKIT_TAG) {
    private var deviceLocation = DeviceLocation
    private var remoteConfigUtils = RemoteConfigUtils()
    private var locationProvider = LocationProvider(remoteConfigUtils, deviceLocation)
    private val recentSearchesDao: RecentLocationSearchesDao by lazy { DatabaseManager.database.recentSearchesDao() }

    val searchResultsLd: LiveData<List<GooglePlacesLocationObject>>
        get() = _searchResultsLd
    private val _searchResultsLd = MutableLiveData<List<GooglePlacesLocationObject>>()

    val loaderViewLd: LiveData<Boolean>
        get() = _loaderViewLd
    private val _loaderViewLd = MutableLiveData<Boolean>(false)

    private var _getSearchSuggestionsJob: Job? = null

    var locationService: LocationService = locationProvider.getInstance()

    suspend fun getLocationInfo(
        id: String?,
        lat: String?,
        lon: String?,
        poi: Boolean?
    ): ApiLocationInfoResponse {
        _loaderViewLd.postValue(true)
        if (id?.isNotEmpty() == true) {
            locationService.resetAutoCompleteSessionToken()
        }
        return service.getLocationInfo(id, lat, lon, poi)
    }

    fun getSearchSuggestionResults(query: String, placesClient: PlacesClient) {
        _getSearchSuggestionsJob?.cancel()
        _getSearchSuggestionsJob = CoroutineScope(Dispatchers.IO).launch(ExceptionHandlerHelper.defaultExceptionHandler) {
            locationService.getSuggestionsForString(
                query,
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""),
                placesClient
            ) { response ->
                val predictionList = mutableListOf<GooglePlacesLocationObject>()
                for (prediction in response.autocompletePredictions) {
                    predictionList.add(
                        GooglePlacesLocationObject(
                            null,
                            prediction.placeId,
                            prediction.getFullText(null).toString()
                        )
                    )
                }
                _searchResultsLd.postValue(predictionList)
            }

        }
    }

    fun clearSuggestionResults() {
//        locationService.clearSuggestionResultCallback()
    }

    private fun getUserAddressesFetchedCallback(it: CancellableContinuation<AddressList>): Callback<AddressList> {
        return object : Callback<AddressList> {
            override fun onResponse(
                call: Call<AddressList>,
                response: Response<AddressList>
            ) {
                _loaderViewLd.value = false
                response.body()?.let { it1 ->
                    when (it1.addresses?.isNotEmpty()) {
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
        return CuratedDataHolder(mutableListOf())
    }

    suspend fun fetchUserAddressList(): AddressList {
        return service.getUserAddressList()
    }

    suspend fun deleteUserAddress(addressId: String): Response<Any?> {
        return service.deleteUserAddress(addressId)
    }

    suspend fun getSearchSuggestions(query: String, latitude: String, longitude: String, placesClient: PlacesClient
                                     , onSuccessListener: OnSuccessListener<FindAutocompletePredictionsResponse>)
    {
        return locationService.getSuggestionsForString(query, latitude, longitude, placesClient, onSuccessListener)
    }

    suspend fun saveUserAddress(address: Address): Address {
        return service.saveUserAddress(address)
    }
    
    suspend fun storeRecentLocationSearch(address: Address) : Long {
        return recentSearchesDao.insertLocations(address)
    }

    suspend fun checkIfLocationExistsInDB(address: Address?) : Boolean {
        return address?.let {
            recentSearchesDao.locationExists(it.lat,it.lon)
        } ?: false
    }

    fun fetchRecentSearches(): Flow<List<Address>> {
        return recentSearchesDao.getAll()
    }

    suspend fun editUserAddress(address: Address): Address {
        return service.editAddress(address.id.toString(), address)
    }
}