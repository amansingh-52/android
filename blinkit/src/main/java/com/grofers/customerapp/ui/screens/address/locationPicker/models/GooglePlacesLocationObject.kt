package com.grofers.customerapp.ui.screens.address.locationPicker.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class GooglePlacesLocationObject(
    @Expose @SerializedName("types")
    val types: List<String>? = null,
    @Expose @SerializedName("place_id")
    val placeId: String? = null,
    @Expose @SerializedName("description")
    var description: String? = null
): Serializable {
    var lat: String? = null
    var lon: String? = null
    var locality: String? = null
    var city: String? = null
    var matchedStringIndex: Int? = 0
    var matchedStringLength: Int? = 0
    var cached: Boolean? = false
    var locationType: String? = null
    var searchQuery: String? = null
}