package com.grofers.customerapp.base.fcm

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.deviceInfo.DeviceInfoRepo
import com.grofers.customerapp.common.preferences.PreferencesManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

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
                Timber.tag(TAG).d("Registration Token : $registrationId")
                try {
                    val adInfo = getAdvertisingIdInfo()
                    if (adInfo != null) {
                        DeviceInfo.setAdvertisingId(adInfo.id)
                        DeviceInfo.setIsLimitTrackingEnabled(adInfo.isLimitAdTrackingEnabled)
                    }
                } catch (e: Exception) {
                    Timber.tag(TAG).d(e)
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
                Timber.tag(TAG).d(exception)
                PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            }

            sentToken =
                PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
            if (sentToken) {
                Timber.tag(TAG).d("Sent gcm key to Server")
            } else {
                Timber.tag(TAG).d("Gcm key not sent to Server")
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
            Timber.tag(TAG).d(e)
        } catch (outOfMemoryError: OutOfMemoryError) {
        }

        return adInfo
    }

}