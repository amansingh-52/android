package com.grofers.customerapp.common.deviceInfo

import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import javax.inject.Inject

class DeviceInfoRepo @Inject constructor(): RetrofitRepo<NotificationApi>(NotificationApi::class.java) {

	suspend fun sendDeviceInfo(fields: HashMap<String, String>): DeviceInfoResponse {
		return service.sendDeviceInfo(fields)
	}
}
