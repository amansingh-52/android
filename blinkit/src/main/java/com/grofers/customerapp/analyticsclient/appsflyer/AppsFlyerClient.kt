package com.grofers.customerapp.analyticsclient.appsflyer

import android.content.Context
import com.appsflyer.AppsFlyerLib
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.ui.screens.support.utils.Constants

class AppsFlyerClient(val context: Context) : AnalyticsClient {

    lateinit var appsFlyer: AppsFlyerLib
    lateinit var appsflyerEventCreator: AppsflyerEventMapper

    override fun key(): String {
        return Destination.APPS_FLYER.name
    }

    init {
        init()
    }

    override fun init() {
        appsFlyer = AppsFlyerLib.getInstance().init(BuildConfig.APPS_FLYER_KEY, null, context)
        appsFlyer.start(context)
        if (BuildConfig.DEBUG) {
            appsFlyer.setDebugLog(true)
        }
        BlinkitAnalyticsLibCommunicatorImpl.onFrontendAttributesChanged(
            hashMapOf(
                Pair(
                    Constants.APPSFLYER_APP_INSTANCE_ID,
                    appsFlyer.getAppsFlyerUID(context)
                )
            )
        )
        appsflyerEventCreator = AppsflyerEventMapper()
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        appsFlyer.logEvent(context, screenName, null)
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {
        appsFlyer.setCustomerUserId(pTraits.getUserAttributes().getUser().userId)
    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        if (appsflyerEventCreator.isInAppEvent(eventName)) {
            appsFlyer.logEvent(context, appsflyerEventCreator.getEventName(eventName), appsflyerEventCreator.getModifiedPropertyMap(eventName, eventProperties), null)
        }
    }

    override fun login() {

    }

    override fun reset() {
    }

    override fun flush() {
    }
}