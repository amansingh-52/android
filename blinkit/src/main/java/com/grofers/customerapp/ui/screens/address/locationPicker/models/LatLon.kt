package com.grofers.customerapp.ui.screens.address.locationPicker.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LatLon(
    val lat: String?,
    val lon: String?
) : Parcelable