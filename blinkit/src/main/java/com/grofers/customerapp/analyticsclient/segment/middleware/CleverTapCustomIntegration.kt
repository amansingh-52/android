package com.grofers.customerapp.analyticsclient.segment.middleware

import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.segment.analytics.Analytics
import com.segment.analytics.Properties
import com.segment.analytics.ValueMap
import com.segment.analytics.android.integrations.clevertap.CleverTapIntegration
import com.segment.analytics.integrations.Integration
import com.segment.analytics.integrations.Logger
import com.segment.analytics.integrations.ScreenPayload
import com.segment.analytics.integrations.TrackPayload
import com.segment.analytics.internal.Utils

class CleverTapCustomIntegration(instance: CleverTapAPI?, logger: Logger) : CleverTapIntegration(instance, logger) {

    override fun screen(screen: ScreenPayload?) {
        super.screen(screen)

        screen?.let {
            val trackPayloadBuilder = TrackPayload.Builder()
                    .messageId(screen.messageId())
                    .context(screen.context())
                    .integrations(screen.integrations())
                    .anonymousId(screen.anonymousId())
                    .event(screen.event())
                    .properties(screen.properties())
            screen.timestamp()?.let {
                trackPayloadBuilder.timestamp(it)
            }
            screen.userId()?.let {
                trackPayloadBuilder.userId(it)
            }

            track(trackPayloadBuilder.build())
        }
    }

    override fun track(track: TrackPayload?) {
        var modifiedTrackPayload = track
        track?.let {
            val properties = Properties()
            // this is a hack...
            // CT treats user properties separatly than event properties, so they gets updated for all older events also..
            // therefore sending these properties as event attributes only for CT
            properties[EventKey.DEVICE_PLATFORM] = "android"
            CommonAnalyticsAttributesImpl.getBackendAttributes().getAttributes()?.let { backendAttributes ->
                properties.put(EventKey.LIFETIME_ORDERS, backendAttributes["lifetime_orders"]
                        ?: EventConstants.Value.DEFAULT_INT)
                properties.put(EventKey.SBC_MEMBERSHIP_STATUS, backendAttributes["sbc_status"]
                        ?: AnalyticsManager.DEFAULT_NOT_LOGGED_IN)
            }
            properties.putAll(it.properties())

            val trackPayloadBuilder = it.toBuilder()
                    .properties(properties)
            modifiedTrackPayload = trackPayloadBuilder.build()
        }
        super.track(modifiedTrackPayload)
    }

    object EventKey {
        const val DEVICE_PLATFORM = "device_platform"
        const val SBC_MEMBERSHIP_STATUS = "sbc_membership_status"
        const val LIFETIME_ORDERS = "lifetime_orders"
    }

    companion object {
        private val CLEVERTAP_KEY = "CleverTap"
        private val ACCOUNT_ID_KEY = "clevertap_account_id"
        private val ACCOUNT_TOKEN_KEY = "clevertap_account_token"
        private val ACCOUNT_REGION_KEY = "region"

        val FACTORY: Factory = object : Factory {
            override fun create(settings: ValueMap, analytics: Analytics): Integration<*>? {
                val logger = analytics.logger(CLEVERTAP_KEY)
                val accountID = settings.getString(ACCOUNT_ID_KEY)
                val accountToken = settings.getString(ACCOUNT_TOKEN_KEY)
                var region: String? = settings.getString(ACCOUNT_REGION_KEY)
                if (region != null) {
                    region = region.replace(".", "")
                }

                if (Utils.isNullOrEmpty(accountID) || Utils.isNullOrEmpty(accountToken)) {
                    logger.info("CleverTap+Segment integration attempt to initialize without account id or account token.")
                    return null
                }

                CleverTapAPI.changeCredentials(accountID, accountToken, region)
                val cl = CleverTapAPI.getDefaultInstance(analytics.application)
                logger.info("Configured CleverTap+Segment integration and initialized CleverTap.")

                return CleverTapCustomIntegration(cl, logger)
            }

            override fun key(): String {
                return CLEVERTAP_KEY
            }

        }
    }
}