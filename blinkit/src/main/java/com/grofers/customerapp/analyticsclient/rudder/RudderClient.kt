package com.grofers.customerapp.analyticsclient.rudder

import android.content.Context
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.client.models.EventPayload
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLib
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.grofers.customerapp.BuildConfig.RUDDER_WRITE_KEY
import com.rudderstack.android.sdk.core.BuildConfig
import com.rudderstack.android.sdk.core.RudderClient
import com.rudderstack.android.sdk.core.RudderConfig
import com.rudderstack.android.sdk.core.RudderLogger
import com.rudderstack.android.sdk.core.RudderMessageBuilder
import com.rudderstack.android.sdk.core.RudderTraits
import timber.log.Timber

class RudderClient(applicationContext: Context): AnalyticsClient(applicationContext) {

	private var rudderClient: RudderClient? = null
	private val END_POINT_URI = "https://click.grofer.io"

	companion object {

		private const val SESSION_UUID = "session_uuid"
		private const val SESSION_LAUNCH_SOURCE = "session_launch_source"
		private const val INSTALL_SOURCE = "install_source"
		private const val INSTALL_CAMPAIGN = "install_campaign"
		private const val INSTALL_MEDIUM = "install_medium"
	}

	override fun key(): String = Destination.RUDDER.name

	override fun _init(applicationContext: Context) {
		val rudderBuilder = RudderConfig.Builder()
		rudderBuilder.withDataPlaneUrl(END_POINT_URI)
		if (BuildConfig.DEBUG) {
			rudderBuilder.withLogLevel(RudderLogger.RudderLogLevel.INFO)
		}
//      Updating only if key is available else adv id will be fetched async internally and updated
		BlinkitAnalyticsLib.advertisingId?.let { RudderClient.updateWithAdvertisingId(it) }
		rudderClient = RudderClient.getInstance(applicationContext, RUDDER_WRITE_KEY, rudderBuilder.build())
	}

	override fun _screen(payload: EventPayload) {
		try {
			rudderClient?.screen(RudderMessageBuilder().setEventName(payload.name).setProperty(payload.properties))
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun _identify() {
		val traits = RudderTraits()

		// session
		val sessionAttrs = CommonAnalyticsAttributesImpl.getSessionAttributes()
		traits.put(SESSION_UUID, sessionAttrs.getSessionId())
		traits.put(SESSION_LAUNCH_SOURCE, sessionAttrs.getSessionLaunchData()?.deeplink)

		// acquisition
		val acquisitionAttrs = CommonAnalyticsAttributesImpl.getAcquisitionAttributes()
		traits.put(INSTALL_SOURCE, acquisitionAttrs.getAcquisitionData().source)
		traits.put(INSTALL_CAMPAIGN, acquisitionAttrs.getAcquisitionData().campaign)
		traits.put(INSTALL_MEDIUM, acquisitionAttrs.getAcquisitionData().medium)

		// user
		val userAttrs = CommonAnalyticsAttributesImpl.getUserAttributes()
		traits.putId(userAttrs.getUser().userId)
		traits.put(EventConstants.Key.Global.EXTERNAL_USER_ID, userAttrs.getUser().externalUserId)

		// custom frontend attributes
		CommonAnalyticsAttributesImpl
			.getCustomFrontendAttributes()
			.getAttributes()
			?.forEach { traits.put(it.key, it.value) }

		// backend, // keep this at last only so any properties provided by backend will be preferred
		CommonAnalyticsAttributesImpl.getBackendAttributes().getAttributes()?.forEach { traits.put(it.key, it.value) }

		try {
			rudderClient?.identify(traits, null)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun _track(payload: EventPayload) {
		try {
			rudderClient?.track(RudderMessageBuilder().setEventName(payload.name).setProperty(payload.properties))
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun logout() {
		try {
			rudderClient?.reset()
		} catch (e: Exception) {
			Timber.e(e)
		}
	}
}
