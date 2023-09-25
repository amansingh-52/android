package com.grofers.customerapp.analyticsclient.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Global
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.utils.AppInfoUtils.getAppInstalledList
import com.grofers.quickdelivery.base.tracking.Constants.APP_INSTALLED
import com.grofers.quickdelivery.base.tracking.Constants.FLAVOR
import java.util.Locale

class FirebaseClient(val context: Context): AnalyticsClient {

	private lateinit var firebaseAnalytics: FirebaseAnalytics

	private lateinit var firebaseEventCreator: FirebaseEventMapper

	override fun key(): String {
		return Destination.FIREBASE.name
	}

	init {
		init()
	}

	override fun init() {
		firebaseAnalytics = FirebaseAnalytics.getInstance(context)
		firebaseEventCreator = FirebaseEventMapper()
		setDefaultParameters()
	}

	private fun setDefaultParameters() {
		firebaseAnalytics.setDefaultEventParameters(Bundle().apply {
			putString(APP_INSTALLED, getAppInstalledList().joinToString(","))
			putString(FLAVOR, BuildConfig.FLAVOR)
		})
	}

	override fun screen(
		screenName: String,
		screenProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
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
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		firebaseAnalytics.logEvent(
			firebaseEventCreator.getEventName(eventName) ?: getFormattedEventName(eventName),
			firebaseEventCreator.getModifiedPropertyBundle(eventName, eventProperties)
		)
	}

	private fun getFormattedEventName(eventName: String): String {
		return eventName.lowercase(Locale.getDefault()).replace(" ", "_")
	}

	override fun login(pTraits: CommonAnalyticsAttributes) {
	}

	override fun reset() {}

	override fun flush() {}
}
