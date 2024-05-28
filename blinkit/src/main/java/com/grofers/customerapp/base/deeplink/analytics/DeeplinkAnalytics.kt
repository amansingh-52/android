package com.grofers.customerapp.base.deeplink.analytics

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.appsflyer.deeplink.DeepLinkResult
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.AcquisitionModel
import com.grofers.blinkitanalytics.identification.model.SessionLaunchModel
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.getDeeplink
import com.grofers.customerapp.base.deeplink.analytics.models.DeeplinkEvent
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.init.QuickDeliveryLib
import timber.log.Timber
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent as AnalyticsDeeplinkEvent

private const val PLAY_STORE_APP_LAUNCH_LINK = "https://play.google.com/apps/launch?id=com.grofers.customerapp"

object DeeplinkAnalytics {

	var sourceDeeplink: String? = null
		private set(value) {
			field = value
			BlinkitAnalyticsLibCommunicatorImpl.onSessionAttributesChanged(SessionLaunchModel(value))
		}

	private var sessionDeeplinkEvent: DeeplinkEvent? = null
		set(value) {
			field = value
			sourceDeeplink = sessionDeeplinkEvent?.sourceDeeplink

			//set mode after source deeplink is set
			field?.mode =
				if (QuickDeliveryLib.quickDeliverySDKCallback.isDegradedAppLaunch()) AnalyticsDeeplinkEvent.Mode.DEGRADED
				else AnalyticsDeeplinkEvent.Mode.NON_DEGRADED

			trackDeeplinkEvent(AnalyticsDeeplinkEvent.EventName.DEEPLINK_RECEIVED)
		}

	fun init(activity: Activity) {
		val deeplinkEvent = DeeplinkEvent().apply { init(activity) }
		deeplinkEvent.sourceDeeplink?.let { sessionDeeplinkEvent = deeplinkEvent }
	}

	fun setDeeplink(context: Context, deeplink: String, isDeferred: Boolean) {
		val deeplinkEvent = sessionDeeplinkEvent ?: return
		deeplinkEvent.setDeeplink(context, deeplink, isDeferred)

		BlinkitAnalyticsLibCommunicatorImpl.onAcquisitionAttributesChanged(
			AcquisitionModel(
				deeplinkEvent.utmSource, deeplinkEvent.utmCampaign, deeplinkEvent.utmMedium, deeplinkEvent.referrer
			)
		)

		trackDeeplinkEvent(AnalyticsDeeplinkEvent.EventName.DEEPLINK_PROCESSED)
		trackDeeplinkFired(deeplinkEvent)
	}

	fun trackDeeplinkEvent(
		@AnalyticsDeeplinkEvent.EventName eventName: String, metadata: String? = null, error: String? = null
	) {
		val deeplinkEvent = sessionDeeplinkEvent ?: return
		trackDeeplinkEvent(deeplinkEvent, eventName, metadata, error)
	}

	fun trackDeeplinkFailure(
		context: Context, deeplink: String, @AnalyticsDeeplinkEvent.ErrorType error: String? = null
	) {
		if (isDeeplinkFailureEventValid(deeplink).not()) {
			trackDeeplinkEvent(AnalyticsDeeplinkEvent.EventName.DEEPLINK_HANDLED, deeplink)
			return
		}

		val deeplinkEvent = DeeplinkEvent().apply {
			(context as? Activity)?.let { init(it) }
			setDeeplink(context, deeplink)
		}
		trackDeeplinkEvent(deeplinkEvent, AnalyticsDeeplinkEvent.EventName.DEEPLINK_FAILED, error = error)
		trackDeeplinkError(deeplinkEvent)
	}

	fun handleAppsflyer(context: Context, deepLinkResult: DeepLinkResult) {
		trackDeeplinkEvent(
			AnalyticsDeeplinkEvent.EventName.DEFERRED_CLIENT_DEEPLINK_RECEIVED, metadata = deepLinkResult.toString()
		)
		when (deepLinkResult.status) {
			DeepLinkResult.Status.ERROR -> {
				trackDeeplinkEvent(
					AnalyticsDeeplinkEvent.EventName.DEFERRED_CLIENT_RESULT_ERROR,
					error = "APPSFLYER_${deepLinkResult.error?.name}"
				)
				trackDeeplinkFailure(
					context, deepLinkResult.getDeeplink() ?: "", AnalyticsDeeplinkEvent.ErrorType.APPSFLYER_ERROR_STATUS
				)
			}
			DeepLinkResult.Status.FOUND -> {
				trackDeeplinkEvent(
					AnalyticsDeeplinkEvent.EventName.DEFERRED_CLIENT_RESULT_FOUND,
					metadata = deepLinkResult.deepLink.toString()
				)
			}
			else -> {}
		}
	}

	private fun trackDeeplinkEvent(
		deeplinkEvent: DeeplinkEvent,
		@AnalyticsDeeplinkEvent.EventName eventName: String,
		metadata: String? = null,
		error: String? = null
	) {
		Timber.i("$eventName fired for deeplink: ${deeplinkEvent.deeplink}, metadata: $metadata, error: $error")
		deeplinkEvent.track(eventName, metadata, error)
	}

	@Deprecated("Use trackDeeplinkEvent")
	private fun trackDeeplinkFired(deeplinkEvent: DeeplinkEvent) {
		InteractionAnalytics.trackAction(hashMapOf<String, Any?>().apply {
			put(AnalyticsConstants.EVENT_NAME, EventConstants.Name.DEEPLINK_FIRED)
			put(EventConstants.Deeplink.DEEPLINK, deeplinkEvent.deeplink)
			put(EventConstants.Deeplink.SOURCE, deeplinkEvent.utmSource)
			put(EventConstants.Deeplink.CAMPAIGN, deeplinkEvent.utmCampaign)
			put(EventConstants.Deeplink.MEDIUM, deeplinkEvent.utmMedium)
			put(EventConstants.Deeplink.REFERRER, deeplinkEvent.referrer)
			put(EventConstants.Deeplink.SOURCE_NAME, deeplinkEvent.sourceName)
			put(EventConstants.Deeplink.SOURCE_DEEPLINK, sourceDeeplink)
		})
	}

	@Deprecated("Use trackDeeplinkEvent")
	private fun trackDeeplinkError(deeplinkEvent: DeeplinkEvent) {
		InteractionAnalytics.trackAction(hashMapOf<String, Any?>().apply {
			put(AnalyticsConstants.EVENT_NAME, EventConstants.Name.DEEPLINK_ERROR)
			put(EventConstants.Deeplink.DEEPLINK, deeplinkEvent.deeplink)
			put(EventConstants.Deeplink.SOURCE_NAME, deeplinkEvent.sourceName)
			put(EventConstants.Deeplink.SOURCE_DEEPLINK, sourceDeeplink)
		})
	}

	private fun isDeeplinkFailureEventValid(deeplink: String): Boolean {
		val uri = Uri.parse(deeplink)
		return when {
			uri.host == PageConstant.HOME -> false
			uri.host == PageConstant.LOGIN -> LoginSignUpUtils.isUserLoggedIn().not()
			deeplink.startsWith(PLAY_STORE_APP_LAUNCH_LINK) -> false
			else -> true
		}
	}
}
