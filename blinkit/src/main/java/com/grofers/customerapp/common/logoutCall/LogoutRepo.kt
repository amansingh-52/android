package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.grofers.customerapp.ui.screens.login.models.LogoutResponse

class LogoutRepo: RetrofitRepo<LogoutApi>(LogoutApi::class.java) {

	suspend fun fetchLogoutData(): LogoutResponse = service.logout(mapOf())

	suspend fun fetchLogoutFromAllDevicesData(): LogoutResponse = service.logoutFromAllDevices()
}
