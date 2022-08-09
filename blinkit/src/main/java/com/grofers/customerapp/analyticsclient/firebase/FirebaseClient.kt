package com.grofers.customerapp.analyticsclient.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Global
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import java.util.*

class FirebaseClient(val context: Context) : AnalyticsClient {

    private lateinit var firebaseAnalytics: FirebaseAnalytics

    override fun key(): String {
        return Destination.FIREBASE.name
    }

    init {
        init()
    }

    override fun init() {
        firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        firebaseAnalytics.logEvent(getFormattedEventName(screenName), null)
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {
        val bundle = Bundle()
        bundle.putString(Global.USER_ID, pTraits.getUserAttributes().getUser().userId)
        firebaseAnalytics.setDefaultEventParameters(bundle)
    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        firebaseAnalytics.logEvent(getFormattedEventName(eventName), null)
    }

    private fun getFormattedEventName(eventName: String): String {
        return eventName.toLowerCase(Locale.getDefault()).replace(" ", "_")
    }

    override fun login() {
    }

    override fun reset() {}

    override fun flush() {}
}