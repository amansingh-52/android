package com.grofers.customerapp.ui.screens.address.common

import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.service.api.Constants
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.SaveAddressResponse
import com.grofers.customerapp.ui.screens.address.common.models.ShareAddressRequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LocalityApi {

	@GET("v1/location_info")
	suspend fun getLocationInfo(
        @Query(ApiConstants.Params.QUERY_PARAM_PLACE_ID) placeID: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LATITUDE) lat: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LONGITUDE) lon: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_POI) poi: Boolean?,
        @Query(ApiConstants.Params.QUERY_PARAM_ADDRESS_ID) addressId: Int?,
        @Query(ApiConstants.Params.QUERY_PARAM_TITLE) title: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_DESCRIPTION) description: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_IS_PIN_MOVED) isPinMoved: Boolean?,
		@Query(ApiConstants.Params.RECEIVER_NAME) receiverName: String? = null,
		@Query(ApiConstants.Params.RECEIVER_PHONE) receiverPhone: String? = null,
		@Query(ApiConstants.Params.SOURCE) source: String? = null,
		@Query(ApiConstants.Params.META) queryMeta: String? = null
	): ApiLocationInfoResponse

	@GET(Constants.GrofersApi.PATH_ADDRESSES_V4)
	suspend fun getUserAddressList(
		@Query(NetworkConstants.Headers.CURRENT_LAT) currentLat: Double? = null,
		@Query(NetworkConstants.Headers.CURRENT_LONG) currentLong: Double? = null,
		@Query(ApiConstants.Params.SOURCE) source: String? = null,
		@Query(ApiConstants.Params.META) queryMeta: String? = null
	): AddressList

	@POST(Constants.GrofersApi.SHARE_ADDRESS)
	suspend fun getShareAddressData(
		@Body body: ShareAddressRequestBody,
	): FetchApiResponseModel

	@DELETE("${Constants.GrofersApi.PATH_ADDRESSES_V3}/{addressId}")
	suspend fun deleteUserAddress(@Path("addressId") addressID: String): Response<Any?>

	@POST(Constants.GrofersApi.PATH_ADDRESSES_V4)
	suspend fun saveUserAddress(@Body address: Address): SaveAddressResponse
}
