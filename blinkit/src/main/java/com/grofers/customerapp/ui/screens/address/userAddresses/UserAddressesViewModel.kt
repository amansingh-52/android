package com.grofers.customerapp.ui.screens.address.userAddresses

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.BaseViewModel
import kotlinx.coroutines.launch

class UserAddressesViewModel(private val apiLocationRepo: LocationRepo) : BaseViewModel() {

    private val _userAddressesLiveData: MutableLiveData<AddressList> = MutableLiveData()
    val userAddressesLiveData: LiveData<AddressList>
        get() = _userAddressesLiveData

    private val _deleteAddressLiveData: MutableLiveData<String?> = MutableLiveData()
    val deleteAddressLiveData: LiveData<String?>
        get() = _deleteAddressLiveData

    fun fetchUserAddresses() {
        viewModelScope.launch(apiCoroutineContext) {
            when {
                LoginSignUpUtils.isUserLoggedIn() -> {
                    val userAddressList = apiLocationRepo.fetchUserAddressList()
                    userAddressList.addresses?.map {
                        it.showBottomSeparator = true
                        it.addressType = ViewHolderType.SAVED_LOCATION_ITEM
                    }
                    _userAddressesLiveData.postValue(userAddressList)
                }
            }
        }
    }

    fun deleteUserAddress(addressId: String?) {
        viewModelScope.launch(apiCoroutineContext) {
            addressId?.let { id ->
                val deleteAddressResponse = apiLocationRepo.deleteUserAddress(id)
                _deleteAddressLiveData.postValue(if(deleteAddressResponse.isSuccessful) id else null)
            }
        }
    }
}