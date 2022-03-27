package com.grofers.customerapp.ui.component.bottomnavigationbar

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.TagData
import java.io.Serializable

data class TabHighlightNetworkData(
    @Expose @SerializedName("type") val highlightType: String? = null,
    @Expose @SerializedName("tag") val tag: TagData? = null
) : Serializable {

    companion object {
        const val HIGHLIGHT_TYPE_DOT = "dot"
        const val HIGHLIGHT_TYPE_TAG = "tag"

        fun getDefault() = TabHighlightNetworkData(HIGHLIGHT_TYPE_DOT)
    }
}
