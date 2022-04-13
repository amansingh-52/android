package com.grofers.customerapp.ui.screens.support.utils

import com.grofers.customerapp.R
import com.zomato.chatsdk.init.ChatSdkUiCommunicator
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData

object ChatSdkUiCommunicatorImpl: ChatSdkUiCommunicator {
    override fun getDrawableFromParentApp(type: String): Int {
        return when (type) {
            ChatSdkUiCommunicator.NO_INTERNET_STATE -> {
                R.drawable.emp_no_internet
            }
            ChatSdkUiCommunicator.SOMETHING_WENT_WRONG -> {
                R.drawable.emp_server_error
            }
            else -> {
                return R.drawable.emp_server_error
            }
        }
    }

    override fun getAccentColorData(): ColorData {
        return ColorData(ColorName.AVACADO, VariationType.VARIATION_700)
    }
}