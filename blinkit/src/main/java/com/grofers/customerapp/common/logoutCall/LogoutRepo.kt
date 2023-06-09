package com.grofers.customerapp.common.logoutCall

import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.grofers.customerapp.ui.screens.login.models.LogoutResponse

class LogoutRepo: RetrofitRepo<LogoutApi>(LogoutApi::class.java) {

	suspend fun fetchLogoutData(): LogoutResponse {
		return service.logout(mapOf())
	}
}
