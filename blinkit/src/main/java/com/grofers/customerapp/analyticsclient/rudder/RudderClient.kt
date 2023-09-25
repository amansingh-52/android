package com.grofers.customerapp.analyticsclient.rudder

import android.content.Context
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLib
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig.RUDDER_WRITE_KEY
import com.rudderstack.android.sdk.core.BuildConfig
import com.rudderstack.android.sdk.core.RudderClient
import com.rudderstack.android.sdk.core.RudderConfig
import com.rudderstack.android.sdk.core.RudderLogger
import com.rudderstack.android.sdk.core.RudderMessageBuilder
import com.rudderstack.android.sdk.core.RudderTraits
import timber.log.Timber

class RudderClient(val context: Context): AnalyticsClient {

	private var rudderClient: RudderClient? = null
	private val END_POINT_URI = "https://click.grofer.io"

	companion object {

		private const val SESSION_UUID = "session_uuid"
		private const val SESSION_LAUNCH_SOURCE = "session_launch_source"
		private const val INSTALL_SOURCE = "install_source"
		private const val INSTALL_CAMPAIGN = "install_campaign"
		private const val INSTALL_MEDIUM = "install_medium"
	}

	override fun key(): String {
		return Destination.RUDDER.name
	}

	init {
		init()
	}

	override fun init() {
		val rudderBuilder = RudderConfig.Builder()
		rudderBuilder.withDataPlaneUrl(END_POINT_URI)
		if (BuildConfig.DEBUG) {
			rudderBuilder.withLogLevel(RudderLogger.RudderLogLevel.INFO)
		}
//      Updating only if key is available else adv id will be fetched async internally and updated
		BlinkitAnalyticsLib.advertisingId?.let {
			RudderClient.updateWithAdvertisingId(it)
		}
		rudderClient = RudderClient.getInstance(
			context, RUDDER_WRITE_KEY, rudderBuilder.build()
		)
	}

	override fun screen(
		screenName: String,
		screenProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		try {
			rudderClient?.screen(
				RudderMessageBuilder().setEventName(screenName).setProperty(screenProperties)
			)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun identify(pTraits: CommonAnalyticsAttributes) {
		val traits = RudderTraits()
		// session
		traits.put(SESSION_UUID, pTraits.getSessionAttributes().getSessionId())
		traits.put(SESSION_LAUNCH_SOURCE, pTraits.getSessionAttributes().getSessionLaunchData()?.deeplink)
		// acquisition
		traits.put(INSTALL_SOURCE, pTraits.getAcquisitionAttributes().getAcquisitionData().source)
		traits.put(INSTALL_CAMPAIGN, pTraits.getAcquisitionAttributes().getAcquisitionData().campaign)
		traits.put(INSTALL_MEDIUM, pTraits.getAcquisitionAttributes().getAcquisitionData().medium)
		// user
		traits.putId(pTraits.getUserAttributes().getUser().userId)
		traits.put(
			EventConstants.Key.Global.EXTERNAL_USER_ID, pTraits.getUserAttributes().getUser().externalUserId
		)
		// custom frontend attributes
		pTraits.getCustomFrontendAttributes().getAttributes()?.forEach { traits.put(it.key, it.value) }
		// backend, // keep this at last only so any properties provided by backend will be preferred
		pTraits.getBackendAttributes().getAttributes()?.forEach { traits.put(it.key, it.value) }
		try {
			rudderClient?.identify(traits, null)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun track(
		eventName: String,
		eventProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		try {
			rudderClient?.track(
				RudderMessageBuilder().setEventName(eventName).setProperty(eventProperties)
			)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun login(pTraits: CommonAnalyticsAttributes) {
		// no-op
	}

	override fun reset() {
		try {
			rudderClient?.reset()
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun flush() {
	}
}
