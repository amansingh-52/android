package com.grofers.customerapp.common.models.geocode

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class Geometry(var location: Location? = null) : Parcelable