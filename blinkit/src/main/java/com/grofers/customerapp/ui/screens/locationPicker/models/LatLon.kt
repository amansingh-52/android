package com.grofers.customerapp.models.address

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class LatLon(
        val lat: String?,
        val lon: String?
): Parcelable