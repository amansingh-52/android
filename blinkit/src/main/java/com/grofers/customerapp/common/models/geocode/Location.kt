package com.grofers.customerapp.common.models.geocode

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class Location(
    private val lat: Double? = 0.0,
    private val lng: Double? = 0.0
) : Parcelable