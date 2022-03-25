package com.grofers.customerapp.common.helpers

import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.UserAddress
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

object AddressAndLocationHelper {
    private val locationDetailsFlow = MutableSharedFlow<LocationAndAddress>()
    private var  locationAndAddressDetails: LocationAndAddress? = null
    
    fun initLocationAndAddress(location: LocationDetails, userAddress: UserAddress?) {
        GlobalScope.launch {
            locationDetailsFlow.emit(LocationAndAddress(location, userAddress))
            locationAndAddressDetails = LocationAndAddress(location, userAddress)
        }
    }

    fun updateUserLocation(location: LocationDetails) {
        GlobalScope.launch {
            locationDetailsFlow.emit(LocationAndAddress(location, null))
            locationAndAddressDetails = LocationAndAddress(location, null)
        }
    }

    fun updateUserAddress(userAddress: UserAddress) {
        GlobalScope.launch {
            locationDetailsFlow.emit(LocationAndAddress(userAddress.location, userAddress))
            locationAndAddressDetails =
                LocationAndAddress(
                    userAddress.location,
                    userAddress
                )
            
        }
    }

    fun getCurrentLocation(): LocationDetails {
        return locationAndAddressDetails?.location ?: LocationDetails(
            0.toDouble(),
            0.toDouble()
        )
    }


    fun getCurrentAddress(): UserAddress? {
        return locationAndAddressDetails?.address
    }

    fun getCurrentLocationLiveData(): MutableSharedFlow<LocationAndAddress> {
        return locationDetailsFlow
    }
}

data class LocationAndAddress(val location: LocationDetails, val address: UserAddress?)
