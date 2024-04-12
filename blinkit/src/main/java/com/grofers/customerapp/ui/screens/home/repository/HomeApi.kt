package com.grofers.customerapp.ui.screens.home.repository

import com.blinkit.blinkitCommonsKit.base.api.interfaces.FetchApiService
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.google.gson.JsonObject
import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface HomeApi: FetchApiService {

	@GET("v1/location_info")
	suspend fun getLocationInfo(
		@Query(ApiConstants.Params.QUERY_PARAM_PLACE_ID) placeID: String?,
		@Query(ApiConstants.Params.QUERY_PARAM_LATITUDE) lat: String?,
		@Query(ApiConstants.Params.QUERY_PARAM_LONGITUDE) lon: String?
	): ApiLocationInfoResponse

	@POST("/v1/actions/play_game")
	suspend fun getReferralAction(
		@Body jsonObject: JsonObject? = null,
	): FetchApiResponseModel

	@GET("/v1/aerobar")
	suspend fun fetchAerobarData(): AerobarApiResponse
}
