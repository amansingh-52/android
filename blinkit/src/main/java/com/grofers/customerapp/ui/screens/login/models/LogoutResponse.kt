package com.grofers.customerapp.ui.screens.login.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


data class LogoutResponse(
    @SerializedName("message")
    @Expose
    val message: String?,
    @SerializedName("success")
    @Expose
    val success: Boolean?
)
