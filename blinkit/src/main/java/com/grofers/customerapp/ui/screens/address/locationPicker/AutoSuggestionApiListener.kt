package com.grofers.customerapp.ui.screens.address.locationPicker

import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import java.util.*

interface AutoSuggestionApiListener {
    fun hideLoader()
    fun processResponse(response: String, query: String)
    fun showLoader()
    fun showError(message: Int)
    fun updateTheSearchResults(locationObjects:ArrayList<GooglePlacesLocationObject>)
}