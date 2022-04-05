package com.grofers.customerapp.common.models.geocode

import android.os.Parcelable
import com.grofers.customerapp.ui.screens.address.common.models.Address
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class GooglePlacesLocationObject(
    protected var name: String? = null,
    protected var lat: String? = null,
    protected var lon: String? = null,
    protected var locality: String? = null,
    protected var city: String? = null,
    protected var types: List<String>? = null,
    protected var locationType: String? = null,
    protected var searchQuery: String? = null,
    protected var address: Address? = null,
    protected var placeId: String? = null,
    protected var cached: Boolean? = false,
    protected var matchedStringIndex: Int? = 0,
    protected var matchedStringLength: Int? = 0
) : Parcelable