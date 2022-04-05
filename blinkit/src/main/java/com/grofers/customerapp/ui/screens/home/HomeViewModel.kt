package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: HomeRepository) : BaseViewModel() {
    
    private val _shimmerBgVisibility = MutableLiveData<Boolean>()
    val shimmerBgVisibility: LiveData<Boolean>
        get() = _shimmerBgVisibility

    fun fetchPrimaryConfig() {
        val currentLocation = LatLon(
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
            PreferencesManager.get(
                CommonLib.SharedPrefsKeys.LONGITUDE, "0.0"
            )
        )
        if (!AddressAndLocationHelper.checkIfLocationAbsent()) {
            ConfigCall.fetchPrimaryConfig(currentLocation, shouldFetchNearestAddress = false, null)
        }
    }

    fun fetchSecondaryConfig(){
        if (!AddressAndLocationHelper.checkIfLocationAbsent()) {
            viewModelScope.launch {
                ConfigCall.fetchSecondaryConfig(
                    PreferencesManager.get(
                        CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS,
                        "0"
                    )
                )
            }
        }
    }
    
    fun getLocationInfo(id: String?, lat: String?, lon: String?) {
        _shimmerBgVisibility.value = true
        
        viewModelScope.launch(apiCoroutineContext) {
            val response = repository.getLocationInfo(id, lat, lon)
            
            val location = LocationDetails(
                response.coordinate.lat,
                response.coordinate.lon,
                response.displayAddress.addressLine
            )
            
            AddressAndLocationHelper.updateUserLocation(location)
            LocationHelper.onLocationChanged(LocationAndAddress(location, null))
            
            _shimmerBgVisibility.postValue(false)
        }
    }
}