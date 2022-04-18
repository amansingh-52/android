package com.grofers.customerapp.base.fcm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.core.app.TaskStackBuilder
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.builderOneTimeRequest
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.quickdelivery.common.deeplink.PageConstant
import com.zomato.commons.helpers.toBundle
import timber.log.Timber

object NotificationUtil {

    private var mNotificationManager: NotificationManager? = null

    fun isNotValid(notificationPayload: HashMap<String, String>): Boolean {
        val isExpired = (notificationPayload[BaseFcmService.EXPIRY_TIMESTAMP]?.substring(0, 10)
            ?.toLongOrNull() ?: 0L) < System.currentTimeMillis() / 1000

        return when {
            notificationPayload.containsKey(BaseFcmService.TYPE_ID) -> true
            notificationPayload[BaseFcmService.TITLE].isNullOrEmpty() || notificationPayload[BaseFcmService.MESSAGE].isNullOrEmpty() -> true
            isExpired -> true
            else -> false
        }
    }

    fun isPayloadEmpty(notificationPayload: HashMap<String,String>) : Boolean {
        return notificationPayload.isNullOrEmpty()
    }

    fun isCleverTapPayload(notificationBundle: Bundle) : Boolean {
        return CleverTapAPI.getNotificationInfo(notificationBundle).fromCleverTap
    }

    fun shouldShowNotification(notificationPayload: HashMap<String, String>) : Boolean {
        return when(notificationPayload[BaseFcmService.TYPE_ID]?.toIntOrNull()) {
            CommonLib.NotificationEntry.NOTIFICATION_APP_UPDATE -> {
                return checkCaseAppUpdate(notificationPayload.toBundle())
            }
            CommonLib.NotificationEntry.NOTIFICATION_CANCEL_NOTIFICATION -> {
                return checkCaseCancel(notificationPayload)
            }
            CommonLib.NotificationEntry.NOTIFICATION_PENDING_CHECKOUT -> {
                return checkCaseCancel(notificationPayload)
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_OFFER -> {
                return checkCaseCancel(notificationPayload)
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_MESSAGE -> {
                return checkCaseCancel(notificationPayload)
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_DELIVERY -> {
                return checkCaseCancel(notificationPayload)
            }
            else -> true
        }
    }

    fun shouldSave(data: Bundle): Boolean {
        return try {
            data.getString(BaseFcmService.SHOULD_SAVE).toBoolean()
        } catch (exception: Exception) {
            false
        }
    }

    fun getPendingIntentForUri(
        notificationUri: String?,
        payloadBundle: Bundle,
        notificationType: Int,
        isMainAction: Boolean
    ): PendingIntent? {
        val context = BlinkitApplication.applicationContext()
        var intentToOpen: Intent? = dummyIntent()

        if (intentToOpen == null) {
            intentToOpen = if (isMainAction) dummyIntent() else return null
        }

        intentToOpen.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        intentToOpen.putExtra(CommonLib.BundleConstants.FROM_NOTIFICATION, true)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_BUNDLE, payloadBundle)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_TYPE_ID, notificationType)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_ACTION_MAIN, isMainAction)
        intentToOpen.putExtra(CommonLib.Firebase.TAG_SOURCE, CommonLib.Firebase.SOURCE_NOTIFICATION)

        return context?.let {
            if (Uri.parse(notificationUri).host == PageConstant.HOME) {
                PendingIntent.getActivity(context, 0, intentToOpen, getNotificationFlags)
            } else {
                val stackBuilder = TaskStackBuilder.create(context)
                stackBuilder.addNextIntentWithParentStack(intentToOpen)
                stackBuilder.getPendingIntent(0, PendingIntent.FLAG_CANCEL_CURRENT)
            }
        }
    }

    val getNotificationFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }

    fun setNotificationManager(notificationManager: NotificationManager?) {
        mNotificationManager = notificationManager
    }

    fun updateFCMToken(context: Context?, regToken: String?) {
        if(regToken?.isNotEmpty() == true) {
            Timber.d("Registration ID received from Firebase : $regToken")

            if (context != null && DeviceInfo.storeRegistrationId(regToken)) {
                PreferencesManager.remove(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER)
                WorkManager.getInstance(context).beginUniqueWork(
                    Constants.REGISTRATION_WORKER, ExistingWorkPolicy.REPLACE,
                    builderOneTimeRequest(RegistrationWorker::class.java)
                ).enqueue()
            }
            ClevertapManager.registerPushNotification(regToken)
        }
    }

    private fun dummyIntent() : Intent {
        return Intent(BlinkitApplication.applicationContext(), HomeActivity::class.java)
    }

    private fun checkCaseAppUpdate(data: Bundle): Boolean {
        val appVersion = data.getString(BaseFcmService.APP_VERSION)?.toLong()
        return appVersion ?: 0L > CommonLib.APP_VERSION_NAME.toLongOrNull() ?: 0L
    }

    private fun checkCaseCancel(payload: HashMap<String, String>): Boolean {
        val notificationType = payload[BaseFcmService.TYPE_ID]?.toIntOrNull()
        val mNotificationManager =
            BlinkitApplication.applicationContext()?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mNotificationManager.cancel(notificationType ?: 0)
        if (shouldSave(payload.toBundle())) {
            val notificationId = payload[BaseFcmService.NOTIFICATION_ID]
            val where = "$notificationId=?"
            val selectionArgs = arrayOf(notificationId)
            //BlinkitApplication.applicationContext()?.contentResolver?.delete(CommonLib.NotificationEntry.CONTENT_URI, where, selectionArgs)
        }
        return false
    }
}