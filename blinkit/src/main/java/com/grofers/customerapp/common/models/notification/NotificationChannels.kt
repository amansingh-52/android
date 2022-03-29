package com.grofers.customerapp.common.models.notification

import com.google.gson.annotations.SerializedName

data class NotificationChannels(

    @SerializedName("create")
    var create: List<NotificationChannel>? = null,

    @SerializedName("delete")
    var delete: List<String>? = null
) {

}