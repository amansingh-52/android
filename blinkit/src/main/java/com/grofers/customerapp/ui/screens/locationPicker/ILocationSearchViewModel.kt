package com.grofers.customerapp.ui.screens.locationPicker

import android.location.Location
import com.grofers.customerapp.models.locationInfo.ApiLocationInfoResponse


interface ILocationSearchViewModel {
     fun onSearchQueryChanged(query: String)
     fun onDeviceLocationFetched(location: Location)
     fun resetSearchResults()
}