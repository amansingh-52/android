package com.grofers.customerapp.common.models.geocode

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by shubhamgupta on {28/03/22}
 */

data class AddressResult(
    @Expose @SerializedName("name")
    var name: String? = null,

    @Expose @SerializedName("address_components")
    var addresses: ArrayList<AddressComponent>? = null,

    @Expose @SerializedName("geometry")
    var geometry: Geometry? = null,

    @Expose @SerializedName("formatted_address")
    var formattedAddress: String? = null
) : Serializable