package com.grofers.customerapp.service.api

import java.util.*

object Constants {


    object GrofersApi {
        val URL = "web_url"
        const val SCHEME_APP = "android-app"
        const val SCHEME_HTTPS = "https"
        const val STAGE = "stage"

        const val API_STAGE = "api-consumer-stage.grofer.io"
        private const val API_PRE_2 = "preprodapi2.grofers.com"
        private const val API_LIVE = "api.grofers.com"
        const val API_LIVE_HTTP2 = "api2.grofers.com"

        const val API_PROXY = "13.232.154.66"
        const val PROXY_PORT = 8500
        val STAGE_API_OPTION_SET = HashSet(Arrays.asList(API_STAGE))
        val PROD_API_OPTION_SET = HashSet(Arrays.asList(API_LIVE, API_LIVE_HTTP2))

        const val QUERY_PARAM_ORDER_ID = "order_id"
        const val QUERY_PARAM_CART_ID = "cart_id"

        /**
         * The constant PATH_VERSION.
         */
        var PATH_VERSION = "v2"

        /**
         * The constant AUTHORITY.
         */
        var AUTHORITY = API_LIVE_HTTP2 // Actual URL that will be used to fetch data


        /**
         * The constant SCHEME.
         */
        var SCHEME = SCHEME_HTTPS

        var SCHEME_DELIMINATOR = "://"

        const val SCHEME_GROFERS = "grofers"

        const val AUTHORITY_MERCHANT = "merchant"

        /**
         * The constant QUERY_PARAM_LATITUDE.
         */
        const val QUERY_PARAM_LATITUDE = "lat" // MerchantSearch's Store Location

        /**
         * The constant QUERY_PARAM_LONGITUDE.
         */
        const val QUERY_PARAM_LONGITUDE = "lon" // MerchantSearch's Store Location

        /**
         * The constant QUERY_PARAM_LONGITUDE.
         */
        const val QUERY_PARAM_PLACE_ID = "place_id"

        /**
         * The constant QUERY_PARAM_FETCH_NEAREST_ADDRESS.
         */
        const val QUERY_PARAM_FETCH_NEAREST_ADDRESS = "fetch_nearest_addresses"

        const val PREV_LAT = "prev_lat"

        const val PREV_LON = "prev_lon"

        const val QUERY_PARAM_SUGGESTION_TYPE = "suggestion_type"

        const val QUERY_PARAM_SHOW = "show"

        /**
         * The constant QUERY_PARAM_NEXT.
         */
        const val QUERY_PARAM_NEXT = "next" // numbers for results to be fetched from server

        /**
         * The constant QUERY_PARAM_APP_VERSION.
         */
        const val QUERY_PARAM_APP_VERSION = "consumer_app_android_version"

        /**
         * The constant QUERY_PARAM_QUERY.
         */
        const val QUERY_PARAM_QUERY = "q"

        /**
         * The constant QUERY_PARAM_CATEGORY.
         */
        const val QUERY_PARAM_CATEGORY = "cat"

        /**
         * The constant QUERY_PARAM_LOCALITY.
         */
        const val QUERY_PARAM_LOCALITY = "loc_text"

        /**
         * The constant QUERY_PARAM_CITY.
         */
        const val QUERY_PARAM_CITY = "city"

        const val QUERY_PARAM_STORE_SELECTION = "store_selection"

        const val QUERY_TEMPLATE_VERSION = "template_version"

        /**
         * The constant IS_FIRST_LAUNCH.
         */
        const val IS_FIRST_LAUNCH = "is_first_launch"

        /**
         * The constant QUERY_PARAM_USER_ID.
         */
        const val QUERY_PARAM_USER_ID = "user_id"

        /**
         * The constant QUERY_PARAM_ADV_ID.
         */
        const val QUERY_PARAM_ADV_ID = "adv_id"

        /**
         * The constant QUERY_PARAM_PROVIDER.
         */
        const val QUERY_PARAM_PROVIDER = "provider"

        const val QUERY_PAYABLE_AMOUNT = "amount"

        const val QUERY_PARAM_LAST_VISIT = "offers_last_visit_ts"

        const val IS_LOCATION_CHANGED = "location_changed"

        /**
         * The constant PATH_ADDRESSES.
         */
        const val PATH_ADDRESSES_V3 = "v3/address"
        const val PATH_ADDRESSES_V4 = "v4/address"

        /**
         * The constant PATH_SERVICE_UPDATE.
         */
        const val PATH_SERVICE_UPDATE = "v2/services/consumerappupdate/"

        const val PATH_SECONDARY_DATA = "v2/services/secondary-data/"

        /**
         * The constant CART_ADDRESS.
         */
        const val CART_ADDRESS = "cart"

        const val PATH_RECOMMENDATIONS = "recommendations"

        const val PATH_SEARCH_WIDGET = "new_search/"

        const val PATH_OFFERS = "offers"

        const val PATH_SAVE_DEVICE_INFO = "v2/push_notifications/save_device_info/"

        const val PATH_DEEPLINK = "deeplink/"

        const val PATH_DEEPLINK_VERSION = "v2/search/deeplink/"

        const val PATH_ENDPOINT = "endpoint"

        /**
         * The constant QUERY_PARAM_CAT_ID.
         */
        const val QUERY_PARAM_VERSION = "version"

        const val QUERY_PARAM_FEED_VERSION = "template_version"

        const val QUERY_PARAM_CAT_ID = "category_id"

        const val QUERY_COLLECTION_ID = "collection_id"

        const val PATH_FEED = "feed/"
        const val ORDER_HISTORY_PATH = "v3/history/orders"
        const val ORDER_DETAIL_PATH = "v5/history/orders"
        const val QUERY_PARAM_CITY_NAME = "city_name"

        const val QUERY_EXPRESSION = "expr"

        const val QUERY_PARAM_TYPE = "type"
        const val QUERY_PARAM_TYPE_ID = "type_id"
        const val QUERY_PARAM_RESOURCE_ID = "resource_id"
        const val QUERY_PARAM_CAPACITY_TYPE = "capacity_type"
    
        const val PATH_PARAM_MERCHANT_ID = "merchant_id"

        /**
         * PDP API
         */

        const val PATH_PDP = "/v6/merchant/{merchant_id}/product/{product_id}?current_screen=pdp"

        const val PATH_PARAM_PRODUCT_ID = "product_id"
        /**
         * BROWSING API
         */
        const val PATH_LISTING = "v1/listing"
    
        const val PATH_LISTING_WIDGETS = "v1/listing/widgets"
        const val PATH_TRACK_ORDER_WIDGETS = "layout/crystal_track_order_page"

        const val QUERY_PARAM_L0_CAT = "l0_cat"
        const val QUERY_PARAM_L1_CAT = "l1_cat"
        const val QUERY_PARAM_CAT = "cat"
        const val QUERY_PARAM_COLLECTION_ID = "collection_id"
        const val CART_ID = "cart_id"

        const val STATIC_MERCHANT_ID = "31399"

        const val LAST_CHAT_TIMESTAMP = "last_chat_timestamp"

        const val FRONTEND_MERCHANT_ID = "frontend_merchant_id"

        const val MAX_SPAN = 12

        /**
         * The type Cart.
         */
        object Cart {
            /**
             * The constant CART_ID.
             */
            const val CART_ID = "cart_id"

            /**
             * The constant PATH_CART.
             */
            const val PATH_CART = "v5/carts"
            const val PATH_CART_WITH_CART_ID = "v5/carts/{cart_id}"
            const val PATH_PARAM_CART_ID = "cart_id"
            const val PATH_TEMPLATES = "document_templates"
            const val PATH_USER_DOCUMENTS = "user_documents"
            const val GC_USED = "gc_used"
            const val IS_EDITABLE = "is_editable"
            const val GC_CHANGED = "gc_change"
            const val PROMO_CODES = "promo_codes"
            const val PROMO_CHANGE = "promo_change"
            const val IS_PAY_BEFORE_DELIVERY = "is_pay_before_delivery"
            const val PAYMENT_INITIATOR = "payment_initiator"

            /**
             * The constant for Payments Endpoints.
             */
            const val GET_SDK_INIT = "v3/payments/zomato/generate_access_token/"
            const val GET_PAYMENT_HASH_DATA = "v2/get_payment_hash_data"
            const val GET_TXN_STATE = "v2/get_txn_state"

        }

        object Reorder {
            const val PATH_MERCHANTS = "merchants"
        }

        /**
         * The type Payment.
         */
        object Payment {
            /**
             * The constant PATH_PAYMENT.
             */
            const val PATH_PAYMENT = "v2/payment"
            const val GET_WALLET_BALANCE = "wallet_balance"
            const val PRE_AUTH = "pre_auth"
            const val DEBIT_WALLET = "debit_wallet"

            /**
             * The constant PATH_PAYU.
             */
            const val PATH_PAYU = "payu"

            /**
             * The constant PATH_PAYTM.
             */
            const val PATH_PAYTM = "paytm"

            /**
             * The constant PATH_PAYTM.
             */
            const val PATH_VALIDATE = "validate"

            /**
             * The constant PATH_CHECKSUM.
             */
            const val PATH_CHECKSUM = "checksum"

            /**
             * The constant PATH_MOB.
             */
            const val PATH_MOB = "mob"

            /**
             * The constant PATH_DELETE_CARD.
             */
            const val PATH_DELETE_CARD = "delete_card"
            const val PARAM_OTP = "otp"
        }

        /**
         * The type Tracking api.
         */
        object TrackingApi {
            /**
             * The constant PATH_TRACK.
             */
            const val PATH_TRACK = "track"
        }

        fun isLive(): Boolean {
            return if (AUTHORITY == API_LIVE || AUTHORITY == API_LIVE_HTTP2) true else false
        }

    }
}