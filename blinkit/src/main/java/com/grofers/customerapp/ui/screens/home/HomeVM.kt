package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import kotlinx.coroutines.launch

class HomeVM(private val repo: HomeRepo): BaseViewModel() {

    val shimmerBgVisiblityLd: LiveData<Boolean>
        get() = _shimmerBgVisiblityLd
    private val _shimmerBgVisiblityLd = MutableLiveData<Boolean>()

    fun getLocationInfo(id: String?, lat: String?, lon: String?) {
        viewModelScope.launch(apiCoroutineContext) {
            _shimmerBgVisiblityLd.postValue(true)
            val response = repo.getLocationInfo(id,lat,lon)
            val location = LocationDetails(response.coordinate.lat, response.coordinate.lon, response.displayAddress.addressLine)
            AddressAndLocationHelper.updateUserLocation(location)
            LocationHelper.onLocationChanged(LocationAndAddress(location, null))
            _shimmerBgVisiblityLd.postValue(false)
        }
    }
}