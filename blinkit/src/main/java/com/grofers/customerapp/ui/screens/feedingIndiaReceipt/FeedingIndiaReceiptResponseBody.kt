package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.lib.organisms.snippets.inputtext.InputTextDataType3
import java.io.Serializable

data class FeedingIndiaReceiptResponseBody(
    @Expose @SerializedName("details_submitted")
    val detailsSubmitted: Boolean? = false,
    @Expose @SerializedName("user_details")
    val userDetails: UserDetails? = null,
    @Expose @SerializedName("submitted_data")
    val submittedData: SubmittedData? = null,
    @Expose @SerializedName("header")
    val header: TextData? = null,
    @Expose @SerializedName("sub_header")
    val subHeader: TextData?
)  {
    data class UserDetails(
        @Expose @SerializedName("pan_no")
        val panNo: InputTextDataType3? = null,
        @Expose @SerializedName("email_id")
        val emailId: InputTextDataType3? = null
    ) : Serializable

    data class SubmittedData(
        @Expose @SerializedName("header")
        val header: TextData? = null,
        @Expose @SerializedName("icon")
        val icon: IconData? = null,
        @Expose @SerializedName("bg_color")
        val bgColor: ColorData? = null
    ) : Serializable
}