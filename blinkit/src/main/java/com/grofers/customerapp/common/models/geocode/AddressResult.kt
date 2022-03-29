package com.grofers.customerapp.common.models.geocode

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class AddressResult(
    @SerializedName("name")
    var name: String? = null,

    @SerializedName("address_components")
    var addresses: ArrayList<AddressComponent>? = null,

    @SerializedName("geometry")
    var geometry: Geometry? = null,

    @SerializedName("formatted_address")
    var formattedAddress: String? = null
) : Parcelable {

}