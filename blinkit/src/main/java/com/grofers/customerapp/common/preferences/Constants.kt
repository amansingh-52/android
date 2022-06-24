package com.grofers.customerapp.common.preferences

object Constants {

    object DeviceInfoConstants {

        const val IS_REGISTRATION_SERVICE_ON = "is_registration_service_on"

        const val DEVICE_INFO = "device_info"

        const val ANDROID_ID = "android_id"

        const val PLAY_STORE_USER_EMAIL = "play_store_user_email"

        const val ADV_ID = "adv_id"

        const val IP_ADDRESS = "ip_address"

        const val IS_LIMIT_ENABLED = "adv_track"

        const val REGISTRATION_ID = "registration_id"
    }

    object Common {
        const val DEFAULT_VALUE = ""

        const val DEFAULT_ATTR_INT = -1
        const val DEFAULT_ATTR_LONG = -1L
        const val DEFAULT_ATTR_STRING = "#-NA"

        const val CART_DEEPLINK = "grofers://cart"
        const val PAYMENT_DIALOG_PROGRESS_END = "payment_dialog_progress_end"

        const val LATITUDE = "lat"
        const val LONGITUDE = "lon"
        const val MAP_ADDRESS_SOURCE = "map_address_source"
        const val SEARCH_ADDRESS_CONFIG = "search_address_config"
    }

    object ProfileActionKeys {
        const val OPEN_MANAGE_PAYMENTS = "open_payments_settings"
    }
}