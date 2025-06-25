package com.blinkit.callbacks.consumerappsdk.notification

import android.Manifest
import android.content.Context
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.blinkitCommonsKit.utils.enums.NotificationPermissionState
import com.blinkit.blinkitCommonsKit.utils.permissions.AppPermissionHelper
import com.blinkit.consumerappsdk.constants.CommonLib.SharedPrefsKeys.APP_LAUNCH_TO_FEED_RENDER_COUNT
import com.blinkit.blinkitCommonsKit.utils.sharedPreferencesManager
import com.blinkit.constants.flavor.AppFlavor
import com.blinkit.consumerappsdk.init.callbacks.notification.NotificationCallback
import com.blinkit.consumerappsdk.utils.AppInfoUtils
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.features.consumer.ConsumerFeatures

class BlinkitNotificationCallback(private val context: Context): NotificationCallback {

	/**
	 *  1. Allow notifications for all flavors except LIT
	 *  2. Allow notifications for LIT only if Blinkit is not installed
	 */
	override fun shouldHandleClevertapNotifications(): Boolean = if (BuildConfig.FLAVOR != AppFlavor.LIT.flavor) true
	else if (AppInfoUtils.isAppInstalled(AppInfoUtils.APP_NAME_BLINKIT).not()) true
	else false

	override fun getNotificationSmallIcon(): Int = R.drawable.app_logo

	override fun getNotificationLargeIcon(): Int = R.mipmap.ic_launcher

	override fun shouldShowNotificationPermissionPrompt(
		isNotificationPermissionPreviouslyDenied: Boolean, isNotificationPermissionPromptAlreadyShown: Boolean
	): Boolean {
		if (!AppPermissionHelper.isPermissionGranted(
				Manifest.permission.POST_NOTIFICATIONS, context
			) && sharedPreferencesManager.getInt(
				APP_LAUNCH_TO_FEED_RENDER_COUNT, 0
			) >= ConsumerFeatures.NOTIFICATION.minAppLaunchCountForPermissionPrompt
		) {
			return sharedPreferencesManager.getString(
				SharedPrefsKeys.NOTIFICATION_PERMISSION_STATE,
				NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
			) == NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
		}
		return false
	}
}
