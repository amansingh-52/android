package com.grofers.customerapp.common.configcall

import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.models.application.SecondaryConfigData
import com.grofers.customerapp.service.api.Constants
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.Query

interface ConfigApi {
    @GET(Constants.GrofersApi.PATH_SERVICE_UPDATE)
    suspend fun primaryConfig(
        @HeaderMap headers: Map<String?, String?>?,
        @Query(Constants.GrofersApi.QUERY_PARAM_APP_VERSION) appVersion: String?,
        @Query(Constants.GrofersApi.QUERY_PARAM_FETCH_NEAREST_ADDRESS) shouldFetchNearestAddresses: Boolean,
        @Query(Constants.GrofersApi.PREV_LAT) prevLat: String?,
        @Query(Constants.GrofersApi.PREV_LON) prevLon: String?
    ): PrimaryConfigData?


    @GET(Constants.GrofersApi.PATH_SECONDARY_DATA)
    suspend fun secondaryConfig(@Query(Constants.GrofersApi.QUERY_PARAM_LAST_VISIT) offerLastVisitTime: String?): SecondaryConfigData?

}