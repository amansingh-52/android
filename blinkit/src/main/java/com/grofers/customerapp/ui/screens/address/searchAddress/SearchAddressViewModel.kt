package com.grofers.customerapp.ui.screens.address.searchAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.isValidList
import com.grofers.quickdelivery.base.BaseViewModel
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SearchAddressViewModel(private val apiRepo: LocationRepo) : BaseViewModel() {

    private val _curatedAddressMap: MutableLiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>> =
        MutableLiveData()
    val curatedAddressMapLiveData: LiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>>
        get() = _curatedAddressMap

    fun fetchUserAddressesWithRecentSearches() {
        viewModelScope.launch(apiCoroutineContext) {
            val addressHashMap = hashMapOf<Int, ArrayList<RecyclerViewDataInterface>>()

            val userAddresses = apiRepo.fetchUserAddressList()
            userAddresses.addresses?.map {
                it.showBottomSeparator = true
                it.addressType = ViewHolderType.SAVED_LOCATION_ITEM
            }
            addressHashMap[ViewHolderType.SAVED_LOCATION_ITEM] = ArrayList(userAddresses.addresses ?: listOf())
            _curatedAddressMap.postValue(addressHashMap)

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

    fun saveRecentLocationSearches(addressList: List<Address>?) {
        viewModelScope.launch(apiCoroutineContext) {
            if (addressList.isValidList()) {
                addressList?.let { apiRepo.storeRecentLocationSearches(it) }
            }
        }
    }
}