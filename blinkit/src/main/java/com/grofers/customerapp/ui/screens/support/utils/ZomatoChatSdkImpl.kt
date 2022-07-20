package com.grofers.customerapp.ui.screens.support.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.grofers.customerapp.BuildConfig
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.DEFAULT_VALUE
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.support.CustomerSupportRepo
import com.zomato.chatsdk.chatcorekit.init.ChatSdkFetchPayloadTokenData
import com.zomato.chatsdk.chatcorekit.init.ChatSdkFetchTokenData
import com.zomato.chatsdk.chatcorekit.init.ChatSdkUserAuthData
import com.zomato.chatsdk.chatcorekit.utils.convertToStringHashMap
import com.zomato.chatsdk.init.ChatSdkInitInterface
import com.zomato.chatsdk.init.ChatSdkNetworkCommunicator
import com.zomato.chatsdk.init.ChatSdkUiCommunicator
import java.io.Serializable

class ZomatoChatSdkImpl : ChatSdkInitInterface, ChatSdkUiCommunicator by ChatSdkUiCommunicatorImpl,
    ChatSdkNetworkCommunicator by ChatSdkNetworkCommunicatorImpl {

    override suspend fun fetchAccessToken(): ChatSdkFetchTokenData {
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkAuthToken(com.zomato.chatsdk.BuildConfig.VERSION_NAME)) {
            is ApiResponseWrapper.ErrorResponse -> ChatSdkFetchTokenData(
                apiResponseWrapper.response.code(),
                null
            )
            is ApiResponseWrapper.Failed -> ChatSdkFetchTokenData(Constants.FAILED_API_RESPONSE_CODE, null)
            is ApiResponseWrapper.Success -> {
                val accessToken = apiResponseWrapper.response.body()?.accessToken
                ChatSdkFetchTokenData(
                    apiResponseWrapper.response.code(),
                    ChatSdkUserAuthData(
                        accessToken?.token,
                        accessToken?.payload?.clientId,
                        accessToken?.payload?.userId,
                        accessToken?.payload?.displayName
                    )
                )
            }
        }
    }

    override suspend fun fetchPayloadToken(payloadArgs: Serializable?): ChatSdkFetchPayloadTokenData {
        val payloadVars = convertToStringHashMap(payloadArgs as? HashMap<*, *>)
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkPayloadToken(payloadVars)) {
            is ApiResponseWrapper.ErrorResponse -> ChatSdkFetchPayloadTokenData(
                apiResponseWrapper.response.code(),
                null
            )
            is ApiResponseWrapper.Failed -> ChatSdkFetchPayloadTokenData(Constants.FAILED_API_RESPONSE_CODE, null)
            is ApiResponseWrapper.Success -> ChatSdkFetchPayloadTokenData(
                apiResponseWrapper.response.code(),
                apiResponseWrapper.response.body()?.token
            )
        }
    }

    override fun getAppVersion(): String {
        return BuildConfig.VERSION_NAME
    }

    override fun logException(e: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }

    override suspend fun refreshSdkToken(): ChatSdkFetchTokenData {
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkAuthToken(com.zomato.chatsdk.BuildConfig.VERSION_NAME)) {
            is ApiResponseWrapper.ErrorResponse -> ChatSdkFetchTokenData(
                apiResponseWrapper.response.code(),
                null
            )
            is ApiResponseWrapper.Failed -> ChatSdkFetchTokenData(Constants.FAILED_API_RESPONSE_CODE, null)
            is ApiResponseWrapper.Success -> {
                val accessToken = apiResponseWrapper.response.body()?.accessToken
                ChatSdkFetchTokenData(
                    apiResponseWrapper.response.code(),
                    ChatSdkUserAuthData(
                        accessToken?.token,
                        accessToken?.payload?.clientId,
                        accessToken?.payload?.userId,
                        accessToken?.payload?.displayName
                    )
                )
            }
        }
    }

    override fun sessionStateChanged(conversationId: String, isActive: Boolean, flowType: String) {

    }

    override fun setSDKOpenedSuccess(flowType: String) {

    }

    override fun dropUIBreadCrumb(uiName: String?, uiType: String, uiEventType: String) {

    }
}