package com.grofers.customerapp.ui.screens.address.locationPicker.models

import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class SaveAddressResponse(
    @Expose @SerializedName("success")
    val success: Boolean? = null,

    @Expose @SerializedName("message")
    val message: String? = null,

    @Expose @SerializedName("data")
    val address: Address? = null,
): Serializable