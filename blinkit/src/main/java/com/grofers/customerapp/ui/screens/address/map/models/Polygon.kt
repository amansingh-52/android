package com.grofers.customerapp.ui.screens.address.map.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.geocode.Coordinate
import java.io.Serializable

data class Polygon(
    @Expose @SerializedName("id")
    var id: Int = 0,
    @Expose @SerializedName("name")
    var name: String = "",
    @Expose @SerializedName("chain_id")
    var chainId: String? = null,
    @Expose @SerializedName("heuristics")
    var heuristics: String = "",
    @Expose @SerializedName("is_inside")
    var isInside: Boolean = false,
    @Expose @SerializedName("coordinates")
    var coordinates: List<Coordinate> = emptyList(),
    @Expose @SerializedName("centroid")
    var centroid: Coordinate = Coordinate()
): Serializable
