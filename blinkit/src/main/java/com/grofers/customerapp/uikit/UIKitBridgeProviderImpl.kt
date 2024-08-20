package com.grofers.customerapp.uikit

import android.content.Context
import android.view.View
import com.blinkit.base.utility.constants.MediaType
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.CommonUtils.checkIfMediaThresholdExceed
import com.google.gson.Gson
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.utils.RemoteConfigUtils.Parameters.SHOULD_USE_CUSTOM_EXO_DATA_SOURCE
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.BaseGsonParser
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.data.interfaces.DimensionInterface
import com.zomato.ui.atomiclib.init.providers.UiDataTrackerProvider
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.PerformanceAnalysisTrackerConfig
import com.zomato.ui.lib.init.providers.UIKitBridgeProvider
import com.zomato.ui.lib.utils.UILibBaseSnippetInteractionProvider
import timber.log.Timber
import java.lang.reflect.Type

object UIKitBridgeProviderImpl: UIKitBridgeProvider {

	override fun getAction(type: String, deserializerType: String?): Type? = null

	override fun getBookmarkAnimationData(toggleType: String?): AnimationData? = null

	override fun getBoolenPrefrernceValue(key: String, default: Boolean): Boolean =
		PreferencesManager.getBoolean(key, default)

	override fun getDefaultShimmerPhrasesArrayResource(): Int = R.array.qd_shimmer_phrases_array

	override fun getExtraHorizontalVRs(snippetInteractionProvider: UILibBaseSnippetInteractionProvider): List<Any> =
		emptyList()

	override fun getExtraVRs(snippetInteractionProvider: UILibBaseSnippetInteractionProvider): List<Any> = emptyList()

	override fun getGenericErrorString(): String = ResourceUtils.getString(R.string.something_went_wrong_try_again)

	override fun getGsonInstance(): Gson? = BaseGsonParser.getGson(NetworkConstants.QUICK_DELIVERY_TAG)

	override fun getLanguageWithoutRegionSuffix(): String = ""

	override fun getPerformanceAnalysisTrackerConfig(): PerformanceAnalysisTrackerConfig {
		return PerformanceAnalysisTrackerConfig(
			shouldEnableGlobalPerformanceTracing = BuildConfig.DEBUG,
			customOnCreateLoggerPrefix = "ZPerfTraceLogger: onCreate time taken : ",
			customOnBindLoggerPrefix = "ZPerfTraceLogger: onBind time taken : ",
			shouldEnableOnCreateSystemTracing = false,
			shouldEnableOnCreateMethodTracing = false,
			shouldEnableOnBindSystemTracing = false,
			shouldEnableOnBindMethodTracing = false,
			onCreateSystemTraceTag = null,
			onBindSystemTraceTag = null,
			onCreateMethodTraceTag = null,
			onBindMethodTraceTag = null
		)
	}

	override fun getRetryString(): String = ""

	override fun getSnippetDataType(layoutType: String): Type? = null

	override fun getToggleStateTrackingVar(): String = ""

	override fun getToggleTextFollowSelected(): String = ""

	override fun getToggleTextFollowUnselected(): String = ""

	override fun getToggleTextVoteSelected(): String = ""

	override fun getToggleTextVoteUnselected(): String = ""

	override fun getUIDataTrackerProvider(): UiDataTrackerProvider? = null

	override fun interceptImageUrl(url: String?, dimensionInterface: DimensionInterface?): String? = null

	override fun log(Message: String) {
		Timber.d(Message)
	}

	override fun log(Tag: String, Message: String) {
		Timber.tag(Tag).i(Message)
	}

	override fun logException(e: Throwable) {
		Timber.e(e)
	}

	override fun logJEvent(ename: String, vars: List<String?>) {
	}

	override fun logMessage(message: String) {
		Timber.i(message)
	}

	override fun putBoolenPrefrernceValue(key: String, value: Boolean) {
		PreferencesManager.putBooleanNow(key, value)
	}

	override fun resolveActionItemData(actionItemData: ActionItemData?, context: Context) {
		actionItemData?.let { ActionManager.performAction(context, it) }
	}

	override fun subtleBounceAnimation(view: View) {}

	override fun trackSneakPeekImpression(resId: String, url: String, videoIndex: String, screen: Int) {}

	override fun triggerDeeplink(context: Context, link: String) {
		DeeplinkHelper.handleDeeplinkActionData(context, link)
	}

	override fun shouldUseCustomExoDataSource(): Boolean = QuickDeliveryLib.quickDeliverySDKCallback
		.getRemoteConfigJsonString(SHOULD_USE_CUSTOM_EXO_DATA_SOURCE)
		?.toBooleanStrictOrNull() ?: true

	override fun onVideoSizeFetched(url: String, size: Long) {
		checkIfMediaThresholdExceed(url, size, MediaType.VIDEO)
	}
}
