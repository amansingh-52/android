package com.grofers.customerapp.analyticsclient.segment

import android.content.Context
import androidx.lifecycle.Observer
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.EventType
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.analyticsclient.segment.middleware.CleverTapCustomIntegration
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.segment.analytics.Analytics
import com.segment.analytics.Options
import com.segment.analytics.Traits
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SegmentClient(val context: Context, val remoteConfigUtils: RemoteConfigUtils) :
    AnalyticsClient {

    private var _isAnalyticsPropertiesFetchedFromSecondaryData = false
    private var _forceUpdateIdentityCallFlag = false
    private var secondaryConfigObserver: Observer<Boolean> = Observer<Boolean> {
        when {
            it -> _isAnalyticsPropertiesFetchedFromSecondaryData = true
        }
    }

    override fun key(): Destination {
        return Destination.SEGMENT
    }

    init {
        init()
    }

    override fun init() {
        val analyticsBuilder = Analytics.Builder(context, BuildConfig.SEGMENT_KEY)
            .use(CleverTapCustomIntegration.FACTORY).experimentalUseNewLifecycleMethods(false)
        if (BuildConfig.DEBUG) {
            analyticsBuilder.logLevel(Analytics.LogLevel.INFO)
        }
        val analytics = analyticsBuilder.build()
        // Set the initialized instance as a globally accessible instance. _isAnalyticsPropertiesFetchedFromSecondaryData = true
        Analytics.setSingletonInstance(analytics)
        ConfigCall.secondaryMutableConfigFetched.observeForever(secondaryConfigObserver)
    }

    override fun identify(pTraits: CommonAnalyticsAttributes) {
        val traits = generateCommonTraits(commonAttributes = pTraits)
        if (isConditionMetForIdentifyCall()) {
            Analytics.with(context)
                .identify(pTraits.getUserAttributes().getUser().userId, traits, null)
                PreferencesManager.putLongNow(SEGMENT_LAST_IDENTITY_CALL_TIMESTAMP_PREF_KEY, System.currentTimeMillis())
            _isAnalyticsPropertiesFetchedFromSecondaryData = false
        }
    }

    override fun screen(
        screenName: String,
        screenProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        val properties = EventConvertorFactory.convertToSegmentProperties(screenProperties)
        // Firing .screen events as .track to overcome Segment's limitations (cannot disable screen type events at an event level - either it is all or nothing)
        if (remoteConfigUtils.isSegmentScreenEventsEnabled) {
            Analytics.with(context)
                .screen(null, screenName, properties, getDefaultOptions(pTraits))
        } else {
            Analytics.with(context)
                .track(screenName, properties, getDefaultOptions(pTraits))
        }
    }

    override fun track(
        eventName: String,
        eventProperties: Map<String, Any?>?,
        pTraits: CommonAnalyticsAttributes
    ) {
        val properties = EventConvertorFactory.convertToSegmentProperties(eventProperties)
        Analytics.with(context).track(eventName, properties, getDefaultOptions(pTraits))
    }

    override fun login() {
        _forceUpdateIdentityCallFlag = true
        _isAnalyticsPropertiesFetchedFromSecondaryData = false
    }

    override fun reset() {
        Analytics.with(context).reset()
        _forceUpdateIdentityCallFlag = true
        _isAnalyticsPropertiesFetchedFromSecondaryData = false
    }

    override fun flush() {
        ConfigCall.secondaryMutableConfigFetched.removeObserver(secondaryConfigObserver)
    }

    private fun getDefaultOptions(commonAttributes: CommonAnalyticsAttributes): Options? {
        val options = Analytics.with(context).defaultOptions
        options.putContext(
            SegmentAnalyticsContext.TRAITS_KEY,
            generateCommonTraits(commonAttributes)
        )
        return options
    }

    private fun generateCommonTraits(commonAttributes: CommonAnalyticsAttributes): Traits {
        val oldTraits = Analytics.with(context).analyticsContext.traits()

        val newTraits = Traits()

        // session
        commonAttributes.getSessionAttributes().getEventAttributes()?.filter { it.value != null }?.let { newTraits.putAll(it) }

        // acquisition
        commonAttributes.getAcquisitionAttributes().getEventAttributes()?.filter { it.value != null }?.let { newTraits.putAll(it) }

        // backend
        commonAttributes.getBackendAttributes().getAttributes()?.filter { it.value != null }?.let { newTraits.putAll(it) }

        // custom frontend attributes
        commonAttributes.getCustomFrontendAttributes().getAttributes()?.filter { it.value != null }?.let { newTraits.putAll(it) }

        // user
        newTraits[SegmentTraits.ANONYMOUS_ID_KEY] = oldTraits.anonymousId()
        commonAttributes.getUserAttributes().getUser().userId?.let { newTraits[SegmentTraits.USER_ID_KEY] = it }
        commonAttributes.getUserAttributes().getUser().userId?.let { newTraits[USER_ID_KEY_DEPRECATED] = it }
        commonAttributes.getUserAttributes().getUser().phoneNumber?.let { newTraits.putPhone(it) }
        // todo: removing email property from user properties REW-420, figure out a better way
        newTraits.putEmail(null)

        return newTraits
    }

    private fun isConditionMetForIdentifyCall() =
        (((System.currentTimeMillis()
                - PreferencesManager.getLong(SEGMENT_LAST_IDENTITY_CALL_TIMESTAMP_PREF_KEY, 0L))
                >= MIN_TIME_BETWEEN_SEGMENT_IDENTIFY_CALLS_IN_MILLIS)
                || _forceUpdateIdentityCallFlag) && _isAnalyticsPropertiesFetchedFromSecondaryData

    companion object {
        /**
         * should be same as segment keys
         */
        object SegmentAnalyticsContext {
            internal const val TRAITS_KEY = "traits"
        }

        /**
         * should be same as segment keys
         */
        object SegmentTraits {
            internal const val ANONYMOUS_ID_KEY = "anonymousId"
            internal const val USER_ID_KEY = "userId"
        }

        // our keys
        private const val USER_ID_KEY_DEPRECATED = "user_id"

        // other
        private const val SEGMENT_LAST_IDENTITY_CALL_TIMESTAMP_PREF_KEY =
            "segment_last_identity_call_timestamp"
        private const val MIN_TIME_BETWEEN_SEGMENT_IDENTIFY_CALLS_IN_MILLIS = (1000).toLong()
    }
}