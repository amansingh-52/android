package com.grofers.customerapp.common.location.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Karan Gourisaria on 24/08/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class LocationConfigs(
    @Expose @SerializedName("use_location_from_cache")
    var useLocationFromCache: Boolean = false,

    @Expose @SerializedName("max_accuracy_in_metes")
    var maxAccuracyInMeters: Double = 50.0,

    @Expose @SerializedName("max_fetch_timeout_in_ms")
    var maxFetchTimeoutInMs: Long = 500,

    @Expose @SerializedName("max_resolution_retry_count")
    var maxResolutionRetryCount: Long = 50,

    @Expose @SerializedName("update_interval_in_ms")
    var updateIntervalInMs: Long = 500,

    @Expose @SerializedName("fastest_update_interval_in_ms")
    var fastestUpdateIntervalInMs: Long = 200,
) : Serializable
