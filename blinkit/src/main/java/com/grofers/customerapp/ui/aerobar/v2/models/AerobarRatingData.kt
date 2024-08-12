package com.grofers.customerapp.ui.aerobar.v2.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.action.ActionItemData

data class AerobarRatingData(
    @Expose @SerializedName("rating_bar_size") var ratingBarSize: Int? = null,
    @Expose @SerializedName("star_spacing") var starSpacing: Int? = null,
    @Expose @SerializedName("rating_action_map") var ratingActionMap: Map<Int, List<ActionItemData>>? = null,
)
