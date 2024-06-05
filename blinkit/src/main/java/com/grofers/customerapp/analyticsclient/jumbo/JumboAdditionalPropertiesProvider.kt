package com.grofers.customerapp.analyticsclient.jumbo

import com.blinkit.base.utility.extensions.toLongOrNull
import com.blinkit.blinkitCommonsKit.utils.eta.MerchantEtaUtils
import com.grofers.blinkitanalytics.base.mapper.AdditionalPropertiesProvider
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.MERCHANT_ID
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.MERCHANT_TYPE
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent

internal class JumboAdditionalPropertiesProvider: AdditionalPropertiesProvider {

	private val eventNames by lazy {
		buildList {
			addAll(productEventNames)
		}
	}

	private val productEventNames by lazy {
		listOf(
			AnalyticsEvent.ProductAdded.event,
			AnalyticsEvent.ProductRemoved.event,
			AnalyticsEvent.ProductShown.event,
			AnalyticsEvent.ProductClicked.event,
			EventConstants.Name.PRODUCT_VIEWED
		)
	}

	override fun getAdditionalPropertiesToAppend(
		eventName: String, eventProperties: Map<String, Any?>?
	): Map<String, Any?>? {
		if (eventName !in eventNames) return null

		val additionalEventProperties: MutableMap<String, Any?> = mutableMapOf()

		if (eventName in productEventNames) {
			getPropertiesForProductRelatedEvent(eventProperties)?.let { additionalEventProperties.putAll(it) }
		}

		return additionalEventProperties
	}

	private fun getPropertiesForProductRelatedEvent(eventProperties: Map<String, Any?>?): Map<String, Double>? =
		getProductEta(eventProperties)?.let { mapOf(EventConstants.Key.TIME_TO_DELIVERY_IN_MINS to it) }

	private fun getProductEta(eventProperties: Map<String, Any?>?): Double? {
		val merchantId = eventProperties?.get(MERCHANT_ID).toLongOrNull()?.toString()
		val merchantType = eventProperties?.get(MERCHANT_TYPE)?.toString()
		return MerchantEtaUtils.getMerchantETA(merchantType, merchantId)?.toDouble()
	}
}
