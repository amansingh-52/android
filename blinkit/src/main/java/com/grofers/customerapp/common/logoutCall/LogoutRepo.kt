package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import com.grofers.quickdelivery.base.RetrofitRepo

class LogoutRepo :
    RetrofitRepo<LogoutApi>(LogoutApi::class.java, TAG = NetworkConstants.BLINKIT_TAG) {
    suspend fun fetchLogoutData(): LogoutResponse {
        return service.logout(mapOf())
    }
}