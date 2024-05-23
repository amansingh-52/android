package com.grofers.customerapp.analyticsclient.appsflyer

import android.content.Context
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.client.models.EventPayload
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.ui.screens.support.utils.Constants

class AppsFlyerClient(
	private val applicationContext: Context
): AnalyticsClient(applicationContext), AppsFlyerConversionListener {

	private lateinit var appsFlyer: AppsFlyerLib
	private lateinit var appsflyerEventCreator: AppsflyerEventMapper

	override fun key(): String = Destination.APPSFLYER.name

	override fun _init(applicationContext: Context) {
		appsFlyer = AppsFlyerLib.getInstance().init(BuildConfig.APPS_FLYER_KEY, this, applicationContext)
		appsFlyer.start(applicationContext)
		if (HostAppHelper.isLoggingEnabled()) {
			appsFlyer.setDebugLog(true)
		}
		PreferencesManager.putStringNow(
			Constants.APPSFLYER_APP_INSTANCE_ID, appsFlyer.getAppsFlyerUID(applicationContext)
		)
		appsflyerEventCreator = AppsflyerEventMapper()
	}

	override fun _screen(payload: EventPayload) {
		appsFlyer.logEvent(applicationContext, payload.name, null)
	}

	override fun _identify() {
		appsFlyer.setCustomerUserId(CommonAnalyticsAttributesImpl.getUserAttributes().getUser().userId)
	}

	override fun _track(payload: EventPayload) {
		if (appsflyerEventCreator.isInAppEvent(payload.name)) {
			appsFlyer.logEvent(
				applicationContext,
				appsflyerEventCreator.getEventName(payload.name),
				appsflyerEventCreator.getModifiedPropertyMap(payload.name, payload.properties),
				null
			)
		}
	}

	override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
		DeeplinkAnalytics.trackDeeplinkEvent(
			DeeplinkEvent.EventName.APPSFLYER_CONVERSION_SUCCESS, metadata = p0?.toString()
		)
	}

	override fun onConversionDataFail(p0: String?) {
		DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEvent.EventName.APPSFLYER_CONVERSION_FAILURE, error = p0)
	}

	override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
		DeeplinkAnalytics.trackDeeplinkEvent(
			DeeplinkEvent.EventName.APPSFLYER_APP_OPEN_ATTRIBUTION_SUCCESS, metadata = p0?.toString()
		)
	}

	override fun onAttributionFailure(p0: String?) {
		DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEvent.EventName.APPSFLYER_APP_OPEN_ATTRIBUTION_FAILURE, error = p0)
	}
}
