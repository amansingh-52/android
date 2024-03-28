package com.grofers.customerapp.analyticsclient.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.client.models.EventPayload
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Global
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.utils.AppInfoUtils.getAppInstalledList
import com.grofers.quickdelivery.base.tracking.Constants.APP_INSTALLED
import com.grofers.quickdelivery.base.tracking.Constants.FLAVOR
import java.util.Locale

class FirebaseClient(applicationContext: Context): AnalyticsClient(applicationContext) {

	private lateinit var firebaseAnalytics: FirebaseAnalytics

	private lateinit var firebaseEventCreator: FirebaseEventMapper

	override fun key(): String = Destination.FIREBASE.name

	override fun _init(applicationContext: Context) {
		firebaseAnalytics = FirebaseAnalytics.getInstance(applicationContext)
		firebaseEventCreator = FirebaseEventMapper()
		setDefaultParameters()
	}

	private fun setDefaultParameters() {
		firebaseAnalytics.setDefaultEventParameters(Bundle().apply {
			putString(APP_INSTALLED, getAppInstalledList().joinToString(","))
			putString(FLAVOR, BuildConfig.FLAVOR)
		})
	}

	override fun _screen(payload: EventPayload) {
		firebaseAnalytics.logEvent(getFormattedEventName(payload.name), null)
	}

	override fun _identify() {
		val bundle = Bundle()
		bundle.putString(Global.USER_ID, CommonAnalyticsAttributesImpl.getUserAttributes().getUser().userId)
		firebaseAnalytics.setDefaultEventParameters(bundle)
	}

	override fun _track(payload: EventPayload) {
		firebaseAnalytics.logEvent(
			firebaseEventCreator.getEventName(payload.name) ?: getFormattedEventName(payload.name),
			firebaseEventCreator.getModifiedPropertyBundle(payload.name, payload.properties)
		)
	}

	private fun getFormattedEventName(eventName: String): String {
		return eventName.lowercase(Locale.getDefault()).replace(" ", "_")
	}
}
