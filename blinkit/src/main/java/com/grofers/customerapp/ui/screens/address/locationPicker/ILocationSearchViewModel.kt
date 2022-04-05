package com.grofers.customerapp.ui.screens.address.locationPicker

import android.location.Location


interface ILocationSearchViewModel {
     fun onSearchQueryChanged(query: String)
     fun onDeviceLocationFetched(location: Location)
     fun resetSearchResults()
}