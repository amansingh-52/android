package com.grofers.customerapp.common.logoutCall

import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface LogoutApi {

	@FormUrlEncoded
	@POST("v2/accounts/logout/")
	suspend fun logout(@FieldMap params: Map<String?, String?>?): LogoutResponse

	@POST("v2/accounts/logout/all")
	suspend fun logoutFromAllDevices(): LogoutResponse
}
