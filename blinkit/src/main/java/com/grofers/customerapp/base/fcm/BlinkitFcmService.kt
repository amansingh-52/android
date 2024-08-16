package com.grofers.customerapp.base.fcm

import android.app.PendingIntent
import android.content.Intent
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.RemoteMessage
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.DEEPLINK
import com.grofers.customerapp.common.models.appIcons.getAppIconPayload
import com.grofers.customerapp.libraries.appsflyer.AppsflyerSdk
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.utils.AppIconUtil
import com.zomato.chatsdk.notification.ChatSdkNotificationUtil
import com.zomato.commons.helpers.toBundle
import timber.log.Timber

class BlinkitFcmService: BaseFcmService() {

	override fun onMessageReceived(remoteMessage: RemoteMessage) {
		super.onMessageReceived(remoteMessage)

		payloadMap = HashMap(remoteMessage.data)
		payloadBundle = payloadMap.toBundle()

		Timber.tag(FCM_TAG).i("$payloadMap")

		when {
			NotificationUtil.isPayloadEmpty(payloadMap) -> {
				Timber.tag(FCM_TAG).e(Throwable("isPayloadEmpty"))
			}
			AppsflyerSdk.isFromAppsflyer(payloadBundle) -> {
				Timber.tag(FCM_TAG).i("isAppsflyerPayload $payloadBundle")
			}
			NotificationUtil.isAppIconChangePayload(payloadMap) -> {
				Timber.tag(FCM_TAG).i("isAppIconChangePayload $payloadBundle")
				AppIconUtil.saveAndUpdateAppIcon(getAppIconPayload(payloadMap), this)
			}
			ClevertapSdk.isFromClevertap(payloadBundle) -> {
				Timber.tag(FCM_TAG).i("isCleverTapPayload $payloadBundle")
				ClevertapManager.checkAndHandleNotification(remotePayload = remoteMessage)
			}
			NotificationUtil.isZomatoChatNotification(payloadMap) -> {
				Timber.tag(FCM_TAG).i("isZomatoChatNotification $payloadBundle")
				showZomatoChatNotification(payloadMap)
			}
			NotificationUtil.isNotValidPayload(payloadMap) -> {
				Timber.tag(FCM_TAG).e(Throwable("isNotValidPayload $payloadBundle"))
			}
			NotificationUtil.shouldShowNotification(payloadMap) -> {
				Timber.tag(FCM_TAG).i("shouldShowNotification $payloadBundle")
				showDefaultNotification(payloadMap)
			}
			else -> {
				Timber.tag(FCM_TAG).e(Throwable("Payload NoMatch $payloadBundle"))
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
					context,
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
			Timber.tag(FCM_TAG).e(Throwable("ZomatoChatNotification ${e.message}"))
		}
	}

	private fun getAccentColorRes(): Int {
		if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
			return R.color.GRO3
		}
		return R.color.sushi_grey_700
	}

	private fun showDefaultNotification(payload: HashMap<String, String>) {
		val context = BlinkitApplication.getApplicationContext()

		val notificationTypeId = payload[TYPE_ID]?.toIntOrNull() ?: 0

		val pendingIntent = NotificationUtil.getPendingIntentForUri(
			payloadBundle = payload.toBundle(), notificationTypeId = notificationTypeId, isMainAction = true
		)

		pendingIntent?.let {
			val cancelNotificationIntent = Intent(context, CancelNotificationService::class.java)
			context.startService(cancelNotificationIntent)
			val cancelIntent = PendingIntent.getActivity(
				context, 0, cancelNotificationIntent, NotificationUtil.getNotificationFlag
			)
			showNotification(it, cancelIntent)
		}
	}

	override fun onNewToken(newToken: String) {
		super.onNewToken(newToken)
		updateFCMToken(context, newToken)
		AppsflyerSdk.updateUninstallToken(newToken)
	}
}
