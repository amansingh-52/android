package com.grofers.customerapp.common.deviceInfo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.application.UserAttributes

data class DeviceInfoResponse(
    @Expose @SerializedName("message")
    val message: String? = null,

    @Expose @SerializedName("success")
    val success: Boolean = false,

    @Expose
    @SerializedName("user_profile_data")
    val userAttributes: UserAttributes? = null
)
