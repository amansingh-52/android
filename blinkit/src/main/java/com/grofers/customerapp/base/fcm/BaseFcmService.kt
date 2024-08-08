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
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.common.DeeplinkException
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.models.notification.NotificationActions
import com.grofers.customerapp.common.toHashMap
import com.grofers.customerapp.libraries.clevertap.CHANNEL_ID_OTHERS
import com.grofers.customerapp.libraries.clevertap.ClevertapSdk
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.zimageloader.ZImageLoader
import timber.log.Timber

internal const val FCM_TAG = "FCM"

abstract class BaseFcmService: FirebaseMessagingService() {

	protected val context: Context = BlinkitApplication.getApplicationContext()
	protected var payloadMap: HashMap<String, String> = hashMapOf()
	protected var payloadBundle: Bundle = Bundle()

	protected fun showNotification(pendingIntent: PendingIntent, cancelIntent: PendingIntent) {
		val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as? NotificationManager
		NotificationUtil.setNotificationManager(notificationManager)

		val title = payloadMap[TITLE]
		val message = payloadMap[MESSAGE]
		val imageUrl = payloadMap[IMAGE_URL]
		val summeryTitle = if (payloadMap[SUMMARY_TITLE].isNullOrEmpty()) title else payloadMap[SUMMARY_TITLE]
		val summeryText = if (payloadMap[SUMMARY_TEXT].isNullOrEmpty()) message else payloadMap[SUMMARY_TEXT]
		val notificationType = payloadMap[TYPE_ID]?.toIntOrNull() ?: 0
		val notificationChannelId = payloadMap[CHANNEL_ID] ?: ""
		val listType = object: TypeToken<List<NotificationActions?>?>() {}.type
		val actions = Gson().fromJson<ArrayList<NotificationActions>>(
			payloadMap[ACTIONS], listType
		)

		fun loadImageBitmap(url: String?) = try {
			ZImageLoader.loadBitmap(url)
		} catch (e: OutOfMemoryError) {
			Timber.e(DeeplinkException(e.message))
			null
		}

		val uploadedImageBitmap = imageUrl?.let {
			loadImageBitmap(imageUrl)
		} ?: run {
			null
		}

		context.let { ctx ->
			when (uploadedImageBitmap) {
				null -> {
					val mBuilder: NotificationCompat.Builder = NotificationCompat
						.Builder(
							ctx, notificationChannelId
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
								payloadBundle, notificationType, false
							)?.let {
								mBuilder.addAction(R.mipmap.ic_launcher, action.text, it)
							}
						}
					}
					notificationManager?.notify(notificationType, mBuilder.build())
				}
				else -> {
					val mBuilder: Notification = NotificationCompat
						.Builder(ctx, notificationChannelId)
						.setLargeIcon(
							BitmapFactory.decodeResource(
								ctx.resources, R.mipmap.ic_launcher
							)
						)
						.setSmallIcon(R.drawable.app_logo) //Asked to be removed by Nitesh
						.setContentTitle(title)
						.setTicker(message)
						.setDeleteIntent(cancelIntent)
						.setContentIntent(pendingIntent)
						.setStyle(
							NotificationCompat
								.BigPictureStyle()
								.setBigContentTitle(summeryTitle)
								.setSummaryText(summeryText)
								.bigPicture(uploadedImageBitmap)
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
			NotificationUtil.trackNotificationViewed(notificationType, payloadBundle.toHashMap())
		}
	}

	override fun onNewToken(newToken: String) {
		super.onNewToken(newToken)
		Timber.tag(FCM_TAG).i("Firebase on new Token $newToken")
	}

	override fun onDestroy() {
		super.onDestroy()
		Timber.tag(FCM_TAG).i("onDestroy")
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
		const val CT_NOTIFICATION_TAG = "wzrk_pn"
		const val CT_NOTIFICATION_CAMPAIGN_ID = "wzrk_id"
		const val CT_NOTIFICATION_SMALL_ICON_COLOR = "wzrk_clr"
		const val CT_NOTIFICATION_DEFAULT_SMALL_ICON_COLOR = "#F8CB46"
		const val CAMPAIGN_ID = "campaign_id"

		// fetches fresh firebase token and sends update to backend server if required
		fun initFcm(context: Context?, onUserStatusChange: Boolean = false) {
			FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String> ->
				if (!task.isSuccessful) {
					Timber.tag(FCM_TAG).e(Throwable("FCM: Token Fetch Failed"))
					return@addOnCompleteListener
				}

				if (onUserStatusChange) {
					PreferencesManager.putString(DeviceInfo.REGISTRATION_ID, "")
				}

				updateFCMToken(context, task.result.toString())
			}
		}

		fun updateFCMToken(context: Context?, regToken: String?) {
			try {
				if (regToken?.isNotEmpty() == true) {
					Timber.tag(FCM_TAG).i("Registration ID received : $regToken")
					val isNewRegIdStored = DeviceInfo.storeRegistrationId(regToken)
					val isTokenSentToServer = DeviceInfo.getIsTokenSentToServer()

					ClevertapSdk.updateToken(regToken)

					if (isNewRegIdStored || !isTokenSentToServer) {
						Timber.tag(FCM_TAG).i("Updating Token")
						context?.let {
							DeviceInfo.storeIsTokenSentToServer(false)
							val workRequest = OneTimeWorkRequestBuilder<RegistrationWorker>().setConstraints(
								Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
							).build()
							WorkManager.getInstance(it).enqueueUniqueWork(
								Constants.REGISTRATION_WORKER, ExistingWorkPolicy.REPLACE, workRequest
							)
						}
					} else {
						Timber.tag(FCM_TAG).i("Token Already Updated")
					}
				}
			} catch (e: Exception) {
				Timber.tag(FCM_TAG).e(e)
			}
		}
	}
}
