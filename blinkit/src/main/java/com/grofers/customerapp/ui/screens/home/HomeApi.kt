package com.grofers.customerapp.ui.screens.home

import com.grofers.customerapp.common.api.ApiConstants
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface HomeApi {
    @GET("v1/location_info")
    suspend fun getLocationInfo(
        @Query(ApiConstants.Params.QUERY_PARAM_PLACE_ID) placeID: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LATITUDE) lat: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LONGITUDE) lon: String?
    ): ApiLocationInfoResponse
}