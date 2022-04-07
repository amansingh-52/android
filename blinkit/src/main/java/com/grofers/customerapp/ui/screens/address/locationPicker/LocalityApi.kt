package com.grofers.customerapp.ui.screens.address.locationPicker

import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.common.models.geocode.PlacesApiKeyResult
import com.grofers.customerapp.service.api.Constants
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesAutoCompleteResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LocalityApi {
    @GET("https://maps.googleapis.com/maps/api/place/autocomplete/json?radius=100000&language=en&components=country:in")
    suspend fun loadPlacesAutoComplete(
        @Query(ApiConstants.Params.INPUT) input: String?,
        @Query(ApiConstants.Params.KEY) key: String?,
        @Query(ApiConstants.Params.LOCATION) location: String?,
        @Query(ApiConstants.Params.SESSION_TOKEN) sessionToken: String?
    ): GooglePlacesAutoCompleteResponse

    @GET("v1/location_info")
    suspend fun getLocationInfo(
        @Query(ApiConstants.Params.QUERY_PARAM_PLACE_ID) placeID: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LATITUDE) lat: String?,
        @Query(ApiConstants.Params.QUERY_PARAM_LONGITUDE) lon: String?
    ): ApiLocationInfoResponse

    @GET("v2/services/apikey")
    suspend fun newApiKey(): PlacesApiKeyResult

    @get:GET("v3/address")
    val userAddresses: Call<AddressList>?

    @GET(Constants.GrofersApi.PATH_ADDRESSES)
    suspend fun getUserAddressList(): AddressList

    @DELETE("v3/address/{addressId}")
    suspend fun deleteUserAddress(@Path("addressId") addressID: String): Response<Any?>

    @PUT("v3/address/{addressId}")
    suspend fun editAddress(@Path("addressId") addressID: String, @Body address: Address): Address

    @POST("v3/address")
    suspend fun saveUserAddress(@Body address: Address): Address
}