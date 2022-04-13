package com.grofers.customerapp.ui.screens.support

import com.grofers.customerapp.ui.screens.support.models.ZomatoChatAuthResponse
import com.grofers.customerapp.ui.screens.support.models.ZomatoChatPayloadResponse
import retrofit2.Response
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface CustomerSupportApi {

    @POST("/v1/bots/support/auth/token")
    suspend fun getChatSdkAuthToken(@Query("chat_sdk_version") chatSdkVersion: String): Response<ZomatoChatAuthResponse>

    @POST("v1/bots/support/payload/token")
    suspend fun getChatSdkPayloadToken(
            @QueryMap queryMap: HashMap<String, String>
    ): Response<ZomatoChatPayloadResponse>
}