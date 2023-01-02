package com.grofers.customerapp.ui.screens.login.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class UserDetailResponse(
    @Expose @SerializedName("data")
    val data: ResponseData? = null,
    @Expose @SerializedName("error")
    val error: ErrorData? = null,
    @Expose @SerializedName("success")
    val success: Boolean? = null
)

data class ResponseData(
    @Expose @SerializedName("user_details")
    val userDetails: UserDetails? = null,
    @Expose @SerializedName("valid")
    val valid: Boolean? = null
)

data class UserDetails(
    @Expose @SerializedName("image")
    val image: String? = null,
    @Expose @SerializedName("name")
    val name: String? = null,
    @Expose @SerializedName("phone_number")
    val phoneNumber: String? = null
)

data class ErrorData(
    @Expose @SerializedName("code")
    val code: Int? = null,
    @Expose @SerializedName("debug_message")
    val debugMessage: String? = null,
    @Expose @SerializedName("error_message")
    val errorMessage: ErrorMessage? = null
)

data class ErrorMessage(
    @Expose @SerializedName("message")
    val message: String? = null
)