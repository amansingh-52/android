package com.grofers.customerapp.common.models.application

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class SecondaryConfigData(
    @Expose @SerializedName("user_log_properties")
    val userLogProperties: Map<String, String>? = null,

    @Expose @SerializedName("analytics_properties")
    val backendAnalyticsAttributes: HashMap<String, Any?>? = null
) : Serializable