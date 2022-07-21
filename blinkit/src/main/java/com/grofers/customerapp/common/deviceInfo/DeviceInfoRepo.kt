package com.grofers.customerapp.common.deviceInfo

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.quickdelivery.base.RetrofitRepo
import javax.inject.Inject

class DeviceInfoRepo @Inject constructor(): RetrofitRepo<NotificationApi>(NotificationApi::class.java, NetworkConstants.BLINKIT_TAG) {
    suspend fun sendDeviceInfo(fields: HashMap<String, String>) : DeviceInfoResponse {
        return service.sendDeviceInfo(fields)
    }
}