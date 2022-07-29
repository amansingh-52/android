package com.grofers.customerapp.common.models.geocode

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Coordinate(
    @Expose @SerializedName("latitude")
    val latitude: Double = 0.0,
    @Expose @SerializedName("longitude")
    val longitude: Double = 0.0
): Serializable
