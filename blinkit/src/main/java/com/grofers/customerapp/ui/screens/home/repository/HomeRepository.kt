package com.grofers.customerapp.ui.screens.home.repository

import com.blinkit.blinkitCommonsKit.base.api.BackendActionsRepository
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.google.gson.JsonObject
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarApiResponse
import javax.inject.Inject

class HomeRepository @Inject constructor(): BackendActionsRepository<Nothing, HomeApi>(HomeApi::class.java) {

	suspend fun fetchReferralAction(params: JsonObject): FetchApiResponseModel = service.getReferralAction(params)

	suspend fun fetchAerobarsData(): AerobarApiResponse = service.fetchAerobarData()
}
