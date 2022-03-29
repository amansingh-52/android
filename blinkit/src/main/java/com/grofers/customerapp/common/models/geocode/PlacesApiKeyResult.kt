package com.grofers.customerapp.common.models.geocode

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class PlacesApiKeyResult(
    @SerializedName("success")
    private val success: Boolean? = false,

    @SerializedName("api_key")
    private val key: String? = null
) : Parcelable