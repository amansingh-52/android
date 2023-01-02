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
import com.clevertap.android.sdk.CleverTapAPI
import com.clevertap.android.sdk.pushnotification.CTPushNotificationListener
import com.clevertap.android.sdk.pushnotification.PushConstants
import com.clevertap.android.sdk.pushnotification.amp.CTPushAmpListener
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.models.notification.NotificationChannels
import com.grofers.customerapp.common.toHashMap
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.logging.ZCrashLogger
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.pow

private const val DEFAULT_GROUP_ID = "default"
private const val DEFAULT_GROUP_NAME = "Grofers"
private const val TAG = "CleverTap Module"
private const val CAMPAIGN_ID = "campaign_id"
private const val NOTIFICATION_TYPE = "notification_type"
private const val WZRK_ID = "wzrk_id"
const val CHANNEL_ID_OTHERS = "others"

// TODO: Remove this after notif defer testing is done
private const val NOTIF_DEFER_ENABLED_MSG = "NOTIF_DEFER_ENABLED"
private const val NOTIF_DEFER_DISABLED_MSG = "NOTIF_DEFER_DISABLED"

object ClevertapManager : CTPushNotificationListener, CTPushAmpListener {

    // making sure context is always application context
    @SuppressLint("StaticFieldLeak")
    private var cleverTapAPI: CleverTapAPI? = null

    private lateinit var remoteConfigUtils: RemoteConfigUtils

    fun init(appContext: BlinkitApplication, remoteConfigUtils: RemoteConfigUtils) {
        this.remoteConfigUtils = remoteConfigUtils
        CleverTapAPI.enableXiaomiPushOn(PushConstants.XIAOMI_MIUI_DEVICES)
        cleverTapAPI = CleverTapAPI.getDefaultInstance(appContext.applicationContext)
        cleverTapAPI?.ctPushNotificationListener = this
        CleverTapAPI.setDebugLevel(if (BuildConfig.DEBUG) CleverTapAPI.LogLevel.DEBUG else CleverTapAPI.LogLevel.OFF)
        initNotificationChannels(appContext.applicationContext, remoteConfigUtils)
        disableGDPRCompliance()
        cleverTapAPI?.ctPushAmpListener = this
    }

    override fun onNotificationClickedPayloadReceived(payload: HashMap<String, Any?>) {
        try {
            notificationClicked(getEventProperties(payload))
        } catch (t: Throwable) {
            Log.e(TAG, t.message, CommonLib.Priority.MEDIUM)
        }
    }

    private fun notificationClicked(properties: HashMap<String, Any?>) {
        properties[Constants.EVENT_NAME] = EventConstants.Name.CLEVERTAP_NOTIFICATION_CLICKED
        InteractionAnalytics.trackClick(properties)
    }

    private fun initNotificationChannels(
        appContext: Context,
        remoteConfigUtils: RemoteConfigUtils
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CleverTapAPI.createNotificationChannelGroup(
                appContext,
                DEFAULT_GROUP_ID,
                DEFAULT_GROUP_NAME
            )
            updateClevertapNotificationChannels(
                appContext,
                remoteConfigUtils.notificationChannelData
            )
        }
    }

    private fun disableGDPRCompliance() {
        cleverTapAPI?.setOptOut(false)
        cleverTapAPI?.enableDeviceNetworkInfoReporting(true)
    }

    fun registerPushNotification(registrationId: String) {
        cleverTapAPI?.pushFcmRegistrationId(registrationId, true)
    }

    private fun updateClevertapNotificationChannels(
        appContext: Context,
        channels: NotificationChannels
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
                    appContext,
                    channelInfo.id,
                    channelInfo.name,
                    channelInfo.description,
                    channelInfo.importance,
                    true
                )
            }
        }
    }

    // Slowly increasing time function up to 5 mins with an interval of 30 secs
    private fun getDelayIntervalForPNs(): Long {
        return ceil((0..1000).random().toDouble().pow(1/3.toDouble())).toInt() * 30L
    }

    fun handleNotification(payloadBundle: Bundle?) {
        try {
            if(payloadBundle == null) {
                Log.e(TAG, "Payload bundle is null", CommonLib.Priority.MEDIUM)
                return
            }

            when {
                NotificationUtil.ignoreCTPayload(payloadBundle) -> {
                    Log.e(TAG, "Ignore payload: $payloadBundle", CommonLib.Priority.HIGH)
                }
                else -> {
                    payloadBundle.putString(
                        BaseFcmService.CT_NOTIFICATION_DEEPLINK,
                        NotificationUtil.getUpdatedDeeplink(payloadBundle.toHashMap())
                    )
                    if (remoteConfigUtils.isNotificationDeferEnabled) {
//                    TODO: Remove this once testing is done
                        val delayForPNs = getDelayIntervalForPNs()
                        ZCrashLogger.logAndPrintException(NotifDeferLogException(
                            "$NOTIF_DEFER_ENABLED_MSG - $delayForPNs"
                        ))
                        BlinkitApplication.applicationContext()?.let {
                            val data = Data.Builder()
                            data.putAll(payloadBundle.toHashMap())

                            val notificationDeferWork =
                                OneTimeWorkRequest.Builder(NotificationDeferWorker::class.java)
                                    .setInitialDelay(delayForPNs, TimeUnit.SECONDS)
                                    .setInputData(data.build())
                                    .build()
                            WorkManager.getInstance(it).enqueue(notificationDeferWork)
                        }
                    } else {
//                    TODO: Remove this once testing is done
                        ZCrashLogger.logAndPrintException(NotifDeferLogException(
                            NOTIF_DEFER_DISABLED_MSG
                        ))
                        CleverTapAPI.createNotification(
                            BlinkitApplication.applicationContext(),
                            payloadBundle
                        )
                        notificationViewed(getEventProperties(payloadBundle.toHashMap()))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "handleNotification: $payloadBundle", CommonLib.Priority.MEDIUM)
        }
    }

    override fun onPushAmpPayloadReceived(extras: Bundle?) {
        extras?.let {
            handleNotification(it)
            Log.e(TAG, "onPushAmpPayloadReceived: $extras", CommonLib.Priority.HIGH)
        }
    }
}

private fun getEventProperties(payload: HashMap<String, Any?>): HashMap<String, Any?> {
    val properties = HashMap<String, Any?>()
    properties[CAMPAIGN_ID] = payload[WZRK_ID].toString().split("_").toTypedArray()[0]
    properties[NOTIFICATION_TYPE] = EventConstants.Value.NotificationType.PUSH
    return properties
}

private fun notificationViewed(properties: HashMap<String, Any?>) {
    properties[Constants.EVENT_NAME] = EventConstants.Name.CLEVERTAP_NOTIFICATION_VIEWED
    ImpressionAnalytics.viewShown(properties)
}

class NotificationDeferWorker constructor(
    private val ctx: Context,
    params: WorkerParameters,
): CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val payloadBundle = Bundle()
        inputData.keyValueMap.forEach { entry ->
            (entry.value as? String)?.let {
                payloadBundle.putString(entry.key, it)
            } ?: kotlin.run {
                Log.e(
                    "NOTIF_PROP_DROPPED",
                    "The value was not string for the key - " + entry.key,
                    CommonLib.Priority.VERY_HIGH
                )
            }
        }
        CleverTapAPI.createNotification(
            ctx,
            payloadBundle
        )
        notificationViewed(getEventProperties(payloadBundle.toHashMap()))
        return Result.success()
    }
}

// TODO: Remove this after notif defer testing is done
class NotifDeferLogException(override val message: String) : Exception(message)
