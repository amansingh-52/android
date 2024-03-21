package com.grofers.customerapp.analyticsclient.clevertap

import android.content.Context
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.DATA_SENT_TO_CT
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.blinkitanalytics.base.Destination
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.client.models.EventPayload
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.CommonAnalyticsAttributesImpl
import com.grofers.customerapp.base.fcm.ClevertapManager

class ClevertapClient(applicationContext: Context): AnalyticsClient(applicationContext) {

	private var clevertapInstance: CleverTapAPI? = null

	override fun key(): String = Destination.CLEVERTAP.name

	override fun _init(applicationContext: Context) {
		clevertapInstance = CleverTapAPI.getDefaultInstance(applicationContext)
	}

	override fun _screen(payload: EventPayload) {
		clevertapInstance?.pushEvent(payload.name, payload.properties)
	}

	override fun _identify() {
		if (!PreferencesManager.getBoolean(DATA_SENT_TO_CT, false)) {
			clevertapInstance?.onUserLogin(getUserProfile())
			PreferencesManager.putBoolean(DATA_SENT_TO_CT, true)
		} else {
			clevertapInstance?.pushProfile(getUserProfile())
		}
	}

	override fun _track(payload: EventPayload) {
		clevertapInstance?.pushEvent(payload.name, payload.properties)
	}

	override fun login() {
		clevertapInstance?.onUserLogin(getUserProfile())
		PreferencesManager.putBoolean(DATA_SENT_TO_CT, true)
	}

	private fun getUserProfile(): Map<String, Any?> {
		val userProfile = mutableMapOf<String, Any?>()

		// user
		val userAttrs = CommonAnalyticsAttributesImpl.getUserAttributes()
		userProfile[EventConstants.Key.Clevertap.IDENTITY] = userAttrs.getUser().userId
		userProfile[EventConstants.Key.Global.USER_ID] = userAttrs.getUser().userId

		// session
		val sessionAttrs = CommonAnalyticsAttributesImpl.getSessionAttributes()
		userProfile[EventConstants.Key.Global.SESSION_UUID] = sessionAttrs.getSessionId()
		userProfile[EventConstants.Key.Global.SESSION_LAUNCH_SOURCE] = sessionAttrs.getSessionLaunchData()?.deeplink

		// backend
		userProfile.putAll(CommonAnalyticsAttributesImpl.getBackendAttributes().getAttributes() ?: mutableMapOf())

		// frontend
		val frontendAttrs = CommonAnalyticsAttributesImpl.getCustomFrontendAttributes()
		userProfile.putAll(frontendAttrs.getAttributes() ?: mutableMapOf())
		userProfile[EventConstants.Key.CART_ID] = frontendAttrs.getCartAttributes().getCart().cartId

		//acquisition
		val acquisitionAttrs = CommonAnalyticsAttributesImpl.getAcquisitionAttributes()
		userProfile[EventConstants.Key.Global.INSTALL_SOURCE] = acquisitionAttrs.getAcquisitionData().source
		userProfile[EventConstants.Key.Global.INSTALL_CAMPAIGN] = acquisitionAttrs.getAcquisitionData().campaign
		userProfile[EventConstants.Key.Global.INSTALL_MEDIUM] = acquisitionAttrs.getAcquisitionData().medium
		userProfile[EventConstants.Key.Global.INSTALL_REFERRER] = acquisitionAttrs.getAcquisitionData().referrer

		//notification permission
		ClevertapManager.getUserNotificationPermissionMap()?.let { userProfile.putAll(it) }

		return userProfile
	}

	override fun logout() {
		PreferencesManager.putBoolean(DATA_SENT_TO_CT, false)
	}
}
