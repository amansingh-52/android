package com.grofers.customerapp.common.models.cart

import com.google.gson.annotations.SerializedName

data class DialogBoxData(
    @SerializedName("title")
    var title: String? = null,

    @SerializedName("sub_title")
    var subTitle: String? = null,

    @SerializedName("cta_text")
    var ctaText: String? = null,

    @SerializedName("cta_text_2")
    var ctaText2: String? = null
)