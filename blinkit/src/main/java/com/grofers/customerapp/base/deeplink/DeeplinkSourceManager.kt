package com.grofers.customerapp.base.deeplink

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.AcquisitionModel
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.toHashMap
import com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME
import com.grofers.customerapp.common.EventConstants as AppEventConstants

object DeeplinkSourceManager {

	const val DEEPLINK = "deeplink"

	const val SOURCE = "source"
	const val CAMPAIGN = "campaign"
	const val MEDIUM = "medium"
	private const val UTM_SOURCE = "utm_source"
	private const val UTM_CAMPAIGN = "utm_campaign"
	private const val UTM_MEDIUM = "utm_medium"

	const val TYPE = "type"
	const val PAYLOAD = "payload"
	const val NOTIFICATION_SENT_TS = "notification_sent_ts"
	const val SENT_TIMESTAMP = "sent_ts"
	const val NOTIFICATION_ID = "notification_id"
	const val NOTIFICATION_TYPE = "notification_type"
	const val URL = "url"

	fun handleDeeplink(deeplinkUrl: String) {
		val properties = HashMap<String, String>()
		addAndTrackDeeplinkSourceParams(Uri.parse(deeplinkUrl), properties)
		properties[DEEPLINK] = deeplinkUrl
		sendDeeplinkFiredEvent(properties)
	}

	fun notificationViewed(notificationTypeId: Int, properties: HashMap<String, Any?>) {
		properties[NOTIFICATION_TYPE] = notificationTypeId
		properties[EVENT_NAME] = AppEventConstants.Name.NOTIFICATION_VIEWED
		ImpressionAnalytics.viewShown(properties)
	}

	fun notificationClicked(intentDeeplink: String?, notificationTypeId: Int, bundle: Bundle?) {
		val notificationPayload = bundle?.toHashMap() ?: hashMapOf()
		val properties = hashMapOf(
			URL to intentDeeplink,
			PAYLOAD to notificationPayload.toString(),
			TYPE to notificationPayload[TYPE],
			SENT_TIMESTAMP to notificationPayload[NOTIFICATION_SENT_TS],
			NOTIFICATION_TYPE to notificationTypeId,
			NOTIFICATION_ID to notificationPayload[NOTIFICATION_ID],
			EVENT_NAME to AppEventConstants.Name.NOTIFICATION_CLICKED
		)
		InteractionAnalytics.trackClick(properties)
	}

	fun isFromNotification(intent: Intent) = intent.getBooleanExtra(CommonLib.BundleConstants.FROM_NOTIFICATION, false)


	private fun sendDeeplinkFiredEvent(properties: HashMap<String, String>) {
		properties[EVENT_NAME] = EventConstants.Name.DEEPLINK_FIRED
		InteractionAnalytics.trackAction(properties as HashMap<String, Any?>)
	}

	private fun addAndTrackDeeplinkSourceParams(deeplinkUri: Uri, properties: HashMap<String, String>) {

		deeplinkUri.getQueryParameter(UTM_CAMPAIGN)?.let { properties[CAMPAIGN] = it }
		deeplinkUri.getQueryParameter(UTM_MEDIUM)?.let { properties[MEDIUM] = it }
		deeplinkUri.getQueryParameter(UTM_SOURCE)?.let { properties[SOURCE] = it }

		updateAcquisitionParams(properties)

	}

	private fun updateAcquisitionParams(properties: HashMap<String, String>) {
		BlinkitAnalyticsLibCommunicatorImpl.onAcquisitionAttributesChanged(
			AcquisitionModel(
				source = properties[SOURCE], campaign = properties[CAMPAIGN], medium = properties[MEDIUM]
			)
		)
	}

}
