package com.grofers.customerapp.libraries.appsflyer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLinkListener
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk
import com.grofers.customerapp.ui.screens.support.utils.Constants

object AppsflyerSdk: AppsFlyerConversionListener {

	private val context by lazy { BlinkitApplication.getApplicationContext() }

	private var instance: AppsFlyerLib? = null

	fun init() {
		instance = AppsFlyerLib.getInstance()

		instance?.init(BuildConfig.APPS_FLYER_KEY, this, context)

		val isInternationalUser =
			PreferencesManager.get(SharedPrefsKeys.IS_INTERNATIONAL_USER, "").toBooleanStrictOrNull()
		if (isInternationalUser == true) stop() else start()

		if (HostAppHelper.isLoggingEnabled()) instance?.setDebugLog(true)

		PreferencesManager.putStringNow(Constants.APPSFLYER_APP_INSTANCE_ID, instance?.getAppsFlyerUID(context))
	}

	fun start() {
		instance?.stop(false, context)
		instance?.start(context)
	}

	fun stop() {
		instance?.stop(true, context)
	}

	fun performDeeplinking(context: Context, intent: Intent, listener: DeepLinkListener? = null) {
		val instance = instance ?: return
		instance.performOnDeepLinking(intent, context)
		listener?.let { instance.subscribeForDeepLink(it) }
	}

	fun setUserId(userId: String? = null) {
		synchronized(this) { instance?.setCustomerUserId(userId) }
	}

	fun updateUninstallToken(newToken: String) {
		synchronized(this) { instance?.updateServerUninstallToken(context, newToken) }
	}

	fun logEvent(eventName: String, properties: Map<String, Any?>? = null) {
		synchronized(this) { instance?.logEvent(context, eventName, properties) }
	}

	fun isFromAppsflyer(bundle: Bundle): Boolean = bundle.containsKey("af-uinstall-tracking")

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
