package com.grofers.customerapp.analyticsclient.jumbo

import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.library.zomato.jumbo2.Jumbo
import java.util.*

class JumboClient() : AnalyticsClient {

    var anonymousId: String? = null
    override fun key(): String {
        return Destination.JUMBO.name
    }

    init {
        init()
    }

    override fun init() {
        anonymousId = UUID.randomUUID().toString()
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        var eventValue = HashMap<String, Any?>()
        eventValue[EVENT_NAME] = screenName
        eventValue[PROPERTIES] = screenProperties
        eventValue[TIMEZONE] = TimeZone.getDefault()
        eventValue[TRAITS] = generateCommonTraits(pTraits)
        Jumbo.sendToJumboWithObjectMap(TABLE_NAME, eventValue)
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {

    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        var eventValue = HashMap<String, Any?>()
        eventValue[EVENT_NAME] = eventName
        eventValue[PROPERTIES] = eventProperties
        eventValue[TIMEZONE] = TimeZone.getDefault().id
        eventValue[TRAITS] = generateCommonTraits(pTraits)
        Jumbo.sendToJumboWithObjectMap(TABLE_NAME, eventValue)
    }

    private fun generateCommonTraits(commonAttributes: CommonAnalyticsAttributes): Map<String, Any?> {

        val newTraits = HashMap<String, Any?>()

        // session
        commonAttributes.getSessionAttributes().getEventAttributes()?.filter { it.value != null }
            ?.let { newTraits.putAll(it) }

        // acquisition
        commonAttributes.getAcquisitionAttributes().getEventAttributes()
            ?.filter { it.value != null }?.let { newTraits.putAll(it) }

        // backend
        commonAttributes.getBackendAttributes().getAttributes()?.filter { it.value != null }
            ?.let { newTraits.putAll(it) }

        // custom frontend attributes
        commonAttributes.getCustomFrontendAttributes().getAttributes()?.filter { it.value != null }
            ?.let { newTraits.putAll(it) }

        // user
        newTraits[ANONYMOUS_ID_KEY] = anonymousId
        commonAttributes.getUserAttributes().getUser().userId?.let { newTraits[USER_ID_KEY] = it }

        return newTraits
    }

    override fun login() {}

    override fun reset() {}

    override fun flush() {}

    companion object {
        const val ANONYMOUS_ID_KEY = "anonymousId"
        const val USER_ID_KEY = "userId"
        const val TABLE_NAME = "blinkit_app_events"
        const val EVENT_NAME = "event_name"
        const val PROPERTIES = "properties"
        const val TIMEZONE = "timezone"
        const val TRAITS = "traits"
    }
}