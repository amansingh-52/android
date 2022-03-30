package com.grofers.customerapp.ui.screens.myAddresses.models


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.screens.addAddress.models.PolygonList
import kotlinx.android.parcel.RawValue
import java.io.Serializable

data class ApiLocationInfoResponse(
        @Expose @SerializedName("display_address")
        var displayAddress: DisplayAddressModel = DisplayAddressModel(),
        @Expose @SerializedName("is_serviceable")
        var isServiceable: Boolean = false,
        @Expose @SerializedName("location_info")
        var locationInfo: @RawValue Map<String, Any>? = null,
        @Expose @SerializedName("poi_data")
        var poiData: PolygonList? = null,
        @Expose @SerializedName("serviceable_merchant_ids")
        var serviceableMerchantIds: List<Long>? = null,
        @Expose @SerializedName("coordinate")
        var coordinate: CoordinatesModel = CoordinatesModel(),
        @Expose @SerializedName("locality")
        var locality: String = "",
        @Expose @SerializedName("city")
        var city: String = ""
) : Serializable