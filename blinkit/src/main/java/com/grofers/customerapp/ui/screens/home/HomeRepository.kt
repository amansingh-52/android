package com.grofers.customerapp.ui.screens.home

import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.quickdelivery.base.RetrofitRepo

class HomeRepository : RetrofitRepo<HomeApi>(HomeApi::class.java) {
    suspend fun getLocationInfo(id: String?, lat: String?, lon: String?): ApiLocationInfoResponse {
        return service.getLocationInfo(id, lat, lon)
    }
}