package com.blinkit.callbacks.consumerappsdk.analytics

import com.blinkit.analytics.consumer.constants.Destination
import com.blinkit.analytics.consumer.models.config.AnalyticsConfig
import com.blinkit.analytics.core.jumbo.constants.JumboTable
import com.blinkit.blinkitCommonsKit.analytics.constants.AnalyticsEvent
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.analytics.AnalyticsCallback

class BlinkitAnalyticsCallback: AnalyticsCallback {

	override fun getIdentifyTableName(): String = Constants.Analytics.IDENTIFY_TABLE_NAME

	override fun shouldFireEventsIfTableNameDoesNotExist(): Boolean = true

	override fun getDefaultAnalyticsConfig(): AnalyticsConfig = AnalyticsConfig(
		events = mapOf(
			AnalyticsEvent.AppLaunch.event to mapOf(
				Destination.JUMBO.name to setOf(JumboTable.IMPRESSION_EVENTS, JumboTable.CLICK_EVENTS),
				Destination.CLEVERTAP.name to null,
				Destination.FIREBASE.name to null,
				Destination.APPSFLYER.name to null,
			), AnalyticsEvent.AppLaunchTraits.event to mapOf(
				Destination.JUMBO.name to setOf(JumboTable.CLICK_EVENTS), Destination.FIREBASE.name to null
			), AnalyticsEvent.HomepageVisit.event to mapOf(
				Destination.JUMBO.name to setOf(JumboTable.CLICK_EVENTS),
				Destination.CLEVERTAP.name to null,
				Destination.FIREBASE.name to null
			)
		)
	)
}
