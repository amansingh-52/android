package com.grofers.customerapp.ui.aerobar.v2.models

import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarClickListener
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarApiDataV2.CTAFlagData
import com.grofers.quickdelivery.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.Strings
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import java.io.Serializable

data class AeroBarData(
	var type: Int,
	var itemPositionInStack: Int = 0,
	var data: Any? = null,
	var title: String? = null,
	var imageUrl: String? = null,
	var subtitle: String? = null,
	var titleTextData: TextData? = null,
	var subtitleTextData: TextData? = null,
	var isShowProgress: Boolean = false,
	var id: String? = null,
	var aeroBarClickListener: AeroBarClickListener? = null,
	var isRatingSnippetVisible: Boolean = false,
	var deeplink: String? = null,
	var deeplinkPostBackParams: String? = null,
	var showLeftIconAction: Boolean = false,
	var showRightIconAction: Boolean = false,
	var leftActionText: String? = null,
	var rightActionText: String? = null,
	var rightActionTextData: TextData? = null,
	var rightActionTalkBackText: String? = null,
	var leftDeeplink: String? = null,
	var rightDeeplink: String? = null,
	var compoundBtnActionTitleData: TextData? = null,
	var compoundBtnActionSubtitleData: TextData? = null,
	var compoundBtnActionBgColor: ColorData? = null,
	var compoundBtnActionBorderColor: ColorData? = null,
	var canShowGlowAnimation: Boolean = false,
	var imageResourceId: Int = 0,
	var rightIconTalkBackText: String = ResourceUtils.getString(R.string.dismiss),
	var timeStamp: Long = 0,
	var rightIconSize: Float? = null,
	var isCompleteAeroBarTappable: Boolean = true,
	var rightIconElevation: Float? = null,
	var lottieUrl: String? = null,
	var isCanShowtimeSuffixIcon: Boolean? = false,
	var cta1: CTAFlagData? = null,
	var cta2: CTAFlagData? = null,
	var body: CTAFlagData? = null,
	var orderState: String? = null,
	var contentDescription: AccessibilityVoiceOverData? = null,
	private var persistentState: Int = 0,
	var imageData: ImageData? = null,
	var initActions: List<ActionItemData>? = null,
	var aerobarRatingData: AerobarRatingData? = null,
	var clickAction: ActionItemData? = null
): BaseTrackingData(), Serializable {

	private val isPersistent: Boolean
		get() = persistentState == 1

	fun cloneFromAeroBarItemData(apiData: AerobarItem) {
		orderState = apiData.orderState
		id = apiData.aerobarId
		title = apiData.title
		subtitle = apiData.subtext
		imageUrl = apiData.imageUrl
		lottieUrl = apiData.lottieUrl
		deeplink = apiData.tapDeeplink
		showLeftIconAction = apiData.isLeftIconAction()
		showRightIconAction = apiData.isRightIconAction()
		leftActionText = Strings.unescapeHtml(apiData.leftIconActionText)
		rightActionText = Strings.unescapeHtml(apiData.rightIconActionText)
		leftDeeplink = apiData.leftIconActionDeeplink
		rightDeeplink = apiData.rightIconActionDeeplink
		rightIconTalkBackText =
			ResourceUtils.getString(if (isPersistent) R.string.accessibility_empty else R.string.dismiss)
		cta1 = apiData.cta1
		cta2 = apiData.cta2
		body = apiData.body
		trackingDataList = apiData.trackingDataList
		isRatingSnippetVisible = apiData.isRatingVisible()
		contentDescription = apiData.contentDescription
		isCompleteAeroBarTappable = apiData.isCompleteAeroBarTappable()
		imageData = apiData.imageData
		aerobarRatingData = apiData.aerobarRatingData
		clickAction = apiData.clickAction
		if (apiData.rightContainer != null) {
			compoundBtnActionTitleData = apiData.rightContainer.title
			compoundBtnActionSubtitleData = apiData.rightContainer.subtitle
			compoundBtnActionBgColor = apiData.rightContainer.bgColor
			compoundBtnActionBorderColor = apiData.rightContainer.borderColor
		}
		initActions = apiData.initActions
	}

	companion object {

		const val TYPE_API_DATA = 4
		const val TYPE_STATIC_DATA = 5 // like saved draft
	}
}



