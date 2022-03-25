package com.grofers.customerapp.ui.widget.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Pagination(
    @Expose
    @SerializedName("next_url")
    val nextUrl: String?
) : Serializable
