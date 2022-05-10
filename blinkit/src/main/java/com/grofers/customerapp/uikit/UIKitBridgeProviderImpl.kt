package com.grofers.customerapp.uikit

import android.content.Context
import android.view.View
import com.google.gson.Gson
import com.grofers.customerapp.R
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.BaseGsonParser
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import java.lang.reflect.Type
import com.zomato.ui.lib.init.providers.UIKitBridgeProvider
import com.zomato.ui.atomiclib.data.interfaces.DimensionInterface
import com.zomato.ui.atomiclib.init.providers.UiDataTrackerProvider
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.PerformanceAnalysisTrackerConfig

object UIKitBridgeProviderImpl : UIKitBridgeProvider {
    override fun getAction(type: String): Type? {
        return null
    }

    override fun getBookmarkAnimationData(): com.zomato.ui.atomiclib.data.image.AnimationData? {
        return null
    }

    override fun getBoolenPrefrernceValue(key: String, default: Boolean): Boolean {
        return PreferencesManager.getBoolean(key,default)
    }

    override fun getDefaultShimmerPhrasesArrayResource(): Int {
        return R.array.qd_shimmer_phrases_array
    }

    override fun getAccentColorData(): ColorData {
        return ColorData(ColorName.GREEN,VariationType.VARIATION_700)
    }

    override fun getGenericErrorString(): String {
        return ResourceUtils.getString(R.string.something_went_wrong_try_again)
    }

    override fun getGsonInstance(): Gson? {
        return BaseGsonParser.getGson()
    }

    override fun getLanguageWithoutRegionSuffix(): String {
        return ""
    }

    override fun getPerformanceAnalysisTrackerConfig(): PerformanceAnalysisTrackerConfig? {
        return null
    }

    override fun getRetryString(): String {
        return ""
    }

    override fun getSnippetDataType(layoutType: String): Type? {
        return null
    }

    override fun getToggleStateTrackingVar(): String {
        return ""
    }

    override fun getToggleTextFollowSelected(): String {
        return ""
    }

    override fun getToggleTextFollowUnselected(): String {
        return ""
    }

    override fun getToggleTextVoteSelected(): String {
        return ""
    }

    override fun getToggleTextVoteUnselected(): String {
        return ""
    }

    override fun getUIDataTrackerProvider(): UiDataTrackerProvider? {
        return null
    }

    override fun interceptImageUrl(url: String?, dimensionInterface: DimensionInterface?): String? {
        return null
    }

    override fun log(Message: String) {
//        TODO("Not yet implemented")
    }

    override fun log(Tag: String, Message: String) {
//        TODO("Not yet implemented")
    }

    override fun logException(e: Throwable) {
//        TODO("Not yet implemented")
    }

    override fun logJEvent(ename: String, vars: List<String?>) {
//        TODO("Not yet implemented")
    }

    override fun putBoolenPrefrernceValue(key: String, value: Boolean) {
        PreferencesManager.putBooleanNow(key,value)
    }

    override fun resolveActionItemData(
        actionItemData: com.zomato.ui.atomiclib.data.action.ActionItemData?,
        context: Context
    ) {
//        TODO("Not yet implemented")
    }

    override fun subtleBounceAnimation(view: View) {
//        TODO("Not yet implemented")
    }

    override fun trackSneakPeekImpression(
        resId: String,
        url: String,
        videoIndex: String,
        screen: Int
    ) {
//        TODO("Not yet implemented")
    }

    override fun triggerDeeplink(context: Context, link: String) {
//        TODO("Not yet implemented")
    }
}