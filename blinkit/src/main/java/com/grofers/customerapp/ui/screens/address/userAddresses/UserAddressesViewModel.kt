package com.grofers.customerapp.ui.screens.address.userAddresses

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.utils.LoginSignUpUtils
import kotlinx.coroutines.launch

class UserAddressesViewModel(private val apiLocationRepo: LocationRepo) : BaseViewModel() {
    private val _userAddressesLiveData: MutableLiveData<AddressList> = MutableLiveData()
    val userAddressesLiveData: LiveData<AddressList>
        get() = _userAddressesLiveData
    
    private val _deleteAddressLiveData: MutableLiveData<String?> = MutableLiveData()
    val deleteAddressLiveData: LiveData<String?>
        get() = _deleteAddressLiveData
    
    fun fetchUserAddresses(onInfoUpdate: Boolean = false) {
        if(onInfoUpdate.not()) {
            _loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.LOADING(getScreenType())
        }

        viewModelScope.launch(apiCoroutineContext) {
            when {
                LoginSignUpUtils.isUserLoggedIn() -> {
                    val userAddressList = apiLocationRepo.fetchUserAddressList()
                    userAddressList.addresses?.map {
                        it.showBottomSeparator = true
                        it.addressType = ViewHolderType.SAVED_LOCATION_ITEM
                    }
                    _loadingErrorOverlayDataType.postValue(
                        if (userAddressList.addresses?.isNullOrEmpty() == true)
                            LoadingErrorOverlayDataType.EMPTY(getScreenType())
                        else
                            LoadingErrorOverlayDataType.NONE(getScreenType())
                    )
                    
                    _userAddressesLiveData.postValue(userAddressList)
                }
            }
        }
    }
    
    fun deleteUserAddress(addressId: String?) {
        _loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.LOADING(getScreenType())
        viewModelScope.launch(apiCoroutineContext) {
            addressId?.let { id ->
                val deleteAddressResponse = apiLocationRepo.deleteUserAddress(id)
                _deleteAddressLiveData.postValue(if (deleteAddressResponse.isSuccessful) id else null)
                _loadingErrorOverlayDataType.postValue(
                    LoadingErrorOverlayDataType.NONE(getScreenType())
                )
            }
        }
    }
    
    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.ERROR(getScreenType(), null)
    }
    
    private fun getScreenType() = ScreenType.OTHER
}