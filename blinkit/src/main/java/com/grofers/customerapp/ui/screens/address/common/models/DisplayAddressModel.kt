package com.grofers.customerapp.ui.screens.address.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable


data class DisplayAddressModel(
        @Expose @SerializedName("address_line")
        var addressLine: String = "",
        @Expose @SerializedName("description")
        var description: String = "",
        @Expose @SerializedName("title")
        var title: String = ""
): Serializable