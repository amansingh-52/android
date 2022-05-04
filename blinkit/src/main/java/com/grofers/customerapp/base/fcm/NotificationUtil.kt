package com.grofers.customerapp.base.fcm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.clevertap.android.sdk.CleverTapAPI
import com.google.gson.Gson
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.DEEPLINK_URI
import com.grofers.customerapp.common.builderOneTimeRequest
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.models.notification.DiscountCoupon
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.quickdelivery.QuickDeliveryLib
import com.zomato.chatsdk.activities.ChatSDKDeepLinkRouter
import com.zomato.commons.helpers.toBundle
import java.util.*

object NotificationUtil {

    private var mNotificationManager: NotificationManager? = null
    private const val GCM_TITLE = "gcm_title"
    private const val GCM_ALERT = "gcm_alert"

    fun isNotValidPayload(notificationPayload: HashMap<String, String>): Boolean {
        val isExpired = (notificationPayload[BaseFcmService.EXPIRY_TIMESTAMP]?.substring(0, 10)
            ?.toLongOrNull() ?: 0L) < System.currentTimeMillis() / 1000

        return when {
            notificationPayload.containsKey(BaseFcmService.TYPE_ID).not() -> {
                Log.d(FCM_TAG, "fcm: type id is empty/null", CommonLib.Priority.HIGH)
                true
            }
            notificationPayload[BaseFcmService.TITLE].isNullOrEmpty() || notificationPayload[BaseFcmService.MESSAGE].isNullOrEmpty() -> {
                Log.d(FCM_TAG, "fcm: title or message is nullOrEmpty", CommonLib.Priority.HIGH)
                true
            }
            isExpired -> {
                Log.d(FCM_TAG, "fcm: exceeds expiry timestamp", CommonLib.Priority.HIGH)
                true
            }
            else -> false
        }
    }

    fun isPayloadEmpty(notificationPayload: HashMap<String, String>): Boolean {
        return notificationPayload.isNullOrEmpty()
    }

    fun isCleverTapPayload(notificationBundle: Bundle): Boolean {
        return CleverTapAPI.getNotificationInfo(notificationBundle).fromCleverTap
    }

    fun shouldShowNotification(
        notificationPayload: HashMap<String, String>,
        shouldSave: Boolean = false
    ): Boolean {
        return when (notificationPayload[BaseFcmService.TYPE_ID]?.toIntOrNull()) {
            CommonLib.NotificationEntry.NOTIFICATION_APP_UPDATE -> {
                return checkCaseAppUpdate(notificationPayload.toBundle())
            }
            CommonLib.NotificationEntry.NOTIFICATION_CANCEL_NOTIFICATION -> {
                return checkCaseCancel(notificationPayload)
            }
            CommonLib.NotificationEntry.NOTIFICATION_PENDING_CHECKOUT -> {
                return checkCasePendingCheckout()
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_OFFER -> {
                return populateCaseOffer(
                    notificationPayload.toBundle(),
                    notificationPayload[BaseFcmService.NOTIFICATION_ID],
                    shouldSave
                )
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_MESSAGE -> {
                return populateCaseOffer(
                    notificationPayload.toBundle(),
                    notificationPayload[BaseFcmService.NOTIFICATION_ID],
                    shouldSave
                )
            }
            CommonLib.NotificationEntry.NOTIFICATION_TYPE_DELIVERY -> {
                return true
            }
            else -> true
        }
    }

    fun isZomatoChatNotification(notificationPayload: HashMap<String,String>): Boolean {
        val deeplink = notificationPayload[DEEPLINK_URI]
        return if (!deeplink.isNullOrBlank()) {
            val deeplinkUri = Uri.parse(deeplink)
            deeplinkUri != null && ChatSDKDeepLinkRouter.CHAT_DEEPLINK_HOST == deeplinkUri.host
        } else {
            return false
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
        payloadBundle: Bundle,
        notificationType: Int,
        isMainAction: Boolean
    ): PendingIntent? {
        val context = BlinkitApplication.applicationContext()
        val intentToOpen: Intent = launchIntent(payloadBundle.getString(DEEPLINK_URI))

        intentToOpen.flags = (Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        intentToOpen.putExtra(CommonLib.BundleConstants.FROM_NOTIFICATION, true)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_BUNDLE, payloadBundle)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_TYPE_ID, notificationType)
        intentToOpen.putExtra(CommonLib.BundleConstants.NOTIFICATION_ACTION_MAIN, isMainAction)
        intentToOpen.putExtra(CommonLib.Firebase.TAG_SOURCE, CommonLib.Firebase.SOURCE_NOTIFICATION)
        intentToOpen.putExtra(
            DEEPLINK_URI,
            payloadBundle.getString(DEEPLINK_URI)
        )

        return context?.let {
            PendingIntent.getActivity(context, 0, intentToOpen, getNotificationFlag)
        }
    }

    val getNotificationFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }

    fun setNotificationManager(notificationManager: NotificationManager?) {
        mNotificationManager = notificationManager
    }

    fun updateFCMToken(context: Context?, regToken: String?) {
        if (regToken?.isNotEmpty() == true) {
            Log.d(FCM_TAG,"Registration ID received from Firebase : $regToken", CommonLib.Priority.HIGH)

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

    private fun launchIntent(deeplink: String?): Intent {
        return Intent(Intent.ACTION_VIEW, Uri.parse(deeplink)).apply {
            setPackage(BuildConfig.APPLICATION_ID)
        }
    }

    private fun checkCaseAppUpdate(data: Bundle): Boolean {
        val appVersion = data.getString(BaseFcmService.APP_VERSION)?.toLong()
        return appVersion ?: 0L > CommonLib.APP_VERSION_NAME.toLongOrNull() ?: 0L
    }

    private fun checkCaseCancel(payload: HashMap<String, String>): Boolean {
        val notificationType = payload[BaseFcmService.TYPE_ID]?.toIntOrNull()
        val mNotificationManager =
            BlinkitApplication.applicationContext()
                ?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mNotificationManager.cancel(notificationType ?: 0)
        if (shouldSave(payload.toBundle())) {
            val notificationId = payload[BaseFcmService.NOTIFICATION_ID]
            val where = "$notificationId=?"
            val selectionArgs = arrayOf(notificationId)
            //BlinkitApplication.applicationContext()?.contentResolver?.delete(CommonLib.NotificationEntry.CONTENT_URI, where, selectionArgs)
        }
        return false
    }

    private fun checkCasePendingCheckout(): Boolean {
        return QuickDeliveryLib.cartDBManager.getCartItemsLiveData().value?.size ?: 0 > 0
    }

    private fun populateCaseOffer(
        data: Bundle,
        notificationId: String?,
        shouldSave: Boolean
    ): Boolean {
        if (shouldSave(data) && shouldSave) {
            val discountCoupon = DiscountCoupon()
            discountCoupon.imageUrl = data.getString(BaseFcmService.IMAGE_URL)
            discountCoupon.couponCode = getCouponCode(data.getString(BaseFcmService.URI))
            discountCoupon.uri = data.getString(BaseFcmService.URI)

            val values = ContentValues()
            values.put(
                CommonLib.NotificationEntry.NOTIFICATION_TITLE,
                if (data.getString(GCM_TITLE) == null) data.getString(BaseFcmService.TITLE) else data.getString(
                    GCM_TITLE
                )
            )
            values.put(CommonLib.NotificationEntry.NOTIFICATION_TEXT, getSummaryText(data))
            values.put(
                CommonLib.NotificationEntry.EXPIRY_TIMESTAMP,
                data.getString(BaseFcmService.EXPIRY_TIMESTAMP)!!
                    .substring(0, 10).toLong()
            )
            values.put(
                CommonLib.NotificationEntry.TYPE,
                CommonLib.NotificationEntry.NOTIFICATION_TYPE_OFFER
            )
            values.put(CommonLib.NotificationEntry.DATA, Gson().toJson(discountCoupon))
            values.put(CommonLib.NotificationEntry.NOTIFICATION_ID, notificationId)
            values.put(
                CommonLib.NotificationEntry.OFFER_TIMESTAMP,
                System.currentTimeMillis() / 1000
            )
            values.put(CommonLib.NotificationEntry.SORT_GROUP, 0)
            values.put(
                CommonLib.NotificationEntry.IS_LOCATION_SPECIFIC,
                if (data.getString(CommonLib.NotificationEntry.IS_LOCATION_SPECIFIC)?.toLowerCase(
                        Locale.getDefault()
                    ) == "true"
                ) CommonLib.NotificationEntry.LOCATION_SPECIFIC else CommonLib.NotificationEntry.NOT_LOCATION_SPECIFIC
            )
        }
        return true
    }

    private fun getCouponCode(notificationUri: String?): String? {
        try {
            val uri = Uri.parse(notificationUri)
            if (uri?.getQueryParameter(BaseFcmService.COUPON_CODE) != null) {
                return uri.getQueryParameter(BaseFcmService.COUPON_CODE)
            }
        } catch (e: java.lang.Exception) {
        }
        return null
    }

    private fun getSummaryText(data: Bundle): String? {
        return if (TextUtils.isEmpty(data.getString(BaseFcmService.SUMMARY_TEXT))) if (data.getString(
                GCM_ALERT
            ) == null
        ) data.getString(BaseFcmService.MESSAGE) else data.getString(GCM_ALERT) else data.getString(
            BaseFcmService.SUMMARY_TEXT
        )
    }
}