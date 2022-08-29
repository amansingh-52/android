package com.grofers.customerapp.common.models.application

import android.os.Parcelable
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.SearchConfigData
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.bottomnavbar.models.BottomNavBarConfigData
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LocationInfo
import kotlinx.parcelize.Parcelize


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

    @Expose @SerializedName("fetch_config_on_previous_location")
    var shouldRefetchConfig: Boolean = false,

    @Expose @SerializedName("service_area")
    var isServiceArea: Boolean = false,

    @Expose @SerializedName("app_about_us_text")
    var appAboutUsText: String? = null,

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
    var merchantId: Int? = null,

    @Expose @SerializedName("bottom_bar_config")
    var bottomBarConfig: List<BottomNavBarConfigData>? = null,

    @Expose @SerializedName("app_config")
    var searchConfig: SearchConfigData? = null,

    var isServerConfigSaved: Boolean = false,
) : RawJsonClass(), Parcelable