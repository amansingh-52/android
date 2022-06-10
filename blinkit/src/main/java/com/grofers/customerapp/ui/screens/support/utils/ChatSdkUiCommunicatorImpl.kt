package com.grofers.customerapp.ui.screens.support.utils

import com.grofers.customerapp.R
import com.zomato.chatsdk.chatcorekit.init.ChatSdkErrorStates
import com.zomato.chatsdk.init.ChatSdkUiCommunicator
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData

object ChatSdkUiCommunicatorImpl : ChatSdkUiCommunicator {
    override fun getDrawableFromParentApp(type: ChatSdkErrorStates): Int {
        return when (type) {
            ChatSdkErrorStates.NO_INTERNET_STATE -> R.drawable.no_internet
            ChatSdkErrorStates.SOMETHING_WENT_WRONG -> R.drawable.server_error
            ChatSdkErrorStates.FORBIDDEN_PAGE -> R.drawable.server_error
            ChatSdkErrorStates.RETRY_EXCEEDED -> R.drawable.server_error
        }
    }

    override fun getAccentColorData(): ColorData {
        return ColorData(ColorName.AVACADO, VariationType.VARIATION_700)
    }

    override fun getCustomTheme(): Int {
        return R.style.ChatSdkTheme
    }

    override fun getErrorStringFromParentApp(type: ChatSdkErrorStates): Int {
        return when (type) {
            ChatSdkErrorStates.NO_INTERNET_STATE -> com.zomato.chatsdk.R.string.chat_sdk_no_internet_retry_text
            ChatSdkErrorStates.SOMETHING_WENT_WRONG -> com.zomato.chatsdk.R.string.chat_sdk_retry_text
            ChatSdkErrorStates.FORBIDDEN_PAGE -> com.zomato.chatsdk.R.string.chat_sdk_forbidden_page_text
            ChatSdkErrorStates.RETRY_EXCEEDED -> com.zomato.chatsdk.R.string.chat_sdk_retry_exceeded_text
        }
    }
}