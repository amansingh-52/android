package com.grofers.customerapp.ui.screens.support

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.ui.screens.support.models.ZomatoChatAuthResponse
import com.grofers.customerapp.ui.screens.support.models.ZomatoChatPayloadResponse
import com.grofers.customerapp.ui.screens.support.utils.ApiResponseWrapper
import com.grofers.quickdelivery.base.RetrofitRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

object CustomerSupportRepo: RetrofitRepo<CustomerSupportApi>(CustomerSupportApi::class.java, NetworkConstants.BLINKIT_TAG) {

    suspend fun getZomatoChatSdkAuthToken(chatSdkVersion: String): ApiResponseWrapper<ZomatoChatAuthResponse> {
        return getDataFromService {
            service.getChatSdkAuthToken(chatSdkVersion)
        }
    }

    suspend fun getZomatoChatSdkPayloadToken(queryMap: HashMap<String, String>): ApiResponseWrapper<ZomatoChatPayloadResponse> {
        return getDataFromService {
            service.getChatSdkPayloadToken(queryMap)
        }
    }

    private suspend fun <T> getDataFromService(apiCall: suspend () -> Response<T>): ApiResponseWrapper<T> = withContext(
        Dispatchers.Main) {
        try {
            val response = apiCall()
            if (response.isSuccessful && response.body() != null) {
                ApiResponseWrapper.Success(response)
            } else {
                ApiResponseWrapper.ErrorResponse(response)
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
            ApiResponseWrapper.Failed(exception)
        }
    }
}