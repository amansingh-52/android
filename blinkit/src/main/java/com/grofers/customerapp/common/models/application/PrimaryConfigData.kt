package com.grofers.customerapp.common.models.application

import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.SearchConfigData
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.blinkit.blinkitCommonsCode.common.models.bottomnavbar.BottomNavBarConfigData
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.address.models.locationPicker.LocationInfo
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import java.io.Serializable

/**
 * The type Application version.
 */
data class PrimaryConfigData(
    @Expose @SerializedName("force")
    val forceUpdate: Boolean = false,

    @Expose @SerializedName("message")
    val inAppUpdateMessage: String? = null,

    @Expose @SerializedName("update")
    val updateRequired: Boolean = false,

    @Expose @SerializedName("success")
    val isSuccess: Boolean = false,

    @Expose @SerializedName("fetch_config_on_previous_location")
    val shouldRefetchConfig: Boolean = false,

    @Expose @SerializedName("service_area")
    val isServiceArea: Boolean = false,

    @Expose @SerializedName("app_about_us_text")
    val appAboutUsText: String? = null,

    @Expose @SerializedName("enabled_features")
    val enabledFeatures: List<String>? = null,

    @Expose @SerializedName("saved_addresses")
    val savedAddresses: List<Address>? = null,

    @Expose @SerializedName("nearest_addresses")
    val nearestAddresses: List<Address>? = null,

    @Expose @SerializedName("location_info")
    val locationInfo: LocationInfo? = null,

    @Expose @SerializedName("merchant_id")
    val merchantId: Int? = null,

    @Expose @SerializedName("show_bottom_nav_bar")
    val showBottomBar: Boolean = false,

    @Expose @SerializedName("bottom_bar_config")
    val bottomBarConfig: List<BottomNavBarConfigData>? = null,

    @Expose @SerializedName("app_config")
    var searchConfig: SearchConfigData? = null,
) : Serializable

data class RefreshConfigPayload(
    val configData: PrimaryConfigData,
    val refreshFeedOnConfig: Boolean = false
): Serializable