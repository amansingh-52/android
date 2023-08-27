package com.grofers.customerapp.ui.screens.address.importAddress

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.service.api.Constants
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.SubmitZAddressResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ImportAddressService {

	@GET(Constants.GrofersApi.PATH_Z_ADDRESSES)
	suspend fun getZomatoAddresses(
		@Query(NetworkConstants.Headers.CURRENT_LAT) currentLat: Double? = null,
		@Query(NetworkConstants.Headers.CURRENT_LONG) currentLong: Double? = null
	): AddressList

	@POST(Constants.GrofersApi.PATH_Z_ADDRESSES)
	suspend fun submitSelectedAddresses(
		@Body importAddressRequestBody: ImportAddressRequestBody
	): SubmitZAddressResponse
}
