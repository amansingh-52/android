package com.grofers.customerapp.common.models.application

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.models.orderhistory.OrderCancelReason
import com.grofers.customerapp.ui.bottomnavbar.models.BottomNavBarConfigData
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LocationInfo
import kotlinx.android.parcel.Parcelize


/**
 * The type Application version.
 */

@Parcelize
data class PrimaryConfigData(
    @Expose @SerializedName("force")
    var forceUpdate: Boolean = false,
    
    @Expose @SerializedName("message")
    var message: String? = null,
    
    @Expose @SerializedName("title")
    var title: String? = null,
    
    @Expose @SerializedName("update")
    var updateRequired: Boolean = false,
    
    @Expose @SerializedName("success")
    var isSuccess: Boolean = false,
    
    @Expose @SerializedName("cities_string")
    var citiesString: String? = null,
    
    @Expose @SerializedName("verification_number")
    var verificationNUmber: String? = null,
    var helpline: String? = null,
    
    @Expose @SerializedName("google_api_key")
    var googleAPIKey: String? = null,
    
    @Expose @SerializedName("cdnBaseUrl")
    var cdnBaseUrl: String? = null,
    
    @Expose @SerializedName("cdnBucket")
    var cdnBucket: String? = null,
    
    @Expose @SerializedName("show_call_us")
    var isShowCallUs: Boolean = false,
    
    @Expose @SerializedName("navigation_reorder")
    var isShowReorder: Boolean = false,
    
    @Expose @SerializedName("order_cancel_reason_list")
    var orderCancelReasonList: List<OrderCancelReason>? = null,
    
    @Expose @SerializedName("change_location_min_radius")
    var newLocalityRadius: Int = 0,
    
    @Expose @SerializedName("change_location_min_time")
    var newLocPopupInterval: Long = 0,
    
    @Expose @SerializedName("show_write_us")
    var isShowWriteUs: Boolean = false,
    
    @Expose @SerializedName("fetch_config_on_previous_location")
    protected var shouldRefetchConfig: Boolean = false,
    
    @Expose @SerializedName("service_area")
    var isServiceArea: Boolean = false,
    
    @Expose @SerializedName("popup_session_time")
    var popupSessionTime: Long?,
    
    @Expose @SerializedName("about_this_release_time")
    var aboutThisReleaseSessionTime: Long = -1,
    
    @Expose  @SerializedName("show_chat_with_us")
    var isShowChatWithUs: Boolean = false,
    
    @Expose @SerializedName("app_city")
    var appCity: String? = null,
    
    @Expose @SerializedName("app_about_us_text")
    var appAboutUsText: String? = null,
    
    @Expose @SerializedName("my_list_deeplink")
    var myListDeeplink: String? = null,
    
    @Expose @SerializedName("show_free_store")
    var isShowFreeStore: Boolean = false,
    
    @Expose @SerializedName("show_deal_store")
    var isShowDealStore: Boolean = false,
    
    @Expose @SerializedName("show_product_recommendations")
    var isShowProductRecommendations: Boolean = false,
    
    @Expose @SerializedName("enabled_features")
    var enabledFeatures: List<String>? = null,
    
    @Expose @SerializedName("promise_time_visibility")
    var promiseTimeVisible: Boolean = false,
    
    @Expose @SerializedName("should_show_email_capture_permission")
    var shouldShowEmailPermission: Boolean = false,
    
    @Expose @SerializedName("saved_addresses")
    var savedAddresses: List<Address>? = null,
    
    @Expose @SerializedName("nearest_addresses")
    var nearestAddresses: List<Address>? = null,
    
    @Expose @SerializedName("location_info")
    var locationInfo: LocationInfo? = null,
    
    @Expose @SerializedName("merchant_id")
    var merchantId: Long? = null,

    @Expose @SerializedName("bottom_bar_config")
    var bottomBarConfig: List<BottomNavBarConfigData>? = null,
    
    var isServerConfigSaved: Boolean = false,
) : RawJsonClass(), Parcelable