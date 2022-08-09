package com.grofers.customerapp.analyticsclient.clevertap

import android.content.Context
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes

class ClevertapClient(private val context: Context) : AnalyticsClient {

    private var clevertapInstance: CleverTapAPI? = null

    override fun key(): String {
        return Destination.CLEVERTAP.name
    }

    init {
        init()
    }

    override fun init() {
        clevertapInstance = CleverTapAPI.getDefaultInstance(context)
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        // no-ops
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {
        val userProfile = mutableMapOf<String, Any?>()
        // user
        userProfile[EventConstants.Key.Global.USER_ID] =
            pTraits.getUserAttributes().getUser().userId
        userProfile[EventConstants.Key.Global.PHONE] =
            pTraits.getUserAttributes().getUser().phoneNumber
        // session
        userProfile[EventConstants.Key.Global.SESSION_UUID] =
            pTraits.getSessionAttributes().getSessionId()
        userProfile[EventConstants.Key.Global.SESSION_LAUNCH_SOURCE] =
            pTraits.getSessionAttributes().getSessionLaunchData()?.deeplink
        // backend
        userProfile.putAll(pTraits.getBackendAttributes().getAttributes() ?: mutableMapOf())
        // frontend
        userProfile.putAll(pTraits.getCustomFrontendAttributes().getAttributes() ?: mutableMapOf())
        userProfile[EventConstants.Key.CART_ID] =
            pTraits.getCustomFrontendAttributes().getCartAttributes().getCart().cartId
        //acquisition
        userProfile[EventConstants.Key.Global.INSTALL_SOURCE] =
            pTraits.getAcquisitionAttributes().getAcquisitionData().source
        userProfile[EventConstants.Key.Global.INSTALL_CAMPAIGN] =
            pTraits.getAcquisitionAttributes().getAcquisitionData().campaign
        userProfile[EventConstants.Key.Global.INSTALL_MEDIUM] =
            pTraits.getAcquisitionAttributes().getAcquisitionData().medium

        clevertapInstance?.onUserLogin(userProfile)
    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        clevertapInstance?.pushEvent(eventName, eventProperties)
    }

    override fun login() {
        // no-ops
    }

    override fun reset() {
        // no-ops
    }

    override fun flush() {
//        clevertapInstance?.
    }
}