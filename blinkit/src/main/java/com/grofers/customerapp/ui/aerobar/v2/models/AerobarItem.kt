package com.grofers.customerapp.ui.aerobar.v2.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarApiDataV2.CTAFlagData
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarApiDataV2.Parameters
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import com.zomato.ui.atomiclib.utils.ContentDescriptionProvider
import java.io.Serializable

data class AerobarItem(
	@Expose @SerializedName("icon") val imageUrl: String? = null,
	@Expose @SerializedName("title") val title: String? = null,
	@Expose @SerializedName("description") val subtext: String? = null,
	@Expose @SerializedName("booking_consider_time") val bookingConsiderTime: String? = null,
	@Expose @SerializedName("aerobar_id") val aerobarId: String? = null,
	@Expose @SerializedName("aerobar_status") val status: Int? = 0,
	@Expose @SerializedName("type") val persistentState: Int? = 0,
	@Expose @SerializedName("second_is_action_icon") val showLeftIconAction: Int? = 0,
	@Expose @SerializedName("second_action_text") val leftIconActionText: String? = null,
	@Expose @SerializedName("second_deeplink") val leftIconActionDeeplink: String? = null,
	@Expose @SerializedName("first_is_action_icon") val showRightIconAction: Int? = 0,
	@Expose @SerializedName("first_action_text") val rightIconActionText: String? = null,
	@Expose @SerializedName("first_deeplink") val rightIconActionDeeplink: String? = null,
	@Expose @SerializedName("tap_deeplink") val tapDeeplink: String? = null,
	@Expose @SerializedName("lottie_url") val lottieUrl: String? = null,
	@Expose @SerializedName("aerobar_type") val aerobarType: String? = null,
	@Expose @SerializedName("cooldown_period")
	val cooldownPeriod: Parameters? = null,  // cooldownPeriod provides timestamp for aerobar to be visible again based on impressions and tap
	@Expose @SerializedName("max_show_count")
	val maxShowCount: Parameters? = null, // maxShowCount provides frequency of impressions and tap for which the aerobar will remain visible
	@Expose @SerializedName("cta1") val cta1: CTAFlagData? = null,
	@Expose @SerializedName("cta2") val cta2: CTAFlagData? = null,
	@Expose @SerializedName("body") val body: CTAFlagData? = null,
	@Expose @SerializedName("is_rating_snippet_visible") val isRatingSnippetVisible: Boolean? = null,
	@Expose @SerializedName("right_container") val rightContainer: RightContainer? = null,
	@Expose @SerializedName("is_complete_aerobar_tappable") private val isCompleteAeroBarTappable: Boolean? = null,
	@Expose @SerializedName("accessibility_info") override val contentDescription: AccessibilityVoiceOverData? = null,
	@Expose @SerializedName("order_state") val orderState: String? = null,
	@Expose @SerializedName("rating_data") val aerobarRatingData: AerobarRatingData? = null,
	@Expose @SerializedName("init_actions") val initActions : List<ActionItemData>? = null,
	@Expose @SerializedName("image_data") val imageData: ImageData? = null,
	@Expose @SerializedName("click_action") val clickAction: ActionItemData? = null,
): Serializable, BaseTrackingData(), ContentDescriptionProvider {

	fun isRightIconAction(): Boolean = showRightIconAction == 1
	fun isLeftIconAction(): Boolean = showLeftIconAction == 1
	fun isRatingVisible(): Boolean = isRatingSnippetVisible == true

	fun isCompleteAeroBarTappable(): Boolean = isCompleteAeroBarTappable != false

	data class RightContainer(
		@Expose @SerializedName("title") val title: TextData? = null,
		@Expose @SerializedName("subtitle") val subtitle: TextData? = null,
		@Expose @SerializedName("border_color") val borderColor: ColorData? = null,
		@Expose @SerializedName("bg_color") val bgColor: ColorData? = null
	): Serializable
}
