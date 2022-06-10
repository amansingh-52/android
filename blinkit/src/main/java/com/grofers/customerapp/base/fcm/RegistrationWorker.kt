package com.grofers.customerapp.base.fcm

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeeplinkException
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.deviceInfo.DeviceInfoRepo
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.core.logger.Log
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class RegistrationWorker @AssistedInject constructor(
    @Assisted ctx: Context,
    @Assisted params: WorkerParameters,
    private val deviceInfoRepo: DeviceInfoRepo
) : CoroutineWorker(ctx, params) {

    private val TAG = RegistrationWorker::class.java.simpleName

    override suspend fun doWork(): Result {
        return try {
            var sentToken =
                PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            val registrationId: String = DeviceInfo.getRegistrationId()
            Log.d(TAG, "Registration Token : $registrationId", CommonLib.Priority.HIGH)
            val adInfo = getAdvertisingIdInfo()
            if (adInfo != null) {
                DeviceInfo.setAdvertisingId(adInfo.id)
                DeviceInfo.setIsLimitTrackingEnabled(adInfo.isLimitAdTrackingEnabled)
            }

            if (!sentToken) {
                withContext(Dispatchers.IO) {
                    sendDeviceInfoToServer()
                }
            }
            DeviceInfo.subscribeTopics()
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.IS_SESSION_START, true)

            sentToken =
                PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            Log.d(
                TAG,
                if (sentToken) "Sent gcm key to Server" else "Gcm key not sent to Server",
                CommonLib.Priority.HIGH
            )
            Result.success()
        } catch (throwable: Throwable) {
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            Result.failure()
        }
    }

    private suspend fun sendDeviceInfoToServer() {
        val deviceParams = DeviceInfo.getParams()

        if(!CommonLib.checkPlayServices(applicationContext)) {
            return
        }

        if (!DeviceInfo.hasDeviceInfoParamsChanged(deviceParams)) {
            return
        }

        val response = deviceInfoRepo.sendDeviceInfo(deviceParams)
        if (response.success) {
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, true)
            DeviceInfo.setUserAttributes(response.userAttributes)
            DeviceInfo.setNewSessionFlag(response)
        } else {
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
        }
        DeviceInfo.setIsDeviceInfoToBeUpdated(true)
    }

    private fun getAdvertisingIdInfo(): AdvertisingIdClient.Info? {
        var adInfo: AdvertisingIdClient.Info? = null
        try {
            adInfo = AdvertisingIdClient.getAdvertisingIdInfo(applicationContext)
        } catch (e: Exception) {
            Log.e(
                TAG,
                DeeplinkException(e.message),
                CommonLib.Priority.HIGH
            )
        }

        return adInfo
    }

}