package com.grofers.customerapp.base.deeplink.analytics.models

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.getQueryParameterSafely
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.getDeeplink
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.isWebUrl
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkEventName
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkMode
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkSource
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkType
import com.grofers.customerapp.base.fcm.NotificationUtil
import com.grofers.customerapp.common.isAppFlyersLink
import com.zomato.ui.atomiclib.utils.activity

class DeeplinkEvent {

	var sourceDeeplink: String? = null
		private set

	var deeplink: String? = null
		private set

	@DeeplinkSource
	var sourceName: String? = null
		private set

	@DeeplinkType
	var deeplinkType: String? = null
		private set

	@DeeplinkMode
	var mode: String? = null
		private set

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
		mode = DeeplinkMode.NON_DEGRADED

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
		deeplinkType = if (isDeferred) DeeplinkType.DEFERRED else DeeplinkType.DIRECT

		val deeplinkUri = UrlUtils.getDecodedUri(deeplink) ?: return

		utmSource = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_SOURCE)
		utmCampaign = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_CAMPAIGN)
		utmMedium = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_MEDIUM)
		utmContent = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_CONTENT)
		utmTerm = deeplinkUri.getQueryParameterSafely(EventConstants.Deeplink.UTM_TERM)
	}

	fun track(@DeeplinkEventName eventName: String, metadata: String? = null, error: String? = null) {
		InteractionAnalytics.trackAction(hashMapOf<String, Any?>().apply {
			put(AnalyticsConstants.EVENT_NAME, eventName)

			put(EventConstants.Deeplink.SOURCE_DEEPLINK, sourceDeeplink)
			put(EventConstants.Deeplink.DEEPLINK, deeplink)

			put(EventConstants.Deeplink.SOURCE_NAME, sourceName)
			put(EventConstants.Deeplink.DEEPLINK_TYPE, deeplinkType)
			put(EventConstants.Deeplink.MODE, mode)

			put(EventConstants.Deeplink.REFERRER, referrer)

			put(EventConstants.Deeplink.UTM_SOURCE, utmSource)
			put(EventConstants.Deeplink.UTM_CAMPAIGN, utmCampaign)
			put(EventConstants.Deeplink.UTM_MEDIUM, utmMedium)
			put(EventConstants.Deeplink.UTM_TERM, utmTerm)
			put(EventConstants.Deeplink.UTM_CONTENT, utmContent)

			put(EventConstants.Deeplink.METADATA,
				if (error != null) metadata?.let { it + '\n' + CommonUtils.getStackTrace() }
					?: CommonUtils.getStackTrace() else metadata)

			put(EventConstants.Deeplink.ERROR, error)
		})
	}

	@DeeplinkSource
	private fun getSourceName(deeplink: String? = null, intent: Intent? = null) = when {
		deeplink.isAppFlyersLink() -> DeeplinkSource.APPSFLYER
		CleverTapAPI.getNotificationInfo(intent?.extras).fromCleverTap -> DeeplinkSource.CLEVERTAP
		NotificationUtil.isFromNotification(intent) -> DeeplinkSource.FIREBASE
		deeplink?.isWebUrl() == true -> DeeplinkSource.WEB
		deeplink != null -> DeeplinkSource.APP_LINK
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
