package com.grofers.customerapp.ui.screens.address.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class CoordinatesModel(
        @Expose @SerializedName("lat")
        var lat: Double = 0.0,
        @Expose @SerializedName("lon")
        var lon: Double = 0.0,
) : Serializable