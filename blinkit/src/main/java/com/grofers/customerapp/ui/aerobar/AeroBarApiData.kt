package com.grofers.customerapp.ui.aerobar

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import java.io.Serializable

class AeroBarApiData : Serializable, BaseTrackingData() {
    @Expose
    @SerializedName("image")
    val image: ImageData? = null

    @Expose
    @SerializedName("title")
    val title: TextData? = null

    @Expose
    @SerializedName("subtitle")
    val subtitle: TextData? = null

    @Expose
    @SerializedName("aerobar_id")
    val aerobarId: String? = null

    @Expose
    @SerializedName("type")
    val aeroBarType: AeroBarType? = null

    @Expose
    @SerializedName("right_button")
    val button: ButtonData? = null

    @Expose
    @SerializedName("right_icon")
    val rightIcon: IconData? = null

    @Expose
    @SerializedName("click_action")
    val clickAction: ActionItemData? = null

    @Expose
    @SerializedName("is_rating_snippet_visible")
    val isRatingSnippetVisible: Boolean? = null

    @Expose
    @SerializedName("lottie_url")
    val lottieUrl: String? = null

    @Expose
    @SerializedName("cart_id")
    val cartId: String? = null

    @Expose
    @SerializedName("order_id")
    val orderId: String? = null

    @Expose
    @SerializedName("order_state")
    val orderState: String? = null

    @Expose
    @SerializedName("position")
    val position: Int? = null
}

enum class AeroBarType(val type: String, val dismissable: Boolean, val persistent: Boolean) {
    @SerializedName("non_dismissable")
    @Expose
    NON_DISMISSABLE("non_dismissable", false, true),

    @SerializedName("dismissable_persistant")
    @Expose
    DISMISSABLE_PERSISTANT("dismissable_persistant", true, true),

    @SerializedName("dismissable_non_persistant")
    @Expose
    DISMISSABLE_NON_PERSISTANT("dismissable_non_persistant", true, false)
}