package com.grofers.customerapp.common.models.application

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class UserAttributes (
    @Expose @SerializedName("cart_count")
    val cartCount: Int = 0,

    @Expose @SerializedName("is_first_order_delivered")
    val isFirstOrderDelivered: Boolean = false,

    @Expose @SerializedName("is_device_id_new")
    val isDeviceIdNew: Boolean = false,

    @Expose @SerializedName("is_undelivered_order_present")
    val isUndeliveredOrderPresent: Boolean = false,

    @Expose @SerializedName("is_first_order_placed")
    val isFirstOrderPlaced: Boolean = false,
): Serializable