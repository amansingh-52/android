package com.grofers.customerapp.ui.screens.home

import com.blinkit.blinkitCommonsKit.models.ActionItemFetchApiResponse
import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.google.gson.JsonObject
import javax.inject.Inject

class HomeRepository @Inject constructor() :
    RetrofitRepo<HomeApi>(HomeApi::class.java, TAG = NetworkConstants.QUICK_DELIVERY_TAG) {
    suspend fun fetchReferralAction(params: JsonObject): ActionItemFetchApiResponse {
        return service.getReferralAction(params)
    }
}