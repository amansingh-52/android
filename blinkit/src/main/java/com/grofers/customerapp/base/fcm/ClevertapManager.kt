package com.grofers.customerapp.base.fcm

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import com.clevertap.android.sdk.CleverTapAPI
import com.clevertap.android.sdk.pushnotification.CTPushNotificationListener
import com.clevertap.android.sdk.pushnotification.amp.CTPushAmpListener
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.models.notification.NotificationChannels
import com.grofers.customerapp.common.toHashMap
import com.grofers.customerapp.utils.RemoteConfigUtils
import timber.log.Timber

private const val NULL_MESSAGE = "CleverTap Instance is Null!"
private const val DEFAULT_GROUP_ID = "default"
private const val DEFAULT_GROUP_NAME = "Grofers"
private const val TAG = "CleverTap Module"
private const val CAMPAIGN_ID = "campaign_id"
private const val NOTIFICATION_TYPE = "notification_type"
private const val WZRK_ID = "wzrk_id"
const val CHANNEL_ID_OTHERS = "others"

object ClevertapManager : CTPushNotificationListener, CTPushAmpListener {

    // making sure context is always application context
    @SuppressLint("StaticFieldLeak")
    private var cleverTapAPI: CleverTapAPI? = null

    fun init(appContext: BlinkitApplication, remoteConfigUtils: RemoteConfigUtils) {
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
            Timber.tag(TAG).d(t, t.message)
        }
    }

    private fun notificationClicked(properties: HashMap<String, Any?>) {
        properties["event_name"] = EventConstants.Name.CLEVERTAP_NOTIFICATION_CLICKED
        InteractionAnalytics.trackClick(properties)
    }

    private fun notificationViewed(properties: HashMap<String, Any?>) {
        properties["event_name"] = EventConstants.Name.CLEVERTAP_NOTIFICATION_VIEWED
        ImpressionAnalytics.viewShown(properties)
    }

    private fun initNotificationChannels(appContext: Context, remoteConfigUtils: RemoteConfigUtils) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CleverTapAPI.createNotificationChannelGroup(appContext, DEFAULT_GROUP_ID, DEFAULT_GROUP_NAME)
            updateClevertapNotificationChannels(appContext, remoteConfigUtils.notificationChannelData)
        }
    }

    private fun disableGDPRCompliance() {
        cleverTapAPI?.setOptOut(false)
        cleverTapAPI?.enableDeviceNetworkInfoReporting(true)
    }

    fun registerPushNotification(registrationId: String) {
        cleverTapAPI?.pushFcmRegistrationId(registrationId, true)
    }

    private fun updateClevertapNotificationChannels(appContext: Context, channels: NotificationChannels) {
        channels.delete?.let {
            for (channelID in it) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    CleverTapAPI.deleteNotificationChannel(appContext, channelID)
                }
            }
        }

        channels.create?.let {
            for (channelInfo in it) {
                CleverTapAPI.createNotificationChannel(appContext, channelInfo.id, channelInfo.name, channelInfo.description, channelInfo.importance, true)
            }
        }
    }

    private fun getEventProperties(payload: HashMap<String, Any?>): HashMap<String, Any?> {
        val properties = HashMap<String, Any?>()
        properties[CAMPAIGN_ID] = payload[WZRK_ID].toString().split("_").toTypedArray()[0]
        properties[NOTIFICATION_TYPE] = EventConstants.Value.NotificationType.PUSH
        return properties
    }

    fun handleNotification(payloadBundle: Bundle?) {
        try {
            payloadBundle?.let {
                val info = CleverTapAPI.getNotificationInfo(it)
                if (info.fromCleverTap) {
                    CleverTapAPI.createNotification(BlinkitApplication.applicationContext(), it)
                    try {
                        notificationViewed(getEventProperties(it.toHashMap()))
                    } catch (t: Throwable) {
                        Timber.tag(TAG).d(t, t.message)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onPushAmpPayloadReceived(extras: Bundle?) {
        extras?.let {
            handleNotification(it)
            Timber.tag(TAG).d("onPushAmpPayloadReceived: $extras")
        }
    }
}