package com.grofers.customerapp.ui.screens.support.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.grofers.customerapp.BuildConfig
import com.blinkit.blinkitCommonsKit.base.preferences.Constants.Common.DEFAULT_VALUE
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.support.CustomerSupportRepo
import com.grofers.customerapp.ui.screens.support.models.ZomatoChatAuthResponse
import com.grofers.customerapp.ui.screens.support.utils.Constants.DEFAULT_CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CHAT_CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CHAT_USER_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CHAT_USER_NAME
import com.zomato.chatsdk.chatcorekit.utils.convertToStringHashMap
import com.zomato.chatsdk.init.ChatSdkInitInterface
import com.zomato.chatsdk.init.ChatSdkNetworkCommunicator
import com.zomato.chatsdk.init.ChatSdkUiCommunicator
import java.io.Serializable

class ZomatoChatSdkImpl : ChatSdkInitInterface, ChatSdkUiCommunicator by ChatSdkUiCommunicatorImpl,
    ChatSdkNetworkCommunicator by ChatSdkNetworkCommunicatorImpl {

    override suspend fun fetchAccessToken(): String? {
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkAuthToken(com.zomato.chatsdk.BuildConfig.VERSION_NAME)) {
            is ApiResponseWrapper.ErrorResponse -> null
            is ApiResponseWrapper.Failed -> null
            is ApiResponseWrapper.Success -> {
                apiResponseWrapper.response.body()?.let {
                    saveZomatoChatUserDetailsInSharedPref(it.accessToken.payload)
                    it.accessToken.token
                }
            }
        }
    }

    override suspend fun fetchPayloadToken(payloadArgs: Serializable?): String? {
        val payloadVars = convertToStringHashMap(payloadArgs as? HashMap<*, *>)
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkPayloadToken(payloadVars)) {
            is ApiResponseWrapper.ErrorResponse -> null
            is ApiResponseWrapper.Failed -> null
            is ApiResponseWrapper.Success -> apiResponseWrapper.response.body()?.token
        }
    }

    override fun getAppVersion(): String {
        return BuildConfig.VERSION_NAME
    }

    override fun getClientId(): Int {
        return PreferencesManager.getInt(ZOMATO_CHAT_CLIENT_ID, DEFAULT_CLIENT_ID)
    }

    override fun getUserId(): String {
        return PreferencesManager.get(ZOMATO_CHAT_USER_ID, DEFAULT_VALUE)
    }

    override fun getUserName(): String {
        return PreferencesManager.get(ZOMATO_CHAT_USER_NAME, DEFAULT_VALUE)
    }

    override fun logException(e: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }

    override suspend fun refreshSdkToken(): Pair<Int, String?> {
        return when (val apiResponseWrapper =
            CustomerSupportRepo.getZomatoChatSdkAuthToken(com.zomato.chatsdk.BuildConfig.VERSION_NAME)) {
            is ApiResponseWrapper.ErrorResponse -> Pair(apiResponseWrapper.response.code(), null)
            is ApiResponseWrapper.Failed -> Pair(0, null)
            is ApiResponseWrapper.Success -> {
                apiResponseWrapper.response.body()?.let {
                    saveZomatoChatUserDetailsInSharedPref(it.accessToken.payload)
                }
                Pair(
                    apiResponseWrapper.response.code(),
                    apiResponseWrapper.response.body()?.accessToken?.token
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

    private fun saveZomatoChatUserDetailsInSharedPref(payload: ZomatoChatAuthResponse.AccessToken.Payload) {
        PreferencesManager.putString(ZOMATO_CHAT_USER_ID, payload.userId)
            .putString(ZOMATO_CHAT_USER_NAME, payload.displayName)
            .putInt(ZOMATO_CHAT_CLIENT_ID, payload.clientId)
    }
}