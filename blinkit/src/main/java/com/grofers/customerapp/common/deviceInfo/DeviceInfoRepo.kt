package com.grofers.customerapp.common.deviceInfo

import com.blinkit.network.repository.NetworkKitRepository

class DeviceInfoRepo: NetworkKitRepository<NotificationApi>(NotificationApi::class.java) {

	suspend fun sendDeviceInfo(fields: HashMap<String, String>): DeviceInfoResponse {
		return service.sendDeviceInfo(fields)
	}
}
