package com.grofers.customerapp.ui.component.bottomnavigationbar

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import java.io.Serializable

data class TabTagData(
    @Expose
    @SerializedName("status")
    val status: String? = null,

    @Expose
    @SerializedName("message")
    val message: String? = null,

    @Expose
    @SerializedName("title_text")
    val titleText: String? = null,

    @Expose
    @SerializedName("title_color")
    val titleColorData: ColorData? = null,

    @Expose
    @SerializedName("title_font")
    val titleFontData: TextSizeData? = null,

    @Expose
    @SerializedName("title_bg_color")
    val titleBgColorData: ColorData? = null

) : Serializable
