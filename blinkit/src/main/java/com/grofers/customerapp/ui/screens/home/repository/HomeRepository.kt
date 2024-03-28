package com.grofers.customerapp.ui.screens.home.repository

import com.blinkit.blinkitCommonsKit.base.api.BackendActionsRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.google.gson.JsonObject
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarApiResponse
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import javax.inject.Inject

class HomeRepository @Inject constructor(): BackendActionsRepository<Nothing, HomeApi>(HomeApi::class.java) {

	suspend fun fetchReferralAction(params: JsonObject): FetchApiResponseModel {
		return service.getReferralAction(params)
	}

	suspend fun fetchAerobarsData(): AerobarApiResponse {
		return service.fetchAerobarData()
	}

	override fun transformData(data: Nothing): RvListHolder {
		return CuratedDataHolder()
	}

	override suspend fun fetchPageDataFromApi(apiParams: ApiParams?, forceRefresh: Boolean): Nothing? {
		return null
	}
}
