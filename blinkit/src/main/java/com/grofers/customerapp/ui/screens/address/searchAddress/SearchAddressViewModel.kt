package com.grofers.customerapp.ui.screens.address.searchAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.isValidList
import com.grofers.quickdelivery.base.BaseViewModel
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SearchAddressViewModel(private val apiRepo: LocationRepo) : BaseViewModel() {

    private val _curatedAddressMap: MutableLiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>> =
        MutableLiveData()
    val curatedAddressMapLiveData: LiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>>
        get() = _curatedAddressMap

    private val _suggestedItemLocationInfo: MutableLiveData<ApiLocationInfoResponse> =
        MutableLiveData()
    val suggestedItemLocationInfo: LiveData<ApiLocationInfoResponse>
        get() = _suggestedItemLocationInfo

    private var searchSuggestionJob: Job? = null
    private var showAllSavedAddress = false
    private var starterConfig: SearchActivityStarterConfig? = null

    fun setShowAllAddresses(value: Boolean) {
        showAllSavedAddress = value
    }

    fun setStarterConfig(starterConfig: SearchActivityStarterConfig?) {
        this.starterConfig = starterConfig
    }

    fun fetchUserAddressesWithRecentSearches() {
        viewModelScope.launch(apiCoroutineContext) {
            val addressHashMap = hashMapOf<Int, ArrayList<RecyclerViewDataInterface>>()

            if (starterConfig?.sectionsConfig?.showSavedAddress == true) {
                val userAddresses = apiRepo.fetchUserAddressList()
                userAddresses.addresses?.map {
                    it.showBottomSeparator = true
                    it.addressType = ViewHolderType.SAVED_LOCATION_ITEM
                }
                addressHashMap[ViewHolderType.SAVED_LOCATION_ITEM] = ArrayList(userAddresses.addresses ?: listOf())
                _curatedAddressMap.postValue(addressHashMap)
            }

            if (starterConfig?.sectionsConfig?.showRecentSearches == true) {
                val recentSearches: ArrayList<Address> = arrayListOf()
                apiRepo.fetchRecentSearches().collect { list ->
                    if (list.isValidList()) {
                        list.map { it.addressType = ViewHolderType.RECENT_LOCATION_ITEM }
                        recentSearches.addAll(list)
                        addressHashMap[ViewHolderType.RECENT_LOCATION_ITEM] = ArrayList(recentSearches)
                        _curatedAddressMap.postValue(addressHashMap)
                    }
                }
            }
        }
    }

    fun deleteUserAddress(addressData: Address?) {
        viewModelScope.launch(apiCoroutineContext) {
            addressData?.id?.let { id ->
                val deleteAddressResponse = apiRepo.deleteUserAddress(id.toString())
                if (deleteAddressResponse.isSuccessful) {
                    _curatedAddressMap.postValue(_curatedAddressMap.value.apply {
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
        _curatedAddressMap.postValue(_curatedAddressMap.value?.apply {
            remove(ViewHolderType.SUGGESTION_ITEM)
        })
    }

    fun fetchLocationFromSuggestions(googlePlaces: GooglePlacesLocationObject) {
        viewModelScope.launch(apiCoroutineContext) {
            val suggestedItemLocation = apiRepo.getLocationInfo(googlePlaces.placeId, null, null)
            _suggestedItemLocationInfo.postValue(suggestedItemLocation)
        }
    }

    private fun fetchSuggestionsFromAPI(query: String) {
        searchSuggestionJob?.cancel()
        searchSuggestionJob = viewModelScope.launch(apiCoroutineContext) {
            val googleLocationSuggestions = apiRepo.getSearchSuggestions(query,
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, ""),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "")
            )

            if(googleLocationSuggestions.isValidList()) {
                _curatedAddressMap.postValue(_curatedAddressMap.value?.apply {
                    put(ViewHolderType.SUGGESTION_ITEM, ArrayList(googleLocationSuggestions))
                })
            }
        }
    }

    fun saveRecentLocationSearches(addressList: List<Address>?) {
        viewModelScope.launch(apiCoroutineContext) {
            if (addressList.isValidList()) {
                addressList?.let { apiRepo.storeRecentLocationSearches(it) }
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
                searchAddressItems.add(AddressUtils.addNewAddressItem)
            }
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
}