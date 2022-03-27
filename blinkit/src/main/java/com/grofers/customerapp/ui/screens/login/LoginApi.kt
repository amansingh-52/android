package com.grofers.customerapp.ui.screens.login

import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.Verification
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface LoginApi {
    @FormUrlEncoded
    @POST("v2/accounts/logout/")
    suspend fun logout(@FieldMap params: Map<String?, String?>?): LogoutResponse

    @GET("v2/accounts/verify/status/")
    suspend fun verifyUser(@Query("user_phone") phone: String?): Verification

    @FormUrlEncoded
    @POST("v2/accounts/verify/phone/code/")
    suspend fun verifyPhone(@FieldMap params: Map<String?, String?>?): Verification

    @FormUrlEncoded
    @POST("v2/accounts/verify/phone/truecaller/")
    suspend fun verifyTruecaller(@FieldMap params: Map<String?, String?>?): Verification

    @GET("v2/accounts/user")
    suspend fun getAccountInfo(): Verification

    @FormUrlEncoded
    @POST("v2/accounts/")
    suspend fun requestVerificationCode(@FieldMap params: Map<String?, String?>?): NumberVerification

    @GET("v2/accounts/auth_key/")
    suspend fun requestAuth(@HeaderMap headerMap: Map<String?, String?>?): ResponseBody
}