package com.grofers.customerapp.analyticsclient.appsflyer

import android.content.Context
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.client.models.EventPayload
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.grofers.customerapp.libraries.appsflyer.AppsflyerSdk

class AppsFlyerClient(applicationContext: Context): AnalyticsClient(applicationContext) {

	private val eventMapper by lazy { AppsflyerEventMapper() }

	override fun key(): String = Destination.APPSFLYER.name

	override fun _init(applicationContext: Context) {
		AppsflyerSdk.init()
	}

	override fun _screen(payload: EventPayload) {
		AppsflyerSdk.logEvent(payload.name)
	}

	override fun _identify() {
		AppsflyerSdk.setUserId(CommonAnalyticsAttributesImpl.getUserAttributes().getUser().userId)
	}

	override fun _track(payload: EventPayload) {
		val eventName = payload.name
		eventMapper.getEventName(eventName)?.let { afEventName ->
			AppsflyerSdk.logEvent(afEventName, eventMapper.getModifiedPropertyMap(eventName, payload.properties))
		}
	}
}
