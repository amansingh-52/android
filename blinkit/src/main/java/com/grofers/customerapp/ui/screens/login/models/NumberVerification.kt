package com.grofers.customerapp.ui.screens.login.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class NumberVerification (
    @Expose @SerializedName("action")
    var action: String? = null,
    @Expose @SerializedName("login")
    var isLogin: Boolean = false,
    @Expose @SerializedName("message")
    var message: String? = null,
    @Expose @SerializedName("success")
    var isSuccess: Boolean = false,
    @Expose @SerializedName("sms_sent")
    var isSmsSent: Boolean = false,
    @Expose @SerializedName("is_new_otp_format")
    var isNewOtpFormat: Boolean = false,
): Serializable