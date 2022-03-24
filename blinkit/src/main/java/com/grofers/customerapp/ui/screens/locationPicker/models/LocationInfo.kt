package com.grofers.customerapp.models.address

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.models.GeoCodeJSON.GeocodeResult
import kotlinx.android.parcel.Parcelize

@Parcelize
data class LocationInfo(
        @SerializedName("reverse_geo_address")
        val geocodeResult: GeocodeResult
): Parcelable