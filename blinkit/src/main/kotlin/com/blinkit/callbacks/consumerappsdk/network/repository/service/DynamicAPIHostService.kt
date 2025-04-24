package com.blinkit.callbacks.consumerappsdk.network.repository.service

import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.network.dynamicapi.models.DynamicAPIHostData
import retrofit2.http.GET

interface DynamicAPIHostService {

	@GET(Constants.Network.DYNAMIC_API_HOST_CONFIG_ENDPOINT)
	suspend fun getAPIHostDataMap(): Map<String, DynamicAPIHostData?>?
}
