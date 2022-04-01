package com.grofers.customerapp.common.models.application

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.orderhistory.OrderCancelReason
import com.grofers.customerapp.ui.screens.locationPicker.models.LocationInfo
import com.grofers.customerapp.ui.screens.userAddresses.models.Address
import kotlinx.android.parcel.Parcelize


/**
 * The type Application version.
 */

@Parcelize
data class Configuration(
    @SerializedName("force")
    var forceUpdate: Boolean = false,

    @SerializedName("message")
    var message: String? = null,

    @SerializedName("title")
    var title: String? = null,

    @SerializedName("update")
    var updateRequired: Boolean = false,

    @SerializedName("success")
    var isSuccess: Boolean = false,

    @SerializedName("cities_string")
    var citiesString: String? = null,

    @SerializedName("verification_number")
    var verificationNUmber: String? = null,
    var helpline: String? = null,

    @SerializedName("google_api_key")
    var googleAPIKey: String? = null,

    @SerializedName("cdnBaseUrl")
    var cdnBaseUrl: String? = null,

    @SerializedName("cdnBucket")
    var cdnBucket: String? = null,

    @SerializedName("show_call_us")
    var isShowCallUs: Boolean = false,

    @SerializedName("navigation_reorder")
    var isShowReorder: Boolean = false,

    @SerializedName("order_cancel_reason_list")
    var orderCancelReasonList: List<OrderCancelReason>? = null,

    @SerializedName("change_location_min_radius")
    var newLocalityRadius: Int = 0,

    @SerializedName("change_location_min_time")
    var newLocPopupInterval: Long = 0,

    @SerializedName("show_write_us")
    var isShowWriteUs: Boolean = false,

    @SerializedName("fetch_config_on_previous_location")
    protected var shouldRefetchConfig: Boolean = false,

    @SerializedName("service_area")
    var isServiceArea: Boolean = false,

    @SerializedName("popup_session_time")
    var popupSessionTime: Long?,

    @SerializedName("about_this_release_time")
    var aboutThisReleaseSessionTime: Long = -1,

    @SerializedName("show_chat_with_us")
    var isShowChatWithUs: Boolean = false,

    @SerializedName("app_city")
    var appCity: String? = null,

    @SerializedName("app_about_us_text")
    var appAboutUsText: String? = null,

    @SerializedName("my_list_deeplink")
    var myListDeeplink: String? = null,

    @SerializedName("grofers_points")
    var referralPoints: Int? = 0,

    @SerializedName("show_free_store")
    var isShowFreeStore: Boolean = false,

    @SerializedName("show_deal_store")
    var isShowDealStore: Boolean = false,

    @SerializedName("show_ratings")
    var showRatings: Boolean = false,

    @SerializedName("show_product_recommendations")
    var isShowProductRecommendations: Boolean = false,

    @SerializedName("enabled_features")
    var enabledFeatures: List<String>? = null,

    @SerializedName("show_referral_login")
    var showReferralLogin: Boolean = false,

    @SerializedName("promise_time_visibility")
    var promiseTimeVisible: Boolean = false,

    @SerializedName("should_show_email_capture_permission")
    var shouldShowEmailPermission: Boolean = false,

    @SerializedName("saved_addresses")
    var savedAddresses: List<Address>? = null,

    @SerializedName("nearest_addresses")
    var nearestAddresses: List<Address>? = null,

    @SerializedName("location_info")
    var locationInfo: LocationInfo? = null,
    var isServerConfigSaved: Boolean = false,

    @SerializedName("merchant_id")
    var merchantId: Long? = null
) : RawJsonClass(), Parcelable