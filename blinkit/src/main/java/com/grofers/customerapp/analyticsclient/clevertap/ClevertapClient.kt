package com.grofers.customerapp.analyticsclient.clevertap

import android.content.Context
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.DATA_SENT_TO_CT
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.base.AnalyticsClient
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributes
import com.grofers.customerapp.base.fcm.ClevertapManager

class ClevertapClient(private val context: Context): AnalyticsClient {

	private var clevertapInstance: CleverTapAPI? = null

	override fun key(): String {
		return Destination.CLEVERTAP.name
	}

	init {
		init()
	}

	override fun init() {
		clevertapInstance = CleverTapAPI.getDefaultInstance(context)
	}

	override fun screen(
		screenName: String,
		screenProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		clevertapInstance?.pushEvent(screenName, screenProperties)
	}

	override fun identify(pTraits: CommonAnalyticsAttributes) {
		if (!PreferencesManager.getBoolean(DATA_SENT_TO_CT, false)) {
			clevertapInstance?.onUserLogin(getUserProfile(pTraits))
			PreferencesManager.putBoolean(DATA_SENT_TO_CT, true)
		} else {
			clevertapInstance?.pushProfile(getUserProfile(pTraits))
		}
	}

	override fun track(
		eventName: String,
		eventProperties: Map<String, Any?>?,
		pTraits: CommonAnalyticsAttributes,
		tableNames: List<String>?
	) {
		clevertapInstance?.pushEvent(eventName, eventProperties)
	}

	override fun login(pTraits: CommonAnalyticsAttributes) {
		clevertapInstance?.onUserLogin(getUserProfile(pTraits))
		PreferencesManager.putBoolean(DATA_SENT_TO_CT, true)
	}

	private fun getUserProfile(pTraits: CommonAnalyticsAttributes): Map<String, Any?> {
		val userProfile = mutableMapOf<String, Any?>()
		// user
		userProfile[EventConstants.Key.Clevertap.IDENTITY] = pTraits.getUserAttributes().getUser().userId
		userProfile[EventConstants.Key.Global.USER_ID] = pTraits.getUserAttributes().getUser().userId
		// session
		userProfile[EventConstants.Key.Global.SESSION_UUID] = pTraits.getSessionAttributes().getSessionId()
		userProfile[EventConstants.Key.Global.SESSION_LAUNCH_SOURCE] =
			pTraits.getSessionAttributes().getSessionLaunchData()?.deeplink
		// backend
		userProfile.putAll(pTraits.getBackendAttributes().getAttributes() ?: mutableMapOf())
		// frontend
		userProfile.putAll(pTraits.getCustomFrontendAttributes().getAttributes() ?: mutableMapOf())
		userProfile[EventConstants.Key.CART_ID] =
			pTraits.getCustomFrontendAttributes().getCartAttributes().getCart().cartId
		//acquisition
		userProfile[EventConstants.Key.Global.INSTALL_SOURCE] =
			pTraits.getAcquisitionAttributes().getAcquisitionData().source
		userProfile[EventConstants.Key.Global.INSTALL_CAMPAIGN] =
			pTraits.getAcquisitionAttributes().getAcquisitionData().campaign
		userProfile[EventConstants.Key.Global.INSTALL_MEDIUM] =
			pTraits.getAcquisitionAttributes().getAcquisitionData().medium
		userProfile[EventConstants.Key.Global.INSTALL_REFERRER] =
			pTraits.getAcquisitionAttributes().getAcquisitionData().referrer
		//notification permission
		ClevertapManager.getUserNotificationPermissionMap()?.let {
			userProfile.putAll(it)
		}
		return userProfile
	}

	override fun reset() {
		PreferencesManager.putBoolean(DATA_SENT_TO_CT, false)
	}

	override fun flush() {
		// no op
	}
}
