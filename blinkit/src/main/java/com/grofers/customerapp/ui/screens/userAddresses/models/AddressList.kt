package com.grofers.customerapp.ui.screens.userAddresses.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AddressList(
    @Expose @SerializedName("addresses")
    var addresses: List<Address>? = null,
    @Expose @SerializedName("message")
    var message: String? = null
): Serializable