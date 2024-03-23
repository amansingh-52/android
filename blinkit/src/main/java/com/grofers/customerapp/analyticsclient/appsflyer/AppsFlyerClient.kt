package com.grofers.customerapp.analyticsclient.appsflyer

import android.content.Context
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkEventName
import com.grofers.customerapp.ui.screens.support.utils.Constants

class AppsFlyerClient(val context: Context): AnalyticsClient, AppsFlyerConversionListener {

	lateinit var appsFlyer: AppsFlyerLib
	lateinit var appsflyerEventCreator: AppsflyerEventMapper

	override fun key(): String {
		return Destination.APPSFLYER.name
	}

	init {
		init()
	}

	override fun init() {
		appsFlyer = AppsFlyerLib.getInstance().init(BuildConfig.APPS_FLYER_KEY, this, context)
		appsFlyer.start(context)
		if (HostAppHelper.isLoggingEnabled()) {
			appsFlyer.setDebugLog(true)
		}
		PreferencesManager.putStringNow(Constants.APPSFLYER_APP_INSTANCE_ID, appsFlyer.getAppsFlyerUID(context))
		appsflyerEventCreator = AppsflyerEventMapper()
	}

	override fun screen(
		screenName: String,
		screenProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		appsFlyer.logEvent(context, screenName, null)
	}

	override fun identify(pTraits: CommonAnalyticsAttributes) {
		appsFlyer.setCustomerUserId(pTraits.getUserAttributes().getUser().userId)
	}

	override fun track(
		eventName: String,
		eventProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		if (appsflyerEventCreator.isInAppEvent(eventName)) {
			appsFlyer.logEvent(
				context,
				appsflyerEventCreator.getEventName(eventName),
				appsflyerEventCreator.getModifiedPropertyMap(eventName, eventProperties),
				null
			)
		}
	}

	override fun login(pTraits: CommonAnalyticsAttributes) {
	}

	override fun reset() {
	}

	override fun flush() {
	}

	override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
		DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEventName.APPSFLYER_CONVERSION_SUCCESS, metadata = p0?.toString())
	}

	override fun onConversionDataFail(p0: String?) {
		DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEventName.APPSFLYER_CONVERSION_FAILURE, error = p0)
	}

	override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
		DeeplinkAnalytics.trackDeeplinkEvent(
			DeeplinkEventName.APPSFLYER_APP_OPEN_ATTRIBUTION_SUCCESS, metadata = p0?.toString()
		)
	}

	override fun onAttributionFailure(p0: String?) {
		DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEventName.APPSFLYER_APP_OPEN_ATTRIBUTION_FAILURE, error = p0)
	}
}
