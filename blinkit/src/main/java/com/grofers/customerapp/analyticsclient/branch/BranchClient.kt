package com.grofers.customerapp.analyticsclient.branch

import android.content.Context
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.EventType
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.analyticsclient.branch.mapper.BranchEventNameMapper
import com.grofers.customerapp.analyticsclient.branch.mapper.BranchPropertyMapper
import io.branch.referral.Branch

class BranchClient(val context: Context) : AnalyticsClient {

    private lateinit var branchEventCreator: BranchEventCreator
    private var globalProperties = HashMap<String, Any?>()

    override fun key(): Destination {
        return Destination.BRANCH
    }

    init {
        init()
    }

    override fun init() {
        if (BuildConfig.DEBUG) {
            Branch.enableLogging()
        }
        Branch.getAutoInstance(context)

        val eventNameMapper = BranchEventNameMapper()
        val propertyMapper = BranchPropertyMapper()
        branchEventCreator = BranchEventCreator(eventNameMapper, propertyMapper)
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        branchEventCreator.newEvent(screenName, screenProperties, globalProperties)?.logEvent(context)
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {
        globalProperties.clear()
        pTraits.getEventAttributes()?.let { globalProperties.putAll(it) }
    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        branchEventCreator.newEvent(eventName, eventProperties, globalProperties)?.logEvent(context)
    }

    override fun login() {
    }

    override fun reset() {}

    override fun flush() {}
}