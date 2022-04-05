package com.grofers.customerapp.ui.screens.address.addAddress.models

import com.google.android.gms.maps.model.LatLng
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Polygon(
    @Expose @SerializedName("id")
    var id: Int,
    @Expose @SerializedName("name")
    var name: String,
    @Expose @SerializedName("chain_id")
    var chainId: String?,
    @Expose @SerializedName("heuristics")
    var heuristics: String,
    @Expose @SerializedName("is_inside")
    var isInside: Boolean,
    @Expose @SerializedName("coordinates")
    var coordinates: List<LatLng>,
    @Expose @SerializedName("centroid")
    var centroid: LatLng
): Serializable
