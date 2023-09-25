package com.grofers.customerapp.base.fcm

import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.EventConstants
import com.grofers.quickdelivery.base.tracking.Constants

private const val CAMPAIGN_ID = "campaign_id"
private const val NOTIFICATION_TYPE = "notification_type"
private const val WZRK_ID = "wzrk_id"

class ClevertapAnalyticsHandler {

	fun notificationViewed(properties: Map<String, String>) {
		val shownProperties = hashMapOf<String, Any?>()
		shownProperties.putAll(getExtraProperties(properties))
		shownProperties[Constants.EVENT_NAME] = EventConstants.Name.CLEVERTAP_NOTIFICATION_VIEWED

		ImpressionAnalytics.viewShown(shownProperties)
	}

	fun notificationClicked(properties: HashMap<String, Any?>) {
		val clickProperties = hashMapOf<String, Any?>()
		clickProperties.putAll(getExtraProperties(properties))
		clickProperties[Constants.EVENT_NAME] = EventConstants.Name.CLEVERTAP_NOTIFICATION_CLICKED

		InteractionAnalytics.trackClick(clickProperties)
	}

	private fun getExtraProperties(payload: Map<String, Any?>): HashMap<String, String> {
		val properties = HashMap<String, String>()
		properties[CAMPAIGN_ID] = payload[WZRK_ID].toString().split("_").toTypedArray()[0]
		properties[NOTIFICATION_TYPE] = EventConstants.Value.NotificationType.PUSH
		return properties
	}
}
