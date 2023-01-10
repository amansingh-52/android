package com.grofers.customerapp.ui.screens.address.map

import android.os.Bundle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.google.android.gms.maps.model.LatLng
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MapVM(private val repo: LocationRepo): BaseViewModel() {
    val locationInfoLd: LiveData<ApiLocationInfoResponse>
        get() = _locationInfoLd
    private val _locationInfoLd = MutableLiveData<ApiLocationInfoResponse>()
    private var _locationInfoJob: Job? = null
    val keyboardVisibilityLD = MutableLiveData<Boolean>()

    fun onKeyboardVisibilityChange(visible: Boolean) {
        keyboardVisibilityLD.postValue(visible)
    }

    fun getKeyboardVisiblityChange(): LiveData<Boolean> {
        return keyboardVisibilityLD
    }

    val searchBarVisibility = MutableLiveData<Int>()

    val mapLocationChange: LiveData<Bundle?>
        get() = _mapLocationChange
    private val _mapLocationChange = MutableLiveData<Bundle?>()

    val addEditAddressLd: MutableLiveData<Address>
        get() = _addEditAddressLd
    private val _addEditAddressLd = MutableLiveData<Address>()

    fun getLocationInfo(latLng: LatLng) {
        _locationInfoJob?.cancel()
        _locationInfoJob = viewModelScope.launch (apiCoroutineContext) {
            val locationInfo = repo.getLocationInfo(
                null,
                latLng.latitude.toString(),
                latLng.longitude.toString(),
                true
            )
            _locationInfoLd.postValue(locationInfo)
        }
    }

    fun updateMapLocation(newBundle: Bundle?) {
        _mapLocationChange.postValue(newBundle)
    }

    fun saveUserAddress(address: Address) {
        viewModelScope.launch(apiCoroutineContext) {
            _addEditAddressLd.postValue(repo.saveUserAddress(address))
        }
    }

    fun editUserAddress(address: Address) {
        viewModelScope.launch(apiCoroutineContext) {
            _addEditAddressLd.postValue(repo.editUserAddress(address))
        }
    }

    fun storeSuggestedAddress(address: Address?) {
        viewModelScope.launch(apiCoroutineContext) {
            val locationExists = repo.checkIfLocationExistsInDB(address)
            if(locationExists.not()) {
                address?.let { repo.storeRecentLocationSearch(it) }
            }
        }
    }
}