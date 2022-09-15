package com.grofers.customerapp.common.location.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Karan Gourisaria on 23/08/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class SSIDLocation(
    @Expose @SerializedName("ssid")
    val ssid: String,

    @Expose @SerializedName("latitude")
    val latitude: Double,

    @Expose @SerializedName("longitude")
    val longitude: Double,
) : Serializable