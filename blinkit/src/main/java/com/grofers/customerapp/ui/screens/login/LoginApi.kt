package com.grofers.customerapp.ui.screens.login

import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.grofers.customerapp.ui.screens.login.models.Verification
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface LoginApi {

	@GET("v2/accounts/verify/status/")
	suspend fun verifyUser(@Query("user_phone") phone: String?, @Query("country_code") countryCode: String?): Verification

	@FormUrlEncoded
	@POST("v2/accounts/verify/phone/code/")
	suspend fun verifyPhone(@FieldMap params: Map<String?, String?>?): Verification

	@FormUrlEncoded
	@POST("v2/accounts/verify/phone/zomato/")
	suspend fun verifyZlogin(@FieldMap params: Map<String?, String?>?): Verification

	@FormUrlEncoded
	@POST("v2/accounts/")
	suspend fun requestVerificationCode(@FieldMap params: Map<String?, String?>?): NumberVerification

	@GET("/v2/accounts/user_details/zomato")
	suspend fun fetchUserDetails(@QueryMap params: Map<String?, String?>?): UserDetailResponse
}
