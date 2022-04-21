package com.grofers.customerapp.ui.bottomnavbar.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.image.AnimationData
import java.io.Serializable

/**
 * Created by Karan Gourisaria on 04/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class BottomTabData(
    @Expose @SerializedName("tab_id") val tabId: String,
    @Expose @SerializedName("position") val position: Int,
    @Expose @SerializedName("title") var title: String? = null,
    @Expose @SerializedName("deeplink") val deeplink: String? = null,
    @Expose @SerializedName("active_icon") val activeIcon: String? = null,
    @Expose @SerializedName("inactive_icon") val inactiveIcon: String? = null,
    @Expose @SerializedName("active_color") val activeColor: ColorData? = null,
    @Expose @SerializedName("inactive_color") val inactiveColor: ColorData? = null,
    @Expose @SerializedName("animation") val animation: AnimationData? = null,
) : Serializable {
    
    interface DataProvider {
        fun getTabData(position: Int): BottomTabData?
    }
    
    interface AnimationProvider {
        fun shouldShowTabAnimation(tabData: BottomTabData): Boolean
    }
    
    companion object {
        fun getFromNetworkData(position: Int, networkData: BottomNavBarConfigData): BottomTabData? {
            return networkData.route?.let { route ->
                BottomTabData(
                    route,
                    position,
                    networkData.text,
                    networkData.data?.deeplink ?: networkData.action?.data?.deeplink,
                    getIconFromTab(route),
                    getIconFromTab(route),
                    animation = AnimationData(networkData.animation),
                )
            }
        }
        
        private fun getIconFromTab(tabId: String?): String {
            return when (tabId) {
                BottomTabIds.HOME_TAB.route -> ResourceUtils.getString(R.string.icon_home_line)
                BottomTabIds.CATEGORIES_TAB.route -> ResourceUtils.getString(R.string.icon_category_line)
                BottomTabIds.SEARCH_TAB.route -> ResourceUtils.getString(R.string.icon_search)
                BottomTabIds.OFFERS_TAB.route -> ResourceUtils.getString(R.string.icon_offer_line)
                BottomTabIds.ACCOUNT_TAB.route -> ResourceUtils.getString(R.string.icon_profile_user)
                else -> ResourceUtils.getString(R.string.icon_home_line)
            }
        }
    }
}