package com.grofers.customerapp.ui.screens.profile.snippets.profileFooter

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.snippets.GenericCollectionItem
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.atomiclib.utils.rv.helper.SpanLayoutConfig

class ProfileFooterData (
    @Expose @SerializedName("name") val nameData: TextData? = null,
    override var bgColor: ColorData? = null,
    override var spanLayoutConfig: SpanLayoutConfig? = null
): UniversalRvData, GenericCollectionItem