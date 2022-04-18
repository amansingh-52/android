package com.grofers.customerapp.common.deviceInfo

import com.grofers.customerapp.service.api.Constants
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface NotificationApi {
    @FormUrlEncoded
    @POST(Constants.GrofersApi.PATH_SAVE_DEVICE_INFO)
    suspend fun sendDeviceInfo(@FieldMap fields: Map<String?, String?>?): DeviceInfoResponse
}