package com.blinkit.callbacks.consumerappsdk.analytics

import com.blinkit.analytics.core.jumbo.constants.JumboTable
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.analytics.AnalyticsCallback
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.networking.AnalyticsConfig
import com.grofers.blinkitanalytics.networking.EventConfig
import com.grofers.blinkitanalytics.networking.IntegrationConfig
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent

class BlinkitAnalyticsCallback: AnalyticsCallback {

	override fun getIdentifyTableName(): String = Constants.Analytics.IDENTIFY_TABLE_NAME

	override fun shouldFireEventsIfTableNameDoesNotExist(): Boolean = true

	override fun getDefaultAnalyticsConfig(): AnalyticsConfig = AnalyticsConfig(
		hashMapOf(
			AnalyticsEvent.AppLaunch.event to EventConfig(
				hashMapOf(
					Destination.JUMBO.name to IntegrationConfig(
						listOf(JumboTable.IMPRESSION_EVENTS, JumboTable.CLICK_EVENTS)
					),
					Destination.CLEVERTAP.name to null,
					Destination.FIREBASE.name to null,
					Destination.APPSFLYER.name to null
				)
			),
			AnalyticsEvent.AppLaunchTraits.event to EventConfig(
				hashMapOf(
					Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.CLICK_EVENTS)),
					Destination.FIREBASE.name to null
				)
			),
			ScreenEventName.Homepage.event to EventConfig(
				hashMapOf(
					Destination.JUMBO.name to IntegrationConfig(listOf(JumboTable.CLICK_EVENTS)),
					Destination.CLEVERTAP.name to null,
					Destination.FIREBASE.name to null
				)
			),
		)
	)
}
