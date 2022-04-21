package com.grofers.customerapp.common.preferences

object Constants {

    object SharedPrefsKeys {

        const val SESSION_KEY = "session_key"

        const val HAS_ASKED_BEFORE = "has_asked_before"

        const val POPUP_SESSION_TIME = "popup_session_time"

        const val CUSTOM_STORAGE_PERM_SESSION = "custom_storage_permission_dialog_session"

        const val SHOW_SYSTEM_PERMISSION_LAUNCH_DIALOG = "show_system_perm_launch_dialog"

        const val DIALOG_PRIORITY_LAST_SEEN = "dialog_priority_last_seen"

        const val SENT_TOKEN_TO_SERVER = "sent_token_to_server"

        const val FETCH_NOTIFICATIONS_SINCE = "fetch _notifications_since"
        const val CDN_BASE_URL = "cdn_base_url"
        const val CDN_BUCKET = "cdn_bucket"
        const val VERIFICATION_NUMBER = "verification_number"
        const val HELPLINE = "helpline"
        const val CITIES_STRING = "cities_string"
        const val SHOW_ONBOARDING = "show_onboarding"
        const val API_AUTHORITY = "api_authority"
        const val API_SCHEME = "api_scheme"
        const val API_TUNNEL_HOST = "api_tunnel_host"
        const val API_MFT_HOST = "api_mft_host"
        const val LAST_TIME_POPUP_SHOWN = "last_popup_time"
        const val SHOW_WRITE_TO_US = "show_write_to_us"
        const val PRODUCT_POPUPS = "product_popups"
        const val OFFER_ZONE_LAST_VISIT_TS = "offer_zone_last_visit_ts"
        const val AFTER_UPDATE_NEW_LAUNCH_TIME = "new_launch_time_after_update"
        const val ABOUT_THIS_RELEASE_SESSION_TIME = "about_this_release_session_time"
        const val SHOW_CHAT_WITH_US = "show_chat_with_us"
        const val IS_PERMISSION_DIALOG_SHOWN = "is_permission_dialog_shown"
        const val IS_PROXY_ON = "is_proxy_on"
        const val IS_CONTACT_SYNCED = "is_contact_synced"
        const val IS_EMAIL_SYNCED = "is_email_synced"
        const val SEEN_FREE_STORE = "seen_free_store"
        const val SEEN_NAV_ITEM_PREFIX = "seen_nav_item_"
        const val ANDROID = "android"
        const val GRIEVANCES = "grievances"

        /**
         * Min Delivery overlay related prefs keys.
         */
        const val REORDER_ELIGIBLE = "reorder_eligible"

        const val IS_MIN_ORDER_POPUP_DISMISSED = "is_min_order_popup_dismissed"

        const val APP_CITY = "app_city"

        const val SOURCE_FAQ = "fromFAQ"

        const val PREFERRED_ADD_ID_FOR_CHECKOUT = "add_id_for_checkout"

        const val LAST_SAVED_VERSION_NUMBER = "last_saved_version_number"

        const val SHOW_IN_APP_OPTION = "show_in_app_view_details_option"

        /**
         * The constant CURRENT_ADDRESS.
         */
        const val CURRENT_ADDRESS = "current_address"

        /**
         * The constant LOCALITY.
         */
        const val LOCALITY = "locality"

        /**
         * The constant LOCALITY.
         */
        const val CITY = "city"

        /**
         * The constant LATITUDE.
         */
        const val LATITUDE = "latitude"

        /**
         * The constant LATITUDE_TEMP.
         */
        const val LATITUDE_TEMP = "latitudetemp"

        /**
         * The constant LONGITUDE.
         */
        const val LONGITUDE = "longitude"

        const val LOCALITY_EDGE = "locality_edge"

        /**
         * The constant LONGITUDE_TEMP.
         */
        const val LONGITUDE_TEMP = "longitudetemp"

        /**
         * The constant LOCATION_SOURCE.
         */
        const val LOCATION_SOURCE = "location_source"

        /**
         * The constant USER_PHONE.
         */
        const val USER_PHONE = "cell"

        const val IS_BABA = "is_baba"

        const val USER_WALLET_PREF_PHONE = "one_tap_pref_number"

        /**
         * The constant STARTED_FIRST_TIME.
         */
        const val IS_SESSION_START = "is_session_start" //to read unique session

        /**
         * The constant ORDER_ID.
         */
        const val ORDER_ID = "orderid"

        /**
         * The constant USER_EMAIL.
         */
        const val USER_EMAIL = "email"

        /**
         * The constant USER_ID
         */
        const val USER_ID = "user_id"

        const val PREVIOUS_ADDRESS_ID = "prev_address_id"

        /**
         * The constant AUTH_KEY.
         */
        const val FEED_INFO_DIALOG = "feed_info_dialog"

        /**
         * The constant AUTH_KEY.
         */
        const val AUTH_KEY = "auth_key"

        const val LOCALITY_TOOLTIP_SHOWN = "loc_tool_tip_shown"

        const val SHOULD_SHOW_TOOL_TIP = "should_show_tooltip"

        const val APP_RUNS_COUNT = "app_runs"

        const val ORDER_CLICKED = "order_clicked"

        /**
         * The constant REGISTRATION_ID.
         */
        const val REGISTRATION_ID = "registration_id"

        /**
         * The constant ACCESS_TOKEN.
         */
        const val ACCESS_TOKEN = "access_token"

        /**
         * The constant WALLET_ID
         */
        const val WALLET_ID = "wallet_id"

        /**
         * The constant USER_IMAGE.
         */
        const val USER_IMAGE = "user_image"

        /**
         * The constant USER_NAME.
         */
        const val USER_NAME = "user_name"

        /**
         * The constant COUPON_CODE.
         */
        const val COUPON_CODE = "coupon_code"

        /**
         * The constant SCHEDULED_TIME.
         */
        const val SCHEDULED_TIME = "user_scheduled_time"

        const val IS_LOCATION_CHANGED = "location_changed"

        const val SHOW_CALL_US = "show_call_us"

        const val LOCATION_CHANGED_RADIUS = "loc_radius"

        const val LOC_CHANGED_POPUP_TIME = "loc_change_time"

        const val LOC_CHANGED_POPUP_INTERVAL = "loc_change_interval"

        /* If Cart contains any Undelivered Orders */
        const val ORDERS_STATUS = "orders_status"

        const val SEARCH_HISTORY = "search_history"

        const val LAST_CHAT_TIMESTAMP = "last_chat_timestamp"

        const val REACT_APP_KEYS = "react_app_keys"

        const val IS_STORAGE_DENIED_BEFORE = "is_storage_denied_before"

        const val LAST_INDEXED_TIMESTAMP = "last_indexed_timestamp"

        const val SESSION_CART_START_TIMESTAMP = "session_cart_start_timestamp"

        const val SESSION_APP_LAUNCH_TIMESTAMP = "session_app_launch_timestamp"

        const val SESSION_APP_LENGTH_TIMER_SEC = "session_app_length_timer_sec"

        const val HAS_USER_RATED_ON_PLAYSTORE = "has_user_rated_on_playstore"

        const val APP_LAUNCH_COUNT = "app_launch_count"

        const val SHOW_RATE_US_ON_HOME_PAGE = "show_rate_us_on_home_page"

        const val LAST_LAUNCH_TIMESTAMP = "last_launch_timestamp"

        const val APP_RATING_DENIED_TIMESTAMP = "app_rating_denied_timestamp"

        const val CITY_ID = "city_id"

        const val SHOW_PRODUCT_RECOMMENDATION = "show_product_recommendation"

        const val SHOW_PRODUCT_GROUP_SHARING = "show_product_group_sharing"

        const val LAST_AUTO_ADDITION_PRODUCT_HASH = "last_auto_addition_hash"

        const val SBC_PROMPT_SHOWN = "sbc_prompt_shown"

        const val SHARE_TUTORIAL_SHOWN_ORDER_DETAILS = "share_tutorial_shown_order_details"

        const val DEAL_SHARED_PREFIX = "deal_shared_"

        const val REFERRAL_ID = "referral_id"

        const val ORDER_RELATED_QUERIES_SUPPORT_URL = "order_related_query_url"

        const val GENERAL_QUERY_SUPPORT_URL = "general_query_url"

        const val DEAL_PRODUCT_PREFIX = "deal_product_"

        const val ACQUIRE_SOURCE = "acquire_source"

        const val ACQUIRE_CAMPAIGN = "acquire_campaign"

        const val ACQUIRE_MEDIUM = "acquire_medium"

        const val OVERRIDDEN_DEVICE_ID = "overidden_device_id"

        const val IS_GROFER_REWARDS_ENABLED = "is_grofer_rewards_enabled"

        const val IS_HOW_WINWIN_WORKS_SHOWN = "is_how_winwin_works_shown"

        const val WINWIN_REWARD_CLAIMED_PREFIX = "winwin_reward_claimed"

        const val RECOMMENDEDATION_HINT_SHOWN = "recommendation_hint_shown"

        const val RN_BUNDLE_VERSION_NAME = "rn_bundle_version"

        const val RN_BUNDLE_VERSION_CODE = "rn_bundle_version_code"

        const val AR_INFOGRAPHIC_SHOWN = "ar_infographic_shown"

        const val AUTO_RENEWAL_OPTED_IN = "auto_renewal_opted_in"

        const val TRENDING_SEARCHES = "trending_searches"

        const val ATC_CART_ANIMATION_COUNT = "atc_cart_animation_count"

        const val PRODUCT_ADD_TO_CART_IMAGE_ANIMATION = "product_add_to_cart_image_animation"

        const val FASTER_DELIVERY_MODAL_SHOWN = "faster_delivery_modal_shown"

        const val ADDRESS_LABEL = "address_label"

        const val BACKEND_ANALYTICS_PROPERTIES = "backend_analytics_properties"

        const val LAST_ORDER_ID = "last_order_id"

        const val IS_LEAK_CANARY_ENABLED = "is_leak_canary_enabled"
    }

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