package com.grofers.customerapp.ui.screens.address.searchAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.ScreenType
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.CommonLib
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.views.loadingErrorOverlay.LoadingErrorOverlayDataType
import com.example.blinkitCommonsKit.base.views.loadingErrorOverlay.ApiRequestType
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.common.models.LoaderItemData
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.isValidList
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SearchAddressViewModel(private val apiRepo: LocationRepo,
                             private val placesClient: PlacesClient
) : BaseViewModel() {

    private val _curatedAddressMapLiveData: MutableLiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>> =
        MutableLiveData()
    val curatedAddressMapLiveData: LiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>>
        get() = _curatedAddressMapLiveData

    private val _locationInfoLiveData: MutableLiveData<ApiLocationInfoResponse> =
        MutableLiveData()
    val locationInfoLiveData: LiveData<ApiLocationInfoResponse>
        get() = _locationInfoLiveData

    private var searchSuggestionJob: Job? = null
    private var showAllSavedAddress = false
    private var starterConfig: SearchActivityStarterConfig? = null

    fun setShowAllAddresses(value: Boolean) {
        showAllSavedAddress = value
    }

    fun setStarterConfig(starterConfig: SearchActivityStarterConfig?) {
        this.starterConfig = starterConfig
    }

    fun fetchUserAddressesWithRecentSearches(onInfoUpdate: Boolean = false) {
        viewModelScope.launch(apiCoroutineContext) {
            if(onInfoUpdate.not()) {
                _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.LOADING(getScreenType()))
            }

            val addressHashMap = hashMapOf<Int, ArrayList<RecyclerViewDataInterface>>()
            var noDataFound = true

            if (starterConfig?.sectionsConfig?.showSavedAddress == true && LoginSignUpUtils.isUserLoggedIn()) {
                val userAddresses = apiRepo.fetchUserAddressList()
                userAddresses.addresses?.map {
                    it.showBottomSeparator = true
                    it.addressType = ViewHolderType.SAVED_LOCATION_ITEM
                }
                addressHashMap[ViewHolderType.SAVED_LOCATION_ITEM] = ArrayList(userAddresses.addresses ?: listOf())
                _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
                _curatedAddressMapLiveData.postValue(addressHashMap)
                noDataFound = false
            }

            if (starterConfig?.sectionsConfig?.showRecentSearches == true) {
                val recentSearches: ArrayList<Address> = arrayListOf()
                apiRepo.fetchRecentSearches().collect { list ->
                    if (list.isValidList()) {
                        list.map { it.addressType = ViewHolderType.RECENT_LOCATION_ITEM }
                        recentSearches.addAll(list)
                        addressHashMap[ViewHolderType.RECENT_LOCATION_ITEM] = ArrayList(recentSearches)
                        _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
                        _curatedAddressMapLiveData.postValue(addressHashMap)
                    } else if(noDataFound) {
                        _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.EMPTY(getScreenType()))
                        _curatedAddressMapLiveData.postValue(hashMapOf())
                    }
                }
            } else if(noDataFound) {
                _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.EMPTY(getScreenType()))
                _curatedAddressMapLiveData.postValue(hashMapOf())
            }
        }
    }

    fun deleteUserAddress(addressData: Address?) {
        viewModelScope.launch(apiCoroutineContext) {
            addressData?.id?.let { id ->
                val deleteAddressResponse = apiRepo.deleteUserAddress(id.toString())
                if (deleteAddressResponse.isSuccessful) {
                    _curatedAddressMapLiveData.postValue(_curatedAddressMapLiveData.value.apply {
                        this?.get(ViewHolderType.SAVED_LOCATION_ITEM)?.remove(addressData)
                    })
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        val lenQuery = query.length
        when {
            lenQuery > 2 -> {
                fetchSuggestionsFromAPI(query)
            }
            else -> {
                onClearSearchResults()
            }
        }
    }

    fun onClearSearchResults() {
        _curatedAddressMapLiveData.postValue(_curatedAddressMapLiveData.value?.apply {
            remove(ViewHolderType.SUGGESTION_ITEM)
        })
    }

    fun fetchLocationInfo(googlePlaces: GooglePlacesLocationObject, viewHolderType: Int) {
        viewModelScope.launch(apiCoroutineContext) {
            showLoader(true)
            val itemLocationInfo = apiRepo.getLocationInfo(googlePlaces.placeId, null, null, null)
            _locationInfoLiveData.postValue(itemLocationInfo)
        }
    }

    private fun fetchSuggestionsFromAPI(query: String) {
        searchSuggestionJob?.cancel()
        searchSuggestionJob = viewModelScope.launch(apiCoroutineContext) {
            apiRepo.getSearchSuggestions(query,
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""),
                placesClient
            ) { response ->
                val predictionList = mutableListOf<GooglePlacesLocationObject>()

                for (prediction in response.autocompletePredictions) {
                    predictionList.add(GooglePlacesLocationObject(null, prediction.placeId, prediction.getFullText(null).toString()))
                }
                if(predictionList.isValidList()) {
                    _curatedAddressMapLiveData.postValue(_curatedAddressMapLiveData.value?.apply {
                        put(ViewHolderType.SUGGESTION_ITEM, ArrayList(predictionList))
                    })
                }
            }

        }
    }

    fun showLoader(show: Boolean?) {
        when (show) {
            true -> {
                _curatedAddressMapLiveData.postValue(_curatedAddressMapLiveData.value?.apply {
                    put(ViewHolderType.LOADER, arrayListOf(LoaderItemData(true)))
                })
            }
            else -> {
                _curatedAddressMapLiveData.postValue(_curatedAddressMapLiveData.value?.apply {
                    remove(ViewHolderType.LOADER)
                })
            }
        }
    }

    fun getCuratedItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>): List<RecyclerViewDataInterface> {
        val searchAddressItems: ArrayList<RecyclerViewDataInterface> = arrayListOf()
        when {
            starterConfig?.sectionsConfig?.showCurrentLocation == true -> {
                searchAddressItems.add(AddressUtils.currentLocationItem)
            }
            starterConfig?.sectionsConfig?.showAddNewAddress == true -> {
                searchAddressItems.add(AddressUtils.addNewAddressItemV2)
            }
        }

        if(addressMap.containsKey(ViewHolderType.LOADER) && addressMap[ViewHolderType.LOADER].isValidList()) {
            searchAddressItems.addAll(addressMap[ViewHolderType.LOADER] ?: listOf())
            return searchAddressItems
        }

        if(addressMap.containsKey(ViewHolderType.SUGGESTION_ITEM) && addressMap[ViewHolderType.SUGGESTION_ITEM].isValidList()) {
            searchAddressItems.addAll(addressMap[ViewHolderType.SUGGESTION_ITEM] ?: listOf())
            return searchAddressItems
        }

        if (addressMap.containsKey(ViewHolderType.SAVED_LOCATION_ITEM) && addressMap[ViewHolderType.SAVED_LOCATION_ITEM].isValidList()) {
            searchAddressItems.add(AddressUtils.savedAddressHeader)
            var savedAddresses = addressMap[ViewHolderType.SAVED_LOCATION_ITEM] ?: listOf()
            when {
                !showAllSavedAddress && savedAddresses.size > AddressUtils.MAX_SAVED_ADDRESS_TO_SHOW -> {
                    savedAddresses = savedAddresses.subList(0, AddressUtils.MAX_SAVED_ADDRESS_TO_SHOW)
                    (savedAddresses.last() as? Address)?.showBottomSeparator = false
                    searchAddressItems.addAll(savedAddresses)
                    searchAddressItems.add(AddressUtils.seeMoreItem)
                }
                else -> {
                    savedAddresses.forEach { (it as? Address)?.showBottomSeparator = true }
                    searchAddressItems.addAll(savedAddresses)
                }
            }
        }

        if (addressMap.containsKey(ViewHolderType.RECENT_LOCATION_ITEM) && addressMap[ViewHolderType.RECENT_LOCATION_ITEM].isValidList()) {
            searchAddressItems.add(AddressUtils.recentSearchesHeader)
            searchAddressItems.addAll(addressMap[ViewHolderType.RECENT_LOCATION_ITEM] ?: listOf())
        }

        return searchAddressItems
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.ERROR(getScreenType(), null)
    }

    private fun getScreenType() = ScreenType.SEARCH_ADDRESS
}