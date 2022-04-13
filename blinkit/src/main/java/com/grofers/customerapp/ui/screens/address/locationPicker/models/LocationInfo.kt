package com.grofers.customerapp.ui.screens.address.locationPicker.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.geocode.GeocodeResult
import java.io.Serializable


data class LocationInfo(
    @Expose @SerializedName("reverse_geo_address")
    val geocodeResult: GeocodeResult? = null
) : Serializable