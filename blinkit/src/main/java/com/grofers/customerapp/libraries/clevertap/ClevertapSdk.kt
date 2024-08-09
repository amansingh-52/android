package com.grofers.customerapp.libraries.clevertap

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.clevertap.android.pushtemplates.PushTemplateNotificationHandler
import com.clevertap.android.sdk.CleverTapAPI
import com.clevertap.android.sdk.pushnotification.CTPushNotificationListener
import com.clevertap.android.sdk.pushnotification.amp.CTPushAmpListener
import com.clevertap.android.sdk.pushnotification.fcm.CTFcmMessageHandler
import com.google.firebase.messaging.RemoteMessage
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Clevertap.MSG_PUSH
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys
import com.grofers.customerapp.common.models.notification.NotificationChannels
import timber.log.Timber

private const val DEFAULT_GROUP_ID = "default"
private const val DEFAULT_GROUP_NAME = "Grofers"
const val CHANNEL_ID_OTHERS = "others"

private const val IS_CLEVERTAP_REINIT_FOR_MERGED_PROFILES = "is_clevertap_reinit_for_merged_profiles"
private const val CLEVERTAP_SHARED_PREFERENCES_FILE = "WizRocket"

object ClevertapSdk {

	private val context by lazy { BlinkitApplication.getApplicationContext() }

	private val notificationHandler by lazy { PushTemplateNotificationHandler() }

	@SuppressLint("StaticFieldLeak")
	private var instance: CleverTapAPI? = null

	fun init() {
		synchronized(this) {
			CleverTapAPI.setDebugLevel(if (HostAppHelper.isLoggingEnabled()) CleverTapAPI.LogLevel.DEBUG else CleverTapAPI.LogLevel.OFF)

			val isInternationalUser =
				PreferencesManager.get(SharedPrefsKeys.IS_INTERNATIONAL_USER, "").toBooleanStrictOrNull()
			if (isInternationalUser == true) stop() else start()
		}
	}

	fun start() {
		synchronized(this) {
			if (instance != null) return

			instance = CleverTapAPI.getDefaultInstance(context)
			instance?.setOffline(false)
			CleverTapAPI.setNotificationHandler(notificationHandler)
			setGDPRCompliance(false)
		}
	}

	fun stop() {
		synchronized(this) {
			setGDPRCompliance(true)
			instance?.setOffline(true)
			CleverTapAPI.setNotificationHandler(null)
			CleverTapAPI.setInstances(null)
			instance = null
		}
	}

	fun updateToken(token: String) {
		synchronized(this) { instance?.pushFcmRegistrationId(token, true) }
	}

	fun onLogin(userAttributes: Map<String, Any?>) {
		synchronized(this) { instance?.onUserLogin(userAttributes) }
	}

	fun onUserDataUpdate(userAttributes: Map<String, Any?>) {
		synchronized(this) { instance?.pushProfile(userAttributes) }
	}

	fun pushEvent(eventName: String, userAttributes: Map<String, Any?>) {
		synchronized(this) { instance?.pushEvent(eventName, userAttributes) }
	}

	fun initNotification(channels: NotificationChannels, listener: NotificationListener) {
		instance?.ctPushNotificationListener = listener
		instance?.ctPushAmpListener = listener

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			CleverTapAPI.createNotificationChannelGroup(context, DEFAULT_GROUP_ID, DEFAULT_GROUP_NAME)
			channels.delete?.let { for (channelID in it) CleverTapAPI.deleteNotificationChannel(context, channelID) }
		}

		channels.create?.let {
			for (channelInfo in it) {
				CleverTapAPI.createNotificationChannel(
					context, channelInfo.id, channelInfo.name, channelInfo.description, channelInfo.importance, true
				)
			}
		}
	}

	fun isFromClevertap(bundle: Bundle): Boolean = CleverTapAPI.getNotificationInfo(bundle).fromCleverTap
	fun isFromClevertap(intent: Intent?): Boolean = CleverTapAPI.getNotificationInfo(intent?.extras).fromCleverTap

	fun triggerNotification(context: Context, payload: Bundle?) = CleverTapAPI.createNotification(context, payload)
	fun triggerNotification(context: Context, payload: RemoteMessage?) =
		CTFcmMessageHandler().createNotification(context, payload)

	fun getNotificationPermissionMap() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		mapOf((MSG_PUSH to instance?.isPushPermissionGranted))
	} else null

	fun onNotificationPermissionGranted() = getNotificationPermissionMap()?.let { onUserDataUpdate(it) }

	fun resetIfRequiredForMergedProfiles(context: Context): Boolean {
		try {
			if (PreferencesManager.getBoolean(IS_CLEVERTAP_REINIT_FOR_MERGED_PROFILES, false)) return false

			val clevertapPref = context.getSharedPreferences(CLEVERTAP_SHARED_PREFERENCES_FILE, Context.MODE_PRIVATE)
			val isClevertapPrefCleared = clevertapPref.edit().clear().commit()

			if (isClevertapPrefCleared) {
				Timber.i("CleverTap Preferences Cleared & ReInit Started")
				PreferencesManager.putBoolean(IS_CLEVERTAP_REINIT_FOR_MERGED_PROFILES, true)
				CleverTapAPI.setInstances(null)
			} else {
				Timber.e(Throwable("CleverTap Preferences Clear Failed"))
			}

			return isClevertapPrefCleared
		} catch (t: Throwable) {
			Timber.e(t)
			return false
		}
	}

	private fun setGDPRCompliance(isEnabled: Boolean) {
		instance?.setOptOut(isEnabled)
		instance?.enableDeviceNetworkInfoReporting(isEnabled.not())
	}

	interface NotificationListener: CTPushNotificationListener, CTPushAmpListener
}
