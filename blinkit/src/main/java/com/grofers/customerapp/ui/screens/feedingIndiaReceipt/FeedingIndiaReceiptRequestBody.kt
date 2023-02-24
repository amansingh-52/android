package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class FeedingIndiaReceiptRequestBody(
    @Expose @SerializedName("pan_card")
    val panCard: String,
    @Expose @SerializedName("email")
    val email: String
)