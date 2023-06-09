package com.grofers.customerapp.ui.screens.home

import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.google.gson.JsonObject
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarApiResponse
import javax.inject.Inject

class HomeRepository @Inject constructor(): RetrofitRepo<HomeApi>(HomeApi::class.java) {

	suspend fun fetchReferralAction(params: JsonObject): FetchApiResponseModel {
		return service.getReferralAction(params)
	}

	suspend fun fetchAerobarsData(): AerobarApiResponse {
		return service.fetchAerobarData()
	}
}
