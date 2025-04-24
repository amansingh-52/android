package com.blinkit.callbacks.consumerappsdk.network.repository

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.callbacks.consumerappsdk.network.repository.service.DynamicAPIHostService
import com.blinkit.consumerappsdk.network.dynamicapi.models.DynamicAPIHostData
import com.blinkit.network.constants.ClientType
import com.blinkit.network.repository.NetworkKitRepository

class DynamicAPIHostRepository: NetworkKitRepository<DynamicAPIHostService>(
	DynamicAPIHostService::class.java, NetworkConstants.QUICK_DELIVERY_TAG, ClientType.THIRD_PARTY
) {

	suspend fun getAPIHostDataMap(): Map<String, DynamicAPIHostData?>? = service.getAPIHostDataMap()
}
