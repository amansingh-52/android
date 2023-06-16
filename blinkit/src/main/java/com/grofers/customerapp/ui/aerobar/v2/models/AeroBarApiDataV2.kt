package com.grofers.customerapp.ui.aerobar.v2.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AeroBarApiDataV2(
    @Expose
    @SerializedName("aerobar_type")
    val aerobarType: String?,
    @Expose
    @SerializedName("max_to_show")
    val maxToShow: Int? = null,
    @Expose
    @SerializedName("items")
    val aerobarItems: ArrayList<AerobarItem>? = null
) : Serializable {
    data class Parameters(
        @Expose
        @SerializedName("impression")
        val impression: Long? = null,
        @Expose
        @SerializedName("tap")
        val tap: Long? = null
    ) : Serializable

    data class CTAFlagData(
        @Expose
        @SerializedName("persist_on_tap")
        val persistOnTap: Boolean? = null,
        @Expose
        @SerializedName("ignore_cooldown")
        val ignoreOnCoolDown: Boolean? = null,
        @Expose
        @SerializedName("ignore_max_count")
        val ignoreMaxCount: Boolean? = null
    ) : Serializable
}
