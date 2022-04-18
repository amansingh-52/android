package com.grofers.customerapp.common.models.notification

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class NotificationActions(
    @Expose @SerializedName("text")
    var text: String? = null,

    @Expose @SerializedName("uri")
    var uri: String? = null,

    @Expose @SerializedName("icon")
    var icon: String? = null,
)