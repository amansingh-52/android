package com.grofers.customerapp.base.fcm

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.clevertap.android.pushtemplates.PushTemplateNotificationHandler
import com.clevertap.android.sdk.CleverTapAPI
import com.clevertap.android.sdk.interfaces.NotificationHandler
import com.clevertap.android.sdk.pushnotification.CTPushNotificationListener
import com.clevertap.android.sdk.pushnotification.amp.CTPushAmpListener
import com.clevertap.android.sdk.pushnotification.fcm.CTFcmMessageHandler
import com.google.firebase.messaging.RemoteMessage
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Clevertap.MSG_PUSH
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Clevertap.REMOTE_MESSAGE
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.fcm.BaseFcmService.Companion.CT_NOTIFICATION_TAG
import com.grofers.customerapp.common.models.notification.NotificationChannels
import com.grofers.customerapp.common.toStringMap
import com.grofers.customerapp.utils.RemoteConfigUtils
import timber.log.Timber
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.pow

private const val DEFAULT_GROUP_ID = "default"
private const val DEFAULT_GROUP_NAME = "Grofers"
const val CHANNEL_ID_OTHERS = "others"

private const val IS_CLEVERTAP_REINIT_FOR_MERGED_PROFILES = "is_clevertap_reinit_for_merged_profiles"
private const val CLEVERTAP_SHARED_PREFERENCES_FILE = "WizRocket"

object ClevertapManager: CTPushNotificationListener, CTPushAmpListener {

	// making sure context is always application context
	@SuppressLint("StaticFieldLeak")
	private var cleverTapAPI: CleverTapAPI? = null

	private val clevertapAnalyticsHandler by lazy { ClevertapAnalyticsHandler() }
	private lateinit var remoteConfigUtils: RemoteConfigUtils

	fun init(appContext: BlinkitApplication, remoteConfigUtils: RemoteConfigUtils) {
		this.remoteConfigUtils = remoteConfigUtils
		cleverTapAPI = CleverTapAPI.getDefaultInstance(appContext.applicationContext)
		cleverTapAPI?.ctPushNotificationListener = this
		CleverTapAPI.setDebugLevel(if (HostAppHelper.isLoggingEnabled()) CleverTapAPI.LogLevel.DEBUG else CleverTapAPI.LogLevel.OFF)
		initNotificationChannels(appContext.applicationContext, remoteConfigUtils)
		disableGDPRCompliance()
		cleverTapAPI?.ctPushAmpListener = this

		(PushTemplateNotificationHandler() as? NotificationHandler)?.let { CleverTapAPI.setNotificationHandler(it) }
	}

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

	override fun onNotificationClickedPayloadReceived(payload: HashMap<String, Any?>) {
		try {
			clevertapAnalyticsHandler.notificationClicked(payload)
		} catch (e: Throwable) {
			Timber.e(e)
		}
	}

	override fun onPushAmpPayloadReceived(extras: Bundle?) {
		extras?.let {
			handlePushAmpNotifications(it)
		}
	}

	fun registerPushNotification(registrationId: String) {
		cleverTapAPI?.pushFcmRegistrationId(registrationId, true)
	}

	fun getUserNotificationPermissionMap() =
		mutableMapOf<String, Any?>(MSG_PUSH to cleverTapAPI?.isPushPermissionGranted).takeIf {
			(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
		}

	fun setNotificationPermissionGrantedStatus() {
		getUserNotificationPermissionMap()?.let {
			cleverTapAPI?.pushProfile(it)
		}
	}

	fun checkAndHandleNotification(remotePayload: RemoteMessage? = null, payload: Map<String, String>? = null) {
		val remotePayloadMap = payload?.toMutableMap() ?: remotePayload?.data?.toMutableMap() ?: mutableMapOf()
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
			handleNotification(remotePayloadMap = remotePayloadMap)
		} else {
			handleNotification(remotePayload, remotePayloadMap)
		}
	}

	private fun handleNotification(remotePayload: RemoteMessage? = null, remotePayloadMap: MutableMap<String, String>) {
		try {
			if (remotePayloadMap.isEmpty()) {
				Timber.e(Throwable("CT payload is empty"))
				return
			}

			when {
				NotificationUtil.ignoreCTPayload(remotePayloadMap) -> {
					Timber.e(Throwable("Ignore CT payload: $remotePayloadMap"))
				}
				else -> {
					remotePayloadMap[BaseFcmService.CT_NOTIFICATION_DEEPLINK] =
						NotificationUtil.getUpdatedDeeplink(remotePayloadMap)

					var isNotificationEnqueued = false
					if (remoteConfigUtils.isNotificationDeferEnabled) {
						isNotificationEnqueued = enqueueNotifications(remotePayload, remotePayloadMap.toMap())
					}
					if (isNotificationEnqueued.not()) {
						triggerClevertapNotification(BlinkitApplication.getApplicationContext(), remotePayload)
					}
				}
			}
		} catch (e: Exception) {
			Timber.e(Throwable("handleNotification: $remotePayloadMap", e))
		}
	}

	private fun initNotificationChannels(
		appContext: Context, remoteConfigUtils: RemoteConfigUtils
	) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			CleverTapAPI.createNotificationChannelGroup(
				appContext, DEFAULT_GROUP_ID, DEFAULT_GROUP_NAME
			)
			updateClevertapNotificationChannels(
				appContext, remoteConfigUtils.notificationChannelData
			)
		}
	}

	private fun disableGDPRCompliance() {
		cleverTapAPI?.setOptOut(false)
		cleverTapAPI?.enableDeviceNetworkInfoReporting(true)
	}

	private fun updateClevertapNotificationChannels(
		appContext: Context, channels: NotificationChannels
	) {
		channels.delete?.let {
			for (channelID in it) {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
					CleverTapAPI.deleteNotificationChannel(appContext, channelID)
				}
			}
		}

		channels.create?.let {
			for (channelInfo in it) {
				CleverTapAPI.createNotificationChannel(
					appContext, channelInfo.id, channelInfo.name, channelInfo.description, channelInfo.importance, true
				)
			}
		}
	}

	private fun handlePushAmpNotifications(payload: Bundle?) {
		try {
			payload?.toStringMap()?.toMutableMap()?.let {
				it[CT_NOTIFICATION_TAG] = CT_NOTIFICATION_TAG
				checkAndHandleNotification(payload = it)
			}
		} catch (e: Exception) {
			Timber.e(Throwable("handlePushAmpNotifications: $payload", e))
		}
	}

	private fun enqueueNotifications(
		remoteMessage: RemoteMessage? = null, remotePayloadMap: Map<String, String>
	): Boolean = try {
		val delayForPNs = getDelayIntervalForPNs()
		val data = Data.Builder()

		CommonUtils.serializeToString(remoteMessage)?.also { serializedPayload ->
			data.putString(REMOTE_MESSAGE, serializedPayload)
		} ?: run {
			data.putAll(remotePayloadMap.toMap())
		}

		val notificationDeferWork = OneTimeWorkRequest
			.Builder(NotificationDeferWorker::class.java)
			.setInitialDelay(delayForPNs, TimeUnit.SECONDS)
			.setInputData(data.build())
			.build()
		WorkManager.getInstance(BlinkitApplication.getApplicationContext()).enqueue(notificationDeferWork)
		true
	} catch (t: Throwable) {
		Timber.e(t)
		false
	}

	// To handle both pushTemplates and pushNotifications
	private fun triggerClevertapNotification(context: Context, remoteMessage: RemoteMessage?) {
		remoteMessage ?: return

		remoteMessage.data[BaseFcmService.CT_NOTIFICATION_SMALL_ICON_COLOR] =
			BaseFcmService.CT_NOTIFICATION_DEFAULT_SMALL_ICON_COLOR

		CTFcmMessageHandler().createNotification(context, remoteMessage)
		clevertapAnalyticsHandler.notificationViewed(remoteMessage.data)
	}

	// To handle only pushNotifications
	private fun triggerClevertapNotification(context: Context, payload: Bundle?) {
		payload ?: return

		payload.putString(
			BaseFcmService.CT_NOTIFICATION_SMALL_ICON_COLOR, BaseFcmService.CT_NOTIFICATION_DEFAULT_SMALL_ICON_COLOR
		)

		CleverTapAPI.createNotification(context, payload)
		clevertapAnalyticsHandler.notificationViewed(payload.toStringMap())
	}

	// Slowly increasing time function up to 5 mins with an interval of 30 secs
	private fun getDelayIntervalForPNs(): Long {
		return ceil((0..1000).random().toDouble().pow(1 / 3.toDouble())).toInt() * 30L
	}

	class NotificationDeferWorker constructor(
		private val ctx: Context,
		params: WorkerParameters,
	): CoroutineWorker(ctx, params) {

		override suspend fun doWork(): Result {
			CommonUtils.convertStringToObject<RemoteMessage>(inputData.getString(REMOTE_MESSAGE))?.also {
				triggerClevertapNotification(ctx, it)
			} ?: run {
				val payloadBundle = Bundle()
				inputData.keyValueMap.forEach { entry ->
					if (entry.key != REMOTE_MESSAGE) {
						(entry.value as? String)?.let {
							payloadBundle.putString(entry.key, it)
						} ?: kotlin.run {
							Timber.e(Throwable("The value was not string for the key - " + entry.key))
						}
					}
				}
				triggerClevertapNotification(ctx, payloadBundle)
			}

			return Result.success()
		}
	}
}
