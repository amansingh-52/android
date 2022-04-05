package com.grofers.customerapp.ui.screens.address.locationPicker.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.geocode.GeocodeResult
import kotlinx.android.parcel.Parcelize

@Parcelize
data class LocationInfo(
    @SerializedName("reverse_geo_address")
    val geocodeResult: GeocodeResult
) : Parcelable