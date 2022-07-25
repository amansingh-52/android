package com.grofers.customerapp.ui.bottomnavbar.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import java.io.Serializable

/**
 * Created by sachin on 25/03/22.
 */
data class BottomNavBarConfigData(
    @Expose @SerializedName("icon_font") val icon: String? = null,
    @Expose @SerializedName("animation_url") val animation: String? = null,
    @Expose @SerializedName("route") val route: String? = null,
    @Expose @SerializedName("data") val data: BlinkitDeeplinkActionData? = null,
    @Expose @SerializedName("action") val action: ActionData? = null,
    @Expose @SerializedName("text") val text: String? = null,
    @Expose @SerializedName("image_url") val imageUrl: String? = null,
) : Serializable {
    data class ActionData(
        @Expose @SerializedName("type") val type: String? = null,
        @Expose @SerializedName("data") val data: BlinkitDeeplinkActionData? = null
    )
}