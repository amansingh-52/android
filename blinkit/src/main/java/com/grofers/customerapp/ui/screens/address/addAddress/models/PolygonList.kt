package com.grofers.customerapp.ui.screens.address.addAddress.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class PolygonList(
    @Expose @SerializedName("polygons")
    var polygons: List<Polygon>
) : Serializable
