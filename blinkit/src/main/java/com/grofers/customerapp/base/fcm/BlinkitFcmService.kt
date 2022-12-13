package com.grofers.customerapp.base.fcm

import android.app.PendingIntent
import android.content.Intent
import androidx.core.content.ContextCompat
import com.appsflyer.AppsFlyerLib
import com.google.firebase.messaging.RemoteMessage
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.DEEPLINK
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.zomato.chatsdk.notification.ChatSdkNotificationUtil
import com.zomato.commons.helpers.toBundle

class BlinkitFcmService : BaseFcmService() {
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        notificationPayload = HashMap(remoteMessage.data)
        notificationBundle = notificationPayload.toBundle()

        when {
            NotificationUtil.isPayloadEmpty(notificationPayload) -> {
                Log.e(FCM_TAG, "fcm: isPayloadEmpty", CommonLib.Priority.HIGH)
            }
            NotificationUtil.isAppsflyerPayload(notificationBundle) -> {
                Log.e(
                    FCM_TAG,
                    "fcm: isAppsflyerPayload $notificationBundle",
                    CommonLib.Priority.HIGH
                )
            }
            NotificationUtil.isCleverTapPayload(notificationBundle) -> {
                Log.e(
                    FCM_TAG,
                    "fcm: isCleverTapPayload $notificationBundle",
                    CommonLib.Priority.HIGH
                )
                ClevertapManager.handleNotification(notificationBundle)
            }
            NotificationUtil.isZomatoChatNotification(notificationPayload) -> {
                Log.e(
                    FCM_TAG,
                    "fcm: isZomatoChatNotification $notificationBundle",
                    CommonLib.Priority.HIGH
                )
                showZomatoChatNotification(notificationPayload)
            }
            NotificationUtil.isNotValidPayload(notificationPayload) -> {
                Log.e(
                    FCM_TAG,
                    "fcm: isNotValidPayload $notificationBundle",
                    CommonLib.Priority.HIGH
                )
            }
            NotificationUtil.shouldShowNotification(notificationPayload) -> {
                Log.e(
                    FCM_TAG,
                    "fcm: shouldShowNotification $notificationBundle",
                    CommonLib.Priority.HIGH
                )
                showDefaultNotification(notificationPayload)
            }
            else -> {
            }
        }
    }

    private fun showZomatoChatNotification(notificationPayload: HashMap<String, String>) {
        try {
            val deeplink = notificationPayload[CommonLib.BundleConstants.DEEPLINK_URI]
            deeplink?.let {
                notificationPayload[DEEPLINK] = it
                val intent = Intent(applicationContext, CustomerSupportActivity::class.java)
                intent.putExtra(CommonLib.BundleConstants.DEEPLINK_URI, deeplink)
                ChatSdkNotificationUtil.generateNotification(
                    notificationPayload,
                    intent,
                    R.drawable.app_logo,
                    R.drawable.ic_large_notif_icon,
                    ContextCompat.getColor(
                        applicationContext, getAccentColorRes()
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(FCM_TAG, "ZomatoChatNotification ${e.message}", CommonLib.Priority.HIGH)
        }
    }

    private fun getAccentColorRes(): Int {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
            return R.color.GRO3
        }
        return R.color.sushi_grey_700
    }

    private fun showDefaultNotification(payload: HashMap<String, String>) {
        val context = BlinkitApplication.applicationContext()

        val notificationTypeId = payload[TYPE_ID]?.toIntOrNull() ?: 0

        val pendingIntent = NotificationUtil.getPendingIntentForUri(
            payloadBundle = payload.toBundle(),
            notificationTypeId = notificationTypeId,
            isMainAction = true
        )

        pendingIntent?.let {
            val cancelNotificationIntent = Intent(context, CancelNotificationService::class.java)
            context?.startService(cancelNotificationIntent)
            val cancelIntent = PendingIntent.getActivity(
                context,
                0,
                cancelNotificationIntent,
                NotificationUtil.getNotificationFlag
            )
            showNotification(it, cancelIntent)
        }
    }

    override fun onNewToken(newToken: String) {
        super.onNewToken(newToken)
        updateFCMToken(context, newToken)
        AppsFlyerLib.getInstance().updateServerUninstallToken(applicationContext, newToken);
    }
}