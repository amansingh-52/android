package com.grofers.customerapp.ui.bottomnavbar.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import java.io.Serializable

/**
 * Created by sachin on 25/03/22.
 */
data class BottomNavBarConfigData(
    @Expose @SerializedName("icon_font") val icon: String?,
    @Expose @SerializedName("animation_url") val animation: String?,
    @Expose @SerializedName("route") val route: String?,
    @Expose @SerializedName("data") val data: BlinkitDeeplinkActionData?,
    @Expose @SerializedName("action") val action: ActionData?,
    @Expose @SerializedName("text") val text: String?,
    @Expose @SerializedName("image_url") val imageUrl: String?,
) : Serializable {
    data class ActionData(
        @Expose @SerializedName("type") val type: String?,
        @Expose @SerializedName("data") val data: BlinkitDeeplinkActionData?
    )
}