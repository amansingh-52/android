package com.grofers.customerapp.common

import androidx.annotation.StringDef

class EventConstants {

    /**
     * make sure to add event schema in molde (https://github.com/grofers/molde) when adding a new event
     */
    object Name {

        private const val VIEWED_SUFFIX = " Viewed"
        private const val ADDED_SUFFIX = " Added"
        private const val REMOVED_SUFFIX = " Removed"
        private const val CLOSED_SUFFIX = " Closed"
        const val CLICKED_SUFFIX = " Clicked"
        const val VISIT_SUFFIX = " Visit"

        //core
        const val APP_LAUNCH = "App Launch"
        const val REACT_FRAGMENT_INIT = "React Fragment Initialized"
        const val MODAL = "Modal"

        // Phone number verification
        const val PHONE_NUMBER_ENTERED = "Phone Number Entered"
        const val OTP_ENTERED = "OTP Entered"
        const val OTP_RESEND = "OTP Resend"

        // core ordering
        const val PRODUCT_CLICKED = "Product$CLICKED_SUFFIX"
        const val PRODUCT_VIEWED = "Product$VIEWED_SUFFIX"
        const val PRODUCT_ADDED = "Product$ADDED_SUFFIX"
        const val INVENTORY_LIMIT_REACHED = "Inventory Limit Reached"
        const val PRODUCT_REMOVED = "Product$REMOVED_SUFFIX"
        const val DELIVERY_SLOT_CHANGED = "Delivery Slot Changed"
        const val CHECKOUT_STARTED = "Checkout Started"
        const val CHECKOUT_STEP_VIEWED = "Checkout Step$VIEWED_SUFFIX"
        const val CHECKOUT_STEP_COMPLETED = "Checkout Step Completed"
        const val PAYMENT_INFO_ENTERED = "Payment Info Entered"
        const val PAYMENT_FAILED = "Payment Failed"
        const val ORDER_CANCEL_CLICKED = "Order Cancel$CLICKED_SUFFIX"
        const val INFO_ICON_CLICKED = "Info Icon$CLICKED_SUFFIX"
        const val ITEMS_OUT_OF_STOCK = "Items Out Of Stock"
        const val ORDER_ACKNOWLEDGED = "Order Acknowledged"
        const val SBC_PRICE_INFO_CLICKED = "Sbc Price Info".plus(CLICKED_SUFFIX)
        const val NEED_FASTER_DELIVERY_CLICKED_ADT = "Need Faster Delivery".plus(CLICKED_SUFFIX)
        const val ENTER_ADDRESS_DETAILS = "Enter Address Details"
        const val DELIVERY_ADDRESS_CHANGED = "Delivery Address Changed"


        // coupons
        const val COUPON_ENTERED = "Coupon Entered"
        const val COUPON_APPLIED = "Coupon Applied"
        const val COUPON_DENIED = "Coupon Denied"
        const val COUPON_REMOVED = "Coupon$REMOVED_SUFFIX"

        // browsing
        const val VOICE_SEARCH_CLICKED = "Voice Search$CLICKED_SUFFIX"
        const val VOICE_SEARCH_COMPLETED = "Voice Search Completed"
        const val PRODUCT_SEARCHED = "Product Searched"
        const val PRODUCT_LIST_VIEWED = "Product List$VIEWED_SUFFIX"
        const val SEARCH_RESULTS_VIEWED = "Search Results$VIEWED_SUFFIX"
        const val SEARCH_RESULTS_FILTERED = "Search Results Filtered"
        const val STATIC_BANNER_CLICKED = "Static Banner$CLICKED_SUFFIX"
        const val PROMOTIONAL_CAROUSEL_BANNER = "Promotional Carousel Banner"
        const val PROMOTIONAL_CAROUSEL_BANNER_CLICKED = PROMOTIONAL_CAROUSEL_BANNER + CLICKED_SUFFIX
        const val PROMOTIONAL_CAROUSEL = "Promotional Carousel"
        const val RELATED_KEYWORDS_CLICKED = "Related Keywords$CLICKED_SUFFIX"
        const val CROSS_BUTTON_CLICKED = "Cross Button$CLICKED_SUFFIX"
        const val FILTERS_CTA_VIEWED = "Filters Cta$VIEWED_SUFFIX"
        const val CLEVERTAP_NOTIFICATION_VIEWED = "Clevertap Notification"
        const val CLEVERTAP_NOTIFICATION_CLICKED = "Clevertap Notification$CLICKED_SUFFIX"
        const val NOTIFICATION_VIEWED = "Notification$VIEWED_SUFFIX"
        const val NOTIFICATION_CLICKED = "Notification$CLICKED_SUFFIX"

        // InApp updates Dialog
        const val IN_APP_UPDATE_DIALOG_CLICK = "In App Update Click"
        const val IN_APP_UPDATE_DIALOG_SHOWN = "In App Update Shown"
        const val IN_APP_UPDATE_FAILED = "In App Update Failed"

        // product details
        const val PRODUCT_BADGE_CLICKED = "Product Badge$CLICKED_SUFFIX"

        //Switch To Save Strip
        const val STS_CLICKED = "STS Strip$CLICKED_SUFFIX"

        //NotifyMe
        const val NOTIFY_CLICKED = "Notify Me$CLICKED_SUFFIX"

        // Map
        const val MAP_PAGE_PIN_SHIFTED: String = "Map Pin Shifted"
        const val GET_CURRENT_LOCATION_CLICKED = "Get Current Location$CLICKED_SUFFIX"

        // bottom strip
        const val BOTTOM_STRIP_CLICKED = "Bottom Strip$CLICKED_SUFFIX"

        // know more
        const val KNOW_MORE_CLICKED = "Know More$CLICKED_SUFFIX"

        //Membership status change in cart
        const val SBC_MEMBERSHIP_STATUS_CHANGED = "SBC Membership Status Changed"

        // Skip the intro screen video
        const val INTRO_VIDEO_SKIP_BUTTON_CLICKED= "Intro Video Skip Button$CLICKED_SUFFIX"

        const val NON_SERVICEABLE_SCREEN_SHOWN = "Non Serviceable Screen Shown"

        const val NOTIFICATION_CHANNEL_PREFERENCE= "Notification Channel Preference"

        const val HTTP_ERROR = "Http Error"

        const val ERROR_STATE_EVENT = "Error State Event"

        const val DELIVERY_FEEDBACK_SUBMITTED = "Delivery Feedback Submitted"

        const val SHARE_CTA_CLICKED = "Share CTA$CLICKED_SUFFIX"

        object View {
            const val STS_STRIP = "STS Strip"
            const val NOTIFY_ME = "Notify Me"
            const val BOTTOM_STRIP = "Bottom Strip"
            const val KNOW_MORE = "Know More"
            const val SBC_TRIAL_PRODUCT = "Sbc Trial Product"
            const val DELIVERY_FEEDBACK_DIALOG = "Delivery Feedback Dialog"
        }

        // Permissions
        const val APP_PERMISSION_CLICKED = "App Permission Clicked"

        const val EMAIL_CONSENT_GRANTED = "Email Consent Granted"

        const val PAYMENT_OPTIONS_CLICK = "Payment Options${CLICKED_SUFFIX}"

        const val SIMPL_PAY_LATER_CLICKED = "Simpl Pay Later${CLICKED_SUFFIX}"

        const val LOCATION_CHANGED = "Location Changed"

        const val LOCATION_SELECTED = "Location Selected"

        const val SUPPORT_REQUEST_CLICKED = "Support Request${CLICKED_SUFFIX}"
        const val SUPPORT_OPTION_CLICKED = "Support Option${CLICKED_SUFFIX}"

        const val PICK_LOCALITY_CLICKED = "Pick Locality${CLICKED_SUFFIX}"
        const val CONFIRM_LOCATION_CLICKED = "Confirm Location${CLICKED_SUFFIX}"
        const val ADD_ADDRESS_CLICKED = "Add Address${CLICKED_SUFFIX}"
        const val CHANGE_LOCATION_CLICKED = "Change Location${CLICKED_SUFFIX}"

        const val JUSPAY_INIT_DELAYED = "Juspay Init Delayed"
        const val JUSPAY_SDK_NOT_FOUND = "Juspay SDK Not Found"
        const val JUSPAY_SDK_INITIATED = "Juspay SDK Initiated"
        const val JUSPAY_SDK_CALLBACK_RECEIVED = "Juspay SDK Callback Received"
        const val DEVICE_LOCATION_FETCHED = "Device Location Fetched"

        const val DEEPLINK_FIRED = "Deeplink Fired"
    }

    object Key {

        object Global {
            // user
            const val USER_ID = "user_id"
            const val PHONE = "phone"
            const val EMAIL = "email"

            // session
            const val SESSION_UUID = "session_uuid"
            const val SESSION_LAUNCH_SOURCE = "session_launch_source"

            // acquisition
            const val INSTALL_SOURCE = "install_source"
            const val INSTALL_CAMPAIGN = "install_campaign"
            const val INSTALL_MEDIUM = "install_medium"

            // Frontend Properties
            const val CART_ID = "cart_id"
            const val RN_BUNDLE_VERSION = "rn_bundle_version"
            const val APP_VERSION = "app_version"
            const val ORDER_STATE = "order_state"

            // Backend Properties
            const val CITY_NAME = "city_name"
            const val ERROR_TYPE = "error_type"
            const val ERRORED_API_URL = "errored_api_url"
            const val API_EXCEPTION = "api_exception"
        }

        object Prefix {
            const val LAST = "last_"
            const val SUB = "sub_"
            const val CHILD = "child_"
        }

        object Clevertap {
            const val CAMPAIGN_ID = "campaign_id"
            const val NOTIFICATION_TYPE = "notification_type"
        }

        //membership added/removed related
        const val STATUS = "status"

        // Delivery feedback dialog related
        const val RATING = "rating"
        const val POPUP_VARIATION = "popup_variation"
        const val DELIVERY_TYPE = "delivery_type"


        // core widget related
        const val WIDGET_POSITION = "widget_position"
        const val WIDGET_NAME = "widget_name"
        const val WIDGET_ID = "widget_id"
        const val WIDGET_REVISION_ID = "widget_revision_id"
        const val WIDGET_VARIATION_ID = "widget_variation_id"
        const val WIDGET_TITLE = "widget_title"
        const val WIDGET_LAYOUT_ID = "widget_layout_id"
        const val WIDGET_IMPRESSION_COUNT = "widget_impression_count"

        // core page related
        const val PAGE_VISIT_ID = "page_visit_id"
        const val PAGE_ID = "page_id"
        const val PAGE_NAME = "page_name"
        const val PAGE_TITLE = "page_title"
        const val PAGE_VARIATION_ID = "page_variation_id"
        const val PAGE_REVISION_ID = "page_revision_id"
        const val PAGE_LAYOUT_ID = "page_layout_id"

        // page entry source related
        const val ENTRY_SOURCE_NAME = "entry_source_name"
        const val ENTRY_SOURCE_TITLE = "entry_source_title"
        const val ENTRY_SOURCE_ID = "entry_source_id"
        const val ENTRY_SOURCE_REVISION_ID = "entry_source_revision_id"
        const val ENTRY_SOURCE_VARIATION_ID = "entry_source_variation_id"
        const val ENTRY_SOURCE_POSITION = "entry_source_position"
        const val ENTRY_SOURCE_CHILD_NAME = "entry_source_child_name"
        const val ENTRY_SOURCE_CHILD_TITLE = "entry_source_child_title"
        const val ENTRY_SOURCE_CHILD_ID = "entry_source_child_id"
        const val ENTRY_SOURCE_CHILD_REVISION_ID = "entry_source_child_revision_id"
        const val ENTRY_SOURCE_CHILD_VARIATION_ID = "entry_source_child_variation_id"
        const val ENTRY_SOURCE_CHILD_POSITION = "entry_source_child_position"

        // search related event keys
        const val SEARCH_INPUT_KEYWORD = "search_input_keyword"
        const val SEARCH_ACTUAL_KEYWORD = "search_actual_keyword"
        const val SEARCH_KEYWORD_TYPE = "search_keyword_type"
        const val SEARCH_KEYWORD_PARENT = "search_keyword_parent"
        const val KEYWORD = "keyword"
        const val INDEX = "index"

        /**
         * Input method through which a text was input eg. keyboard, voice
         */
        const val SEARCH_INPUT_METHOD = "search_input_method"

        /** product position of the product being viewed or clicked */
        const val PRODUCT_POSITION = "product_position"

        /** PID of the product being viewed. This is a number in our systems. */
        const val PRODUCT_ID = "product_id"

        /** PNAME of the product being viewed. This is a String in our systems. */
        const val PRODUCT_NAME = "product_name"


        /** Type id of the product being viewed. This is a number in our systems. */
        const val TYPE_ID = "type_id"

        /** L0 Category of the product */
        const val L0_CATEGORY = "l0_category"

        /** L1 Category of the product */
        const val L1_CATEGORY = "l1_category"

        /** L2 Category of the product */
        const val L2_CATEGORY = "l2_category"

        /** Category of the product */
        const val CATEGORY_NAME = "category_name"

        /** PType of the product */
        const val PTYPE = "ptype"

        /** Name of the product being viewed */
        const val NAME = "name"

        /** Brand associated with the product */
        const val BRAND = "brand"

        /** Selling Price of the product */
        const val PRICE = "price"

        /** SBC Price of the product */
        const val SBC_PRICE = "sbc_price"

        /** Maximum Retail Price of the product */
        const val MRP = "mrp"

        /** Quantity of a product */
        const val QUANTITY = "quantity"

        /** inventory_limit of a product */
        const val MAX_INVENTORY_LIMIT = "inventory_limit"

        /** Currency of the transaction */
        const val CURRENCY = "currency"

        /** was product added automatically */
        const val IS_AUTO_ADDED = "is_auto_added"

        /** URL of the Product Details Page (PDP) */
        const val URL = "url"

        /** Image URL of the product */
        const val IMAGE_URL = "image_url"

        /** ID of the current cart to which the products are being added */
        const val CART_ID = "cart_id"

        /** ID of the order */
        const val ORDER_ID = "order_id"

        /** merchant id, only to be used for old orders */
        const val MERCHANT_ID = "merchant_id"

        const val MERCHANT_NAME = "merchant_name"

        /** Total value of items present in the cart */
        const val CART_VALUE = "cart_value"

        /** Total items present in the cart */
        const val ITEMS_IN_CART = "items_in_cart"

        /** Delivery Time of that product */
        const val DELAYED_DELIVERY_TIME = "delayed_delivery_time"

        const val DELIVERY_TIME = "delivery_time"

        /** Products list which are associated with event @see ProductEventModel */
        const val PRODUCTS = "products"

        /** Total Cost of the order before GC or OC. Includes product price add delivery cost minus discounts (coupons). */
        const val TOTAL_PRICE = "total"

        /** Delivery fee associated with the transaction.
         * (Use cases:
         * SBC Free Delivery: Will be zero for SBC Free Delivery
         * Edit Cart)
         */
        const val SHIPPING_FEE = "shipping"

        /** Total discount associated with the transaction (Products Discount + Club member discount + Coupon Discount) */
        const val DISCOUNT = "discount"

        /** This is to indicate if the customer already has an address present while on ADT page. */
        const val ADDRESS_PRESENT = "is_address_present"

        /** Date of the default selected slot in the format DD-MM-YYYY. */
        const val DEFAULT_SELECTED_SLOT_DATE = "default_selected_slot_date"

        /** Time of the default slot available */
        const val DEFAULT_SLOT_TIME = "default_slot_time"

        /** Cashback for the default slot available */
        const val DEFAULT_SLOT_CASHBACK = "default_slot_cashback"

        /** Date of the earliest slot available in the format DD-MM-YYYY. */
        const val EARLIEST_SLOT_DATE = "earliest_slot_date"

        /** Time of the earliest slot available */
        const val EARLIEST_SLOT_TIME = "earliest_slot_time"

        /** Cashback for the earliest slot available */
        const val EARLIEST_SLOT_CASHBACK = "earliest_slot_cashback"

        /** Time to the default delivery slot available */
        const val TIME_TO_DEFAULT_DELIVERY_SLOT = "time_to_default_delivery_slot"

        /** Delta hours of earliest delayed slot from the earliest default slot*/
        const val DELAYED_DELIVERY_TIME_DELTA_HOURS = "delayed_delivery_time_delta_hours"

        /** This field is to identify which step in the checkout process is being viewed right now. Having it as a string would make it intuitive for the user. */
        const val CHECKOUT_STEP = "step"

        /** Specify the payment method selected by the customer. */
        const val PAYMENT_METHOD = "payment_method"

        /** Specify the payment method selected by default. */
        const val DEFAULT_PAYMENT_METHOD = "default_payment_method"

        /** Total amount during checkout step */
        const val TOTAL_AMOUNT = "total_amount"

        /** Payable amount during checkout step */
        const val PAYABLE_AMOUNT = "payable_amount"

        /** Specify the payment provider. */
        const val PAYMENT_PROVIDER = "payment_provider"

        /**
         * The delta number of hours between the new and old slot
         * Positive value indicates that a later slot is selected.
         * Negative value indicates that an earlier slot is selected.
         */
        const val SLOT_MOVED_DELTA = "slot_moved_delta"

        /**
         * Date in the format DD-MM-YYYY
         */
        const val SLOT_DATE = "slot_date"

        /**
         * Time range of the selected slot (Example: 10AM - 1PM)
         */
        const val SLOT_TIME = "slot_time"

        /**
         * This field has 2 uses:
         * Indicate if the selected slot has some cashback running
         * Indicate if the selected slot is a chargeable slot
         * Positive value indicates a charge, Negative value indicates a cashback on the slot.
         */
        const val SLOT_AMOUNT = "slot_amount"

        /**
         * This field is to identify what is the type of the slot that was selected
         */
        const val SLOT_TYPE = "slot_type"

        /**
         * This field is to identify what is the type of the earliest slot
         */
        const val EARLIEST_SLOT_TYPE = "earliest_slot_type"

        /**
         * This field is to identify what is the type of the default slot
         */
        const val DEFAULT_SLOT_TYPE = "default_slot_type"

        /** Type of the coupon code. (eg. discount, cashback_gc, cashback_oc) */
        const val COUPON_TYPE = "coupon_type"

        /** Coupon code text entered by the user. */
        const val COUPON_CODE = "coupon_code"

        /** Amount of the cashback or discount offered. */
        const val COUPON_VALUE = "value"

        /** Reason of failure of the coupon. */
        const val COUPON_REASON = "reason"

        /** Query searched by the user. */
        const val QUERY = "query"

        /** Name of the collection being displayed. */
        const val COLLECTION_NAME = "collection_name"

        /** Id of the collection being displayed. */
        const val COLLECTION_ID = "collection_id"

        /** Query searched by the user. */
        const val FILTER = "filter"

        /** Query searched by the user. */
        const val SEARCH_INDEX_OF_SUGGESTION = "search_suggestion_index"

        /** Query searched by the user. */
        const val SEARCH_RESULT_COUNT = "search_result_count"

        /** Information regarding type of search done, sent from backend */
        const val SEARCH_CONTEXT = "search_context"

        /** Extra information to identify a widget/view on a page for a click/action event**/
        const val EVENT_SOURCE_IDENTIFIER = "event_source_identifier"

        /** Unique Readable Identifier of click on a page**/
        const val CLICK_SOURCE = "click_source"

        const val SEARCH_STRING = "search_string"

        const val SEARCH_RESULT_SELECTED = "search_result_selected"

        const val SEARCH_SELECTION_LOC_TYPE = "search_selected_location_type"

        const val ADDRESS_ID = "address_id"

        const val IS_MAP_PIN_SHIFTED = "is_map_pin_shifted"

        const val LOCATION_SELECTED = "location_selected"

        const val SEARCH_INDEX = "search_index_selected"

        const val UNIQUE_SKUS_IN_CART = "unique_skus_in_cart"

        const val CURRENT_CART_SAVINGS = "current_cart_savings"

        const val PACKAGING_CHARGE = "packaging_charge"

        const val TIP_ADDED = "tip_added"

        const val TITLE = "title"

        const val CTA_TEXT = "cta_text"

        const val CTA_TYPE = "cta_type"

        const val SHIPMENT_ID = "shipment_id"

        const val SHIPMENT_TYPE = "shipment_type"

        const val SAVED_ADDRESSES_COUNT = "saved_addresses_count"

        const val EARLIEST_SLOT_DAY = "earliest_slot_day"

        const val EARLIEST_SLOT_CHARGE = "earliest_slot_charge"

        const val DEFAULT_SLOT_DATE = "default_slot_date"

        const val SLOT_AMOUNT_DELTA = "slot_amount_delta"

        const val DEFAULT_SLOT_AMOUNT = "default_slot_amount"

        const val EARLIEST_SLOT_AMOUNT = "earliest_slot_amount"

        /** Currently displaying tab like All, Trending etc */
        const val DISPLAY_TAB_NAME = "display_tab_name"

        /** When user enters phone number on loigin page **/
        const val PHONE_NUMBER = "phone_number"

        /** For grofers login it will be 'default', for 'PayTM' and 'Mobikiwick' it's the name **/
        const val LOGIN_TYPE = "login_type"

        /** If the otp is sent to mobile is auto detected or not.**/
        const val OTP_AUTO_DETECT = "otp_auto_detect"

        /** The amount of money user has saved in this order **/
        const val SAVINGS_VALUE = "savings_value"

        /** List of productid's**/
        const val PRODUCT_IDS = "product_ids"

        /** Number of products displayed after clicking on switch to save strip.**/
        const val NUM_OPTION = "num_option"

        /** If the ATC has happened from the products displayed in STS strip.**/
        const val STS_PRODUCT = "sts_product"

        /** Product Badge type **/
        const val BADGE_TYPE = "badge_type"

        /** Subtitle of the banner **/
        const val SUBTITLE = "subtitle"

        /** Enabled Features **/
        const val ENABLED_FEATURES_APP_LEVEL = "segment_enabled_features"

        const val NUM_STOCKED_OUT_ITEMS = "num_stocked_out_items"

        const val UNIQUE_PRODUCTS_OUT_OF_STOCK = "unique_products_out_of_stock"

        const val OOS_PID_LIST = "oos_pid_list"

        const val PRODUCTS_WITH_RECOMMENDATIONS = "products_with_recommendations"

        const val POST_CHANGE_LATITUDE = "post_change_latitude"

        const val POST_CHANGE_LONGITUDE = "post_change_longitude"

        const val LOCATION_UPDATE_TYPE = "location_update_type"

        const val LOCATION_FETCH_ACCURACY = "location_fetch_accuracy"

        const val LOCATION_FETCH_ALTITUDE = "location_fetch_altitude"

        /** To know whether the list contains the delayed delayed badge or not **/
        const val CONTAINS_DELAYED_DELIVERY = "contains_delayed_delivery"

        // App Permission
        const val TYPE = "type"

        const val ADDRESS = "address"

        const val USER_CONSENT_EMAIL = "user_consent_email"

        const val PAYMENT_OPTION = "payment_option"

        const val PAYMENT_OFFER_COUNT = "payment_offer_count"

        const val IS_LINKED = "is_linked"

        const val IS_ELIGIBLE = "is_eligible"

        // Locality
        const val CHANGE_TYPE = "change_type"

        const val OLD_LOCALITY = "old_locality"

        const val OLD_CITY = "old_city"

        const val NEW_LOCALITY = "new_locality"

        const val NEW_CITY = "new_city"

        const val POI_ID = "poi_id"

        const val POI_NAME = "poi_name"

        const val SEARCH_QUERY: String = "location_search_query"

        const val LOCATION_TYPE: String = "location_type"

        const val CHANNEL_CHOICE = "channel_choice"

        const val CALL_OPTION_ENABLED = "call_option_enabled"

        const val GPS_STATUS = "gps_status"

        // Payments Keys
        const val ACTION_NAME = "action_name"
        const val ACTION = "action"

        object Login {
            // Login flow related events
            const val MOBILE_NUMBER_START_EDITING = "Mobile Number Start Editing"
            const val PHONE_INPUT_SELECTOR_IMPRESSION = "Phone Input Selector Impression"
            const val TRUECALLER_LOGIN_TAPPED = "Truecaller Login Tapped"
            const val SEND_OTP_TAPPED = "Send Otp Tapped"
            const val RESEND_OTP_TAPPED = "Resend Otp Tapped"
            const val OTP_PAGE_BACK_TAPPED = "Otp Page Back Tapped"
            const val SEND_OTP_RESPONSE_STATUS = "Send Otp Response Status"
            const val CONFIRM_OTP_RESPONSE_STATUS = "Confirm Otp Response Status"

            const val ACTION_TYPE = "action_type"
            const val ACTION_TYPE_KEYPAD = "keypad"
            const val ACTION_TYPE_BUTTON = "button"
            const val ACTION_TYPE_SELECTOR = "selector"
            const val TYPE = "type"
            const val STATUS = "status"
            const val STATUS_FAILURE_CODE = "status_failure_code"
            const val ERROR_MESSAGE = "error_message"
            const val MESSAGE = "message"
            const val STATUS_SUCCESS = "success"
            const val STATUS_FAILURE = "failure"
        }
    }

    object Value {
        const val LOGIN_WITH_ZOMATO = "Login with Zomato"

        const val Smart_Bachat_Club_Membership = "Smart Bachat Club Membership"
        const val DEFAULT_PRODUCT_QUANTITY = 1
        const val DUMMY_STRING = "#-NA"
        const val DUMMY_INT = -1
        const val YES = "YES"
        const val NO = "NO"

        const val BODY = "body"
        const val CTA1 = "cta1"
        const val CTA2 = "cta2"
        const val SEARCH_RESULT = "search_result"
        const val DETECT_MY_LOCATION = "detect_my_location"
        const val RECENT_SEARCH = "recent_search"
        const val SAVED_ADDRESS = "saved_address"
        const val CONFIRM_LOCATION = "confirm_location"
        const val CHANGE_LOCATION = "change"

        //for membership added/removed to cart status
        const val ADDED = "Added"
        const val REMOVED = "Removed"

        /** For grofers login **/
        const val GROFERS_LOGIN = "default"

        // input method values
        const val INPUT_METHOD_VOICE = "voice"
        const val INPUT_METHOD_KEYBOARD = "keyboard"

        // SBC Auto Renewal
        const val AUTO_RENEWAL_INFO_ICON = "auto_renewal_info_icon"

        // Tip
        const val MOV = "MOV"

        // Out of Stock
        const val CART_VISIT = "cart_visit"
        const val VIEW_ALL_UNAVAILABLE_ITEMS = "view_all_unavailable_items"

        const val PRIMARY = "primary"
        const val SECONDARY = "secondary"
        const val NOTIFICATION_CHANNEL_ENABLED = "notification_channel_enabled"

        object DialogClickSource {
            const val POSITIVE_BUTTON = "positive_button"
            const val NEGATIVE_BUTTON = "negative_button"
        }

        object NotificationType {
            const val PUSH = "push"
        }

        @StringDef(INPUT_METHOD_KEYBOARD, INPUT_METHOD_VOICE)
        annotation class SearchInputMethodType

        // Locality
        const val AUTOMATIC = "automatic"
        const val MANUAL = "manual"

        const val EXPRESS = "express"
        const val NON_EXPRESS = "non_express"

        object GpsStatus {
            const val PERMISSION_NOT_GRANTED = "permission_not_granted"
            const val DISABLED = "granted_but_disabled"
        }

        object GpsDialogClickSource {
            const val CONTINUE = "continue"
            const val ENABLE_LOCATION = "enable_location"
            const val CLOSE = "close"
            const val OUTSIDE_TOUCH = "outside_touch"
        }
    }
}