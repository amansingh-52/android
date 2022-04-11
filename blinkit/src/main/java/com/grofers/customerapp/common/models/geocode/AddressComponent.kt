package com.grofers.customerapp.common.models.geocode

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by shubhamgupta on {28/03/22}
 */

const val SUBLOCALITY_LEVEL_1 = "sublocality_level_1"
const val SUBLOCALITY_LEVEL_2 = "sublocality_level_2"
const val SUBLOCALITY_LEVEL_3 = "sublocality_level_3"
const val ROUTE = "route"
const val SUBLOCALITY = "sublocality"
const val LOCALITY = "locality"
const val NEIGHBOURHOOD = "neighborhood"
const val PREMISE = "premise"
const val ADMINISTRATIVE_AREA_2 = "administrative_area_level_2"
const val NAME = "name"
const val ESTABLISHMENT = "establishment"


data class AddressComponent(
    @Expose @SerializedName("long_name")
    var name: String? = null,
    var types: ArrayList<String>? = null
) : Serializable