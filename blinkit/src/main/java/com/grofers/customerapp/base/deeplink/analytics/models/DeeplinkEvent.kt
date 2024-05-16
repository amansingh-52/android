package com.grofers.customerapp.base.deeplink.analytics.models

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import com.blinkit.analytics.Analytics
import com.blinkit.base.utility.extensions.getStackTrace
import com.blinkit.blinkitCommonsKit.utils.UrlUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.getQueryParameterSafely
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.getDeeplink
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.isWebUrl
import com.grofers.customerapp.base.fcm.NotificationUtil
import com.grofers.customerapp.common.isAppFlyersLink
import com.zomato.ui.atomiclib.utils.activity
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent as AnalyticsDeeplinkEvent

class DeeplinkEvent {

	var sourceDeeplink: String? = null
		private set

	var deeplink: String? = null
		private set

	@AnalyticsDeeplinkEvent.Source
	var sourceName: String? = null
		private set

	@AnalyticsDeeplinkEvent.Type
	var deeplinkType: String? = null
		private set

	@AnalyticsDeeplinkEvent.Mode
	var mode: String? = null

	var referrer: String? = null
		private set

	var utmSource: String? = null
		private set
	var utmCampaign: String? = null
		private set
	var utmMedium: String? = null
		private set
	var utmTerm: String? = null
		private set
	var utmContent: String? = null
		private set

	fun init(activity: Activity) {
		val intent = getIntent(activity) ?: return

		val initialDeeplink = intent.getDeeplink() ?: return

		sourceDeeplink = initialDeeplink
		deeplink = null

		sourceName = getSourceName(initialDeeplink, intent)
		mode = AnalyticsDeeplinkEvent.Mode.NON_DEGRADED

		setReferrer(activity)

		utmSource = null
		utmCampaign = null
		utmMedium = null
		utmTerm = null
		utmContent = null
	}

	fun setDeeplink(context: Context, deeplink: String, isDeferred: Boolean = false) {
		this.deeplink = deeplink

		if (sourceName == null) sourceName = getSourceName(deeplink, getIntent(context))
		deeplinkType = if (isDeferred) AnalyticsDeeplinkEvent.Type.DEFERRED else AnalyticsDeeplinkEvent.Type.DIRECT

		val deeplinkUri = UrlUtils.getDecodedUri(deeplink) ?: return

		utmSource = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_SOURCE)
		utmCampaign = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_CAMPAIGN)
		utmMedium = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_MEDIUM)
		utmContent = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_CONTENT)
		utmTerm = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_TERM)
	}

	fun track(@AnalyticsDeeplinkEvent.EventName eventName: String, metadata: String? = null, error: String? = null) {
		Analytics.JUMBO.trackEvent {
			AnalyticsDeeplinkEvent
				.newBuilder(eventName)
				.setSourceDeeplink(sourceDeeplink)
				.setDeeplink(deeplink)
				.setSourceName(sourceName)
				.setDeeplinkType(deeplinkType)
				.setMode(mode)
				.setReferrer(referrer)
				.setUtmSource(utmSource)
				.setUtmCampaign(utmCampaign)
				.setUtmMedium(utmMedium)
				.setUtmTerm(utmTerm)
				.setUtmContent(utmContent)
				.setError(error)
				.apply {
					(if (error != null) metadata?.let { it + '\n' + getStackTrace() }
						?: getStackTrace() else metadata)?.let { setMetaData(it) }
				}
				.build()
		}
	}

	@AnalyticsDeeplinkEvent.Source
	private fun getSourceName(deeplink: String? = null, intent: Intent? = null) = when {
		deeplink.isAppFlyersLink() -> AnalyticsDeeplinkEvent.Source.APPSFLYER
		CleverTapAPI.getNotificationInfo(intent?.extras).fromCleverTap -> AnalyticsDeeplinkEvent.Source.CLEVERTAP
		NotificationUtil.isFromNotification(intent) -> AnalyticsDeeplinkEvent.Source.FIREBASE
		deeplink?.isWebUrl() == true -> AnalyticsDeeplinkEvent.Source.WEB
		deeplink != null -> AnalyticsDeeplinkEvent.Source.APP_LINK
		else -> null
	}

	private fun getIntent(context: Context) = context.activity()?.intent

	private fun setReferrer(activity: Activity) {
		val referrerUri = if (VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP_MR1) {
			activity.referrer?.takeIf { VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP_MR1 } ?: return
		} else return
		referrer = referrerUri
			.toString()
			.removePrefix("android-app://")
			.takeIf { it != BlinkitApplication.getApplicationContext().packageName }
	}
}
