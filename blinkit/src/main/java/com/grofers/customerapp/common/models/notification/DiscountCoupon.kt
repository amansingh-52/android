package com.grofers.customerapp.common.models.notification

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class DiscountCoupon(
    @Expose @SerializedName("image_url")
    var imageUrl: String? = null,

    @Expose
    @SerializedName("coupon_code")
    var couponCode: String? = null,

    @Expose
    @SerializedName("uri")
    var uri: String? = null,

    @Expose
    @SerializedName("terms")
    var terms: String? = null
) : Serializable