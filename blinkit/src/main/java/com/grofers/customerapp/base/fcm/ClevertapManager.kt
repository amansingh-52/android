package com.grofers.customerapp.base.fcm

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.google.firebase.messaging.RemoteMessage
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Clevertap.REMOTE_MESSAGE
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.fcm.BaseFcmService.Companion.CT_NOTIFICATION_TAG
import com.grofers.customerapp.common.toStringMap
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk.NotificationListener
import com.grofers.customerapp.utils.RemoteConfigUtils
import timber.log.Timber
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.pow

object ClevertapManager: NotificationListener {

	private val clevertapAnalyticsHandler by lazy { ClevertapAnalyticsHandler() }

	private lateinit var remoteConfigUtils: RemoteConfigUtils

	fun init(remoteConfigUtils: RemoteConfigUtils) {
		this.remoteConfigUtils = remoteConfigUtils

		ClevertapSdk.init()
		ClevertapSdk.initNotification(remoteConfigUtils.notificationChannelData, this)
	}

	override fun onNotificationClickedPayloadReceived(payload: HashMap<String, Any?>) {
		try {
			clevertapAnalyticsHandler.notificationClicked(payload)
		} catch (e: Throwable) {
			Timber.e(e)
		}
	}

	override fun onPushAmpPayloadReceived(extras: Bundle?) {
		extras?.let { handlePushAmpNotifications(it) }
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

		ClevertapSdk.triggerNotification(context, remoteMessage)
		clevertapAnalyticsHandler.notificationViewed(remoteMessage.data)
	}

	// To handle only pushNotifications
	private fun triggerClevertapNotification(context: Context, payload: Bundle?) {
		payload ?: return

		payload.putString(
			BaseFcmService.CT_NOTIFICATION_SMALL_ICON_COLOR, BaseFcmService.CT_NOTIFICATION_DEFAULT_SMALL_ICON_COLOR
		)

		ClevertapSdk.triggerNotification(context, payload)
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
