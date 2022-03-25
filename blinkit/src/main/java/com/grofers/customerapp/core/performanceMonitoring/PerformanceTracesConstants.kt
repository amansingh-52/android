package com.grofers.customerapp.performanceMonitoring

object PerformanceTracesConstants {
    const val APPLICATION_ON_CREATE = "application_on_create"
    const val APP_LAUNCH_TO_FEED_RENDER = "app_launch_to_feed_render"
    const val APP_LAUNCH_TO_SPLASH_COMPLETE = "app_launch_to_splash_complete"
    const val APP_LAUNCH_TO_CONFIG_RESPONSE = "app_launch_to_config_response"
    const val CONFIG_CALL_START_TO_FETCH = "config_call_start_to_fetch"
    const val DEVICE_LOCATION_START_TO_FETCH = "device_location_start_to_fetch"
    const val REACT_CONTEXT_INIT = "react_context_init"
    const val PRIMARY_CONFIG_SYNC = "primary_config_sync"
    const val FIREBASE_CONFIG_SYNC = "firebase_config_sync"
    const val USER_DETAILS_SYNC = "user_details_sync"
    const val AVAILABLE_UPI_APPS_RESPONSE = "available_upi_apps_response"
    const val JUSPAY_SDK_INITIATED = "juspay_sdk_initiated"
    const val JUSPAY_REFRESH_WALLET = "juspay_refresh_wallet"
    const val JUSPAY_SDK_USER_INTERACTION_TIME = "juspay_sdk_user_interaction_time"
}

object PerformanceTracesCustomAttributeKeys {
    const val USER_TYPE = "user_type"
}

object PerformanceTracesCustomAttributeValues {
    // User Types Values
    const val OLD_USER = "Old User"
    const val NEW_USER = "New User"
}