package com.grofers.customerapp.common.models.orderhistory

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {29/03/22}.
 */
@Parcelize
data class OrderCancelReason(
    @SerializedName("message")
    var message: String? = null,

    @SerializedName("id")
    var id: Int? = 0
) : Parcelable