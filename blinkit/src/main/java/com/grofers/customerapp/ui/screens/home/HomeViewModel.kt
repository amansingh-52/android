package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers

class HomeViewModel(private val repository: HomeRepository) : BaseViewModel() {

    private val _shimmerBgVisibility = MutableLiveData<Boolean>()
    val shimmerBgVisibility: LiveData<Boolean>
        get() = _shimmerBgVisibility

    fun fetchConfigs(shouldFetchNearestAddress: Boolean, previousLatLon: LatLon?) {
        viewModelScope.launch(Dispatchers.IO + CoroutineExceptionHandler { _, throwable -> }) {
            val currentLocation = LatLon(
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
                PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.LONGITUDE, "0.0"
                )
            )
            if (!AddressAndLocationHelper.checkIfLocationAbsent()) {

                viewModelScope.launch {
                    ConfigCall.fetchPrimaryConfig(
                        currentLocation,
                        shouldFetchNearestAddress = shouldFetchNearestAddress,
                        previousLatLon
                    )
                }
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
    }

    fun getLocationInfo(id: String?, lat: String?, lon: String?) {
        _shimmerBgVisibility.value = true

        viewModelScope.launch(apiCoroutineContext) {
            val response = repository.getLocationInfo(id, lat, lon)

            val address = Address(
                lat = response.coordinate.lat,
                lon = response.coordinate.lon,
                addressLineFirst = response.displayAddress.addressLine,
                addressLineSecond = response.displayAddress.description
            )
            LocationHelper.onLocationChanged(address)
            AddressUtils.sendAddressToQdSdk(address)
            _shimmerBgVisibility.postValue(false)
        }
    }
}