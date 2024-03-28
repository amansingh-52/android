package com.grofers.customerapp.common.deviceInfo

import com.blinkit.blinkitCommonsKit.network.RetrofitRepo

class DeviceInfoRepo: RetrofitRepo<NotificationApi>(NotificationApi::class.java) {

	suspend fun sendDeviceInfo(fields: HashMap<String, String>): DeviceInfoResponse {
		return service.sendDeviceInfo(fields)
	}
}
