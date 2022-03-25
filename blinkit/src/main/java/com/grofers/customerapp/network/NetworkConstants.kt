package com.grofers.customerapp.network

import android.os.Build
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object NetworkConstants {
    const val BLINKIT_TAG = "Blinkit"
    
    object Headers {
        const val SCREEN_DENSITY = "screen_density"
        const val SCREEN_DENSITY_NUM = "screen_density_num"
        
        const val DEVICE_ID = "device_id"
        const val REGISTRATION_ID = "registration_id"
        
        const val AUTH_KEY = "auth_key"
        const val REQUEST_KEY = "req_key"
        const val ACCESS_TOKEN = "access_token"
        
        const val APP_VERSION = "app_version"
        const val RN_BUNDLE_VERSION = "rn_bundle_version"
        const val VERSION_NAME = "version_name"
        
        const val APP_CLIENT = "app_client"
        const val APP_API_VERSION = "app_api_version"
        
        const val LATITUDE = "lat"
        const val LONGITUDE = "lon"
        
        const val ACCEPT = "Accept"
        const val CONTENT_TYPE = "Content-Type"
        
        const val COOKIE = "Cookie"
        const val SET_COOKIE = "Set-Cookie"
    }
    
    object HeaderValues {
        const val CLIENT_ID = "quick_delivery_sdk_android"
        
        const val DEFAULT_VALUE = ""
        
        const val REQUEST_KEY = "req_key"
        
        // TODO: REMOVE AND FIND BETTER WAY
        val APP_VERSION: Int = 80130301
        val APP_VERSION_STRING: String = APP_VERSION.toString()
        const val VERSION_STRING = "13.3.1"

//        val APP_VERSION: Int = BuildConfig.SDK_VERSION_CODE
//        val APP_VERSION_STRING: String = APP_VERSION.toString()
//        const val VERSION_STRING = BuildConfig.SDK_VERSION_NAME
        
        val APP_API_VERSION = Build.VERSION.SDK_INT.toString()
        
        const val APP_CLIENT_VALUE = "consumer_android"
        
        const val DEFAULT_API_END_POINT = "https://api2.grofers.com/"
        const val API_VERSION = ""
        const val SERVER_WITHOUT_VERSION = DEFAULT_API_END_POINT
        const val SERVER = SERVER_WITHOUT_VERSION + API_VERSION
        
        const val API_KEY = "***REMOVED***"
        
        const val LOGGING_ENABLED = true
        const val LOGGING_LEVEL = 3
        
        const val COOKIE_NAME = "forceserver"
        const val COOKIE_VALUE = "aa101"
        const val ENABLE_STAGING_COOKIE = false
        
        const val IS_BETA_VARIANT = false
        const val IS_BETA_ENABLED = false
        const val BETA_APP_VERSION = 0
        
        const val TIMEOUT = 30L
        
        const val IS_SSL_PINNING_ENABLED = false
        
        const val APPLICATION_JSON = "application/json"
        
        // TODO change marketType
        val SOURCE = try {
            "&source=" + "marketType" + "&version=" + Build.VERSION.RELEASE +
                    "&device_manufacturer=" + URLEncoder.encode(
                Build.MANUFACTURER,
                StandardCharsets.UTF_8.name()
            ) + "&device_brand=" + URLEncoder.encode(
                Build.BRAND,
                StandardCharsets.UTF_8.name()
            ) + "&device_model=" + URLEncoder.encode(
                Build.MODEL, StandardCharsets.UTF_8.name()
            )
        } catch (e: Exception) {
            "&source=" + "marketType" + "&version=" + Build.VERSION.RELEASE
        }
    }
}