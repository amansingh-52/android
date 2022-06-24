package com.grofers.customerapp.network.interceptor

import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.quickdelivery.common.preferences.PreferencesManager
import com.grofers.quickdelivery.network.NetworkConstants
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Created by Karan Gourisaria on 15/03/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
object DynamicHeaderInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val modifiedRequest = chain.request().newBuilder().apply {
            header(
                NetworkConstants.Headers.LATITUDE,
                LocationHelper.getPreviousLatLng().latitude.toString()
            )
            header(
                NetworkConstants.Headers.LONGITUDE,
                LocationHelper.getPreviousLatLng().longitude.toString()
            )

            val deviceId = com.grofers.customerapp.common.preferences.PreferencesManager.get(
                Constants.DeviceInfoConstants.ANDROID_ID,
                com.grofers.customerapp.network.NetworkConstants.HeaderValues.DEFAULT_VALUE
            )
            header(
                com.grofers.customerapp.network.NetworkConstants.Headers.DEVICE_ID,
                deviceId
            )
    
            val cookie: String = PreferencesManager.get(
                NetworkConstants.Headers.COOKIE,
                NetworkConstants.HeaderValues.DEFAULT_VALUE
            )
            if (cookie.isNotEmpty()) header(NetworkConstants.Headers.COOKIE, cookie)
        }.build()
        
        val response = chain.proceed(modifiedRequest)
        
        val cookie = response.header(NetworkConstants.Headers.SET_COOKIE)
        cookie?.let {
            if (it.isNotEmpty()) {
                PreferencesManager.putStringNow(NetworkConstants.Headers.COOKIE, it)
            }
        }
        
        return response
    }
}