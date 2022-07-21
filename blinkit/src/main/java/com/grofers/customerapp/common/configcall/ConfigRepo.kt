package com.grofers.customerapp.common.configcall


import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.models.application.SecondaryConfigData
import com.grofers.quickdelivery.base.RetrofitRepo

class ConfigRepo : RetrofitRepo<ConfigApi>(ConfigApi::class.java, TAG = NetworkConstants.BLINKIT_TAG) {
    suspend fun fetchPrimaryConfig(
        header: Map<String?, String?>?,
        appVersionString: String,
        shouldFetchNearestAddress: Boolean,
        previousLat: String?,
        previousLon: String?
    ): PrimaryConfigData? {
        return service.primaryConfig(
            header,
            appVersionString,
            shouldFetchNearestAddress,
            previousLat,
            previousLon
        )
    }

    suspend fun fetchSecondaryConfig(apiParams: String?): SecondaryConfigData? {
        return service.secondaryConfig(apiParams)
    }


}