package com.grofers.customerapp.ui.screens.address.locationPicker

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by sachin on 21/01/22.
 */
data class TextColorData(
    @Expose @SerializedName("text") val text: String?,
    @Expose @SerializedName("color") val color: String?
): Serializable
