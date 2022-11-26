package com.grofers.customerapp.common.models.application

enum class FetchConfigState {
    APP_LAUNCH_WITH_GPS_ON,
    APP_LAUNCH_WITH_PREVIOUS_LOCATION,
    MANUAL_LOCATION_UPDATE,
    PROFILE_LOGIN,
    LOGOUT,
    ERRORED_RETRY,
    ONBOARDING_LOGIN,
    ONBOARDING_LOCATION
}
