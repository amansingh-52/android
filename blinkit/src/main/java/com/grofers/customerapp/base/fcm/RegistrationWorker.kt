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
import com.grofers.customerapp.common.preferences.PreferencesManager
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
            val registrationId: String
            try {
                registrationId = DeviceInfo.getRegistrationId()
                Log.d(TAG, "Registration Token : $registrationId", CommonLib.Priority.HIGH)
                try {
                    val adInfo = getAdvertisingIdInfo()
                    if (adInfo != null) {
                        DeviceInfo.setAdvertisingId(adInfo.id)
                        DeviceInfo.setIsLimitTrackingEnabled(adInfo.isLimitAdTrackingEnabled)
                    }
                } catch (e: Exception) {
                    Log.e(
                        TAG,
                        DeeplinkException(e.message),
                        CommonLib.Priority.HIGH
                    )
                }

                if (!sentToken) {
                    DeviceInfo.setIsDeviceInfoToBeUpdated(true)
                    withContext(Dispatchers.IO) {
                        val response = deviceInfoRepo.sendDeviceInfo(DeviceInfo.getParams())
                        DeviceInfo.setUserAttributes(response.userAttributes)
                        DeviceInfo.setNewSessionFlag(response)
                    }
                }
                DeviceInfo.subscribeTopics()
                PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.IS_SESSION_START, true)
            } catch (exception: Exception) {
                Log.e(
                    TAG,
                    DeeplinkException(exception.message),
                    CommonLib.Priority.HIGH
                )
                PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            }

            sentToken =
                PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            if (sentToken) {
                Log.d(TAG, "Sent gcm key to Server", CommonLib.Priority.HIGH)
            } else {
                Log.d(TAG, "Gcm key not sent to Server", CommonLib.Priority.HIGH)
            }
            Result.success()
        } catch (throwable: Throwable) {
            Result.failure()
        }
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
        } catch (outOfMemoryError: OutOfMemoryError) {
        }

        return adInfo
    }

}