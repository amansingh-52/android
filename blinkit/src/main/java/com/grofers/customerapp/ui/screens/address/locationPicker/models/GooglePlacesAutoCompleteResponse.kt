package com.grofers.customerapp.ui.screens.address.locationPicker.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class GooglePlacesAutoCompleteResponse(
    @Expose @SerializedName("predictions")
    val predictions: List<GooglePlacesLocationObject>,
    @Expose @SerializedName("status")
    val status: String,
    @Expose @SerializedName("error_message")
    val errorMessage: String? = null
): Serializable