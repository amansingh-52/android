package com.grofers.customerapp.base.fcm

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.BitmapFactory
import android.media.RingtoneManager
import android.os.Bundle
import android.text.TextUtils
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeeplinkException
import com.grofers.customerapp.common.builderOneTimeRequest
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.models.notification.NotificationActions
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.base.deeplink.DeeplinkSourceManager
import com.grofers.customerapp.common.toHashMap
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.zimageloader.ZImageLoader

const val FCM_TAG = "FCM_SERVICE"

abstract class BaseFcmService : FirebaseMessagingService() {

    protected val context: Context? = BlinkitApplication.applicationContext()
    protected var notificationPayload: HashMap<String, String> = hashMapOf()
    protected var notificationBundle: Bundle = Bundle()

    protected fun showNotification(pendingIntent: PendingIntent, cancelIntent: PendingIntent) {
        val notificationManager =
            context?.getSystemService(NOTIFICATION_SERVICE) as? NotificationManager
        NotificationUtil.setNotificationManager(notificationManager)

        val title = notificationPayload[TITLE]
        val message = notificationPayload[MESSAGE]
        val imageUrl = notificationPayload[IMAGE_URL]
        val summeryTitle =
            if (notificationPayload[SUMMARY_TITLE].isNullOrEmpty()) title else notificationPayload[SUMMARY_TITLE]
        val summeryText =
            if (notificationPayload[SUMMARY_TEXT].isNullOrEmpty()) message else notificationPayload[SUMMARY_TEXT]
        val notificationType = notificationPayload[TYPE_ID]?.toIntOrNull() ?: 0
        val notificationChannelId = notificationPayload[CHANNEL_ID] ?: ""
        val listType = object : TypeToken<List<NotificationActions?>?>() {}.type
        val actions = Gson().fromJson<ArrayList<NotificationActions>>(
            notificationPayload[ACTIONS], listType
        )

        fun loadImageBitmap(url: String?) = try {
            ZImageLoader.loadBitmap(url)
        } catch (e: OutOfMemoryError) {
            Log.e(FCM_TAG, DeeplinkException(e.message), CommonLib.Priority.HIGH)
            null
        }

        val uploadedImageBitmap = imageUrl?.let {
            loadImageBitmap(imageUrl)
        } ?: run {
            null
        }

        context?.let { ctx ->
            when (uploadedImageBitmap) {
                null -> {
                    val mBuilder: NotificationCompat.Builder = NotificationCompat.Builder(
                        ctx,
                        notificationChannelId
                    )
                        .setLargeIcon(
                            BitmapFactory.decodeResource(
                                ctx.resources,
                                R.drawable.ic_large_notif_icon,
                            )
                        )
                        .setSmallIcon(R.drawable.app_logo)
                        .setContentTitle(title)
                        .setTicker(message)
                        .setContentIntent(pendingIntent)
                        .setDeleteIntent(cancelIntent)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                        .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
                        .setLights(ResourceUtils.getColor(R.color.grofers_green), 1000, 1000)
                        .setOnlyAlertOnce(true)
                        .setChannelId(if (TextUtils.isEmpty(notificationChannelId)) CHANNEL_ID_OTHERS else notificationChannelId)
                        .setColor(ContextCompat.getColor(ctx, R.color.GRO3))

                    if (actions != null) {
                        for (action in actions) {
                            NotificationUtil.getPendingIntentForUri(
                                notificationBundle,
                                notificationType,
                                false
                            )?.let {
                                mBuilder.addAction(R.mipmap.ic_launcher, action.text, it)
                            }
                        }
                    }
                    notificationManager?.notify(notificationType, mBuilder.build())
                }
                else -> {
                    val mBuilder: Notification =
                        NotificationCompat.Builder(ctx, notificationChannelId)
                            .setLargeIcon(
                                BitmapFactory.decodeResource(
                                    ctx.resources,
                                    R.mipmap.ic_launcher
                                )
                            )
                            .setSmallIcon(R.drawable.app_logo) //Asked to be removed by Nitesh
                            .setContentTitle(title)
                            .setTicker(message)
                            .setDeleteIntent(cancelIntent)
                            .setContentIntent(pendingIntent)
                            .setStyle(
                                NotificationCompat.BigPictureStyle()
                                    .setBigContentTitle(summeryTitle)
                                    .setSummaryText(summeryText).bigPicture(uploadedImageBitmap)
                            )
                            .setContentText(message)
                            .setAutoCancel(true)
                            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
                            .setLights(ResourceUtils.getColor(R.color.grofers_green), 1000, 1000)
                            .setOnlyAlertOnce(true)
                            .setChannelId(if (TextUtils.isEmpty(notificationChannelId)) CHANNEL_ID_OTHERS else notificationChannelId)
                            .setColor(ContextCompat.getColor(ctx, R.color.GRO3))
                            .build()
                    notificationManager?.notify(notificationType, mBuilder)
                }
            }
            DeeplinkSourceManager.notificationViewed(
                notificationType,
                notificationBundle.toHashMap()
            )
        }
    }

    override fun onNewToken(newToken: String) {
        super.onNewToken(newToken)
        Log.d(FCM_TAG, "firebase on new Token $newToken", CommonLib.Priority.HIGH)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(FCM_TAG, "fcm_test: onDestroy", CommonLib.Priority.HIGH)
    }

    companion object {
        const val TYPE_ID = "type_id"
        const val URI = "uri"
        const val SHOULD_SAVE = "should_save"
        const val TITLE = "title"
        const val MESSAGE = "message"
        const val COUPON_CODE = "coupon_code"
        const val EXPIRY_TIMESTAMP = "expiry_timestamp"
        const val LATITUDE = "lat"
        const val LONGITUDE = "lon"
        const val IMAGE_URL = "image_url"
        const val SUMMARY_TITLE = "summary_title"
        const val SUMMARY_TEXT = "summary_text"
        const val APP_VERSION = "app_version"
        const val ACTIONS = "actions"
        const val CHANNEL_ID = "channel_id"
        const val NOTIFICATION_ID = "notification_id"
        const val CT_NOTIFICATION_TITLE = "nt"
        const val CT_NOTIFICATION_BODY = "nm"
        const val CT_NOTIFICATION_DEEPLINK = "wzrk_dl"
        const val CT_NOTIFICATION_CAMPAIGN_ID = "wzrk_id"
        const val CAMPAIGN_ID = "campaign_id"

        // fetches fresh firebase token and sends update to backend server if required
        fun initFcm(context: Context?, onUserStatusChange: Boolean = false) {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String> ->
                if (!task.isSuccessful) {
                    Log.e(FCM_TAG, "getInstanceId failed", CommonLib.Priority.HIGH)
                    return@addOnCompleteListener
                }

                if(onUserStatusChange) {
                    PreferencesManager.putString(DeviceInfo.REGISTRATION_ID, "")
                }

                updateFCMToken(context, task.result.toString())
            }
        }

        fun updateFCMToken(context: Context?, regToken: String?) {
            try {
                if (regToken?.isNotEmpty() == true) {
                    Log.e(FCM_TAG, "Registration ID received : $regToken", CommonLib.Priority.HIGH)
                    val isNewRegIdStored = DeviceInfo.storeRegistrationId(regToken)
                    val isUpdatedAppVersionStored = DeviceInfo.storeAppVersion(BuildConfig.VERSION_NAME)
                    val isTokenSentToServer = DeviceInfo.getIsTokenSentToServer()

                    ClevertapManager.registerPushNotification(regToken)

                    if (isNewRegIdStored || isUpdatedAppVersionStored || !isTokenSentToServer) {
                        Log.e(FCM_TAG, "updating fcm token", CommonLib.Priority.HIGH)
                        context?.let {
                            DeviceInfo.storeIsTokenSentToServer(false)
                            WorkManager.getInstance(it).beginUniqueWork(
                                Constants.REGISTRATION_WORKER, ExistingWorkPolicy.REPLACE,
                                builderOneTimeRequest(RegistrationWorker::class.java)
                            ).enqueue()
                        }
                    } else {
                        Log.e(FCM_TAG, "token already updated", CommonLib.Priority.HIGH)
                    }

                }
            }
            catch (e:Exception) {
                Log.e(FCM_TAG, e.message, CommonLib.Priority.HIGH)
            }
        }
    }
}