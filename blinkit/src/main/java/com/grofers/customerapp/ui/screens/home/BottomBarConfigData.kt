package com.grofers.customerapp.ui.screens.home

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.quickdelivery.base.action.blinkitaction.BlinkitDeeplinkActionData
import java.io.Serializable

/**
 * Created by sachin on 25/03/22.
 */
data class BottomBarConfigData(
    @Expose @SerializedName("icon_font") val icon: String?,
    @Expose @SerializedName("animation_url") val animation: String?,
    @Expose @SerializedName("route") val route: String?,
    @Expose @SerializedName("data") val data: BlinkitDeeplinkActionData?,
    @Expose @SerializedName("text") val text: String?
): Serializable