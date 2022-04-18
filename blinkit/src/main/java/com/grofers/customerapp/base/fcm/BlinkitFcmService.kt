package com.grofers.customerapp.base.fcm

import android.app.PendingIntent
import android.content.Intent
import android.text.TextUtils
import com.google.firebase.messaging.RemoteMessage
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.CommonLib
import com.zomato.commons.helpers.toBundle
import timber.log.Timber

class BlinkitFcmService : BaseFcmService() {

    private val LOG_TAG: String = BlinkitFcmService::class.java.simpleName

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Timber.d("fcm_test: onMessageReceived ${remoteMessage.data}")

        notificationPayload = HashMap(remoteMessage.data)
        notificationBundle = notificationPayload.toBundle()

        when {
            NotificationUtil.isPayloadEmpty(notificationPayload) -> {
                Timber.tag(LOG_TAG).d("fcm_test: payloadEmpty")
            }
            NotificationUtil.isCleverTapPayload(notificationBundle) -> {
                ClevertapManager.handleNotification(notificationBundle)
            }
            NotificationUtil.isNotValid(notificationPayload).not() -> {
                Timber.tag(LOG_TAG).d("fcm_test: isNotValidPayload")
            }
            NotificationUtil.shouldShowNotification(notificationPayload) -> {
                showDefaultNotification(notificationPayload)
            }
            else -> { }
        }
    }

    private fun showDefaultNotification(payload: HashMap<String, String>) {
        val context = BlinkitApplication.applicationContext()

        val notificationUri = if (TextUtils.isEmpty(payload[URI])) {
            CommonLib.getDefaultUriString()
        } else {
            payload[URI]
        }

        val notificationType = payload[TYPE_ID]?.toIntOrNull() ?: 0

        val pendingIntent = NotificationUtil.getPendingIntentForUri(
            isMainAction = true,
            notificationUri = notificationUri,
            notificationType = notificationType,
            payloadBundle = payload.toBundle()
        )

        pendingIntent?.let {
            val cancelNotificationIntent = Intent(context, CancelNotificationService::class.java)
            context?.startService(cancelNotificationIntent)
            val cancelIntent = PendingIntent.getActivity(
                context,
                0,
                cancelNotificationIntent,
                NotificationUtil.getNotificationFlags
            )

            showNotification(it, cancelIntent)
        }
    }

    override fun onNewToken(newToken: String) {
        super.onNewToken(newToken)
        NotificationUtil.updateFCMToken(BlinkitApplication.applicationContext(), newToken)
    }
}