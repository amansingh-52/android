package com.grofers.customerapp.common.deeplink

import com.blinkit.blinkitCommonsKit.utils.PageConstant

/**
 * Created by sachin on 09/03/22.
 */

object BlinkitPageConstant {
    const val GROCERY = PageConstant.GROCERY
    const val LOGIN = PageConstant.LOGIN
    const val WALLET = PageConstant.WALLET
    const val ORDER_HISTORY = PageConstant.ORDER_HISTORY
    const val NOTIFICATION_PREFERENCES = PageConstant.NOTIFICATION_PREFERENCES
    const val USER_ADDRESS = "user-address"
    const val ABOUT_US = PageConstant.ABOUT_US
    const val NOTIFICATIONS = "notifications"
    const val CUSTOMER_SUPPORT = "customer-support-chat"
    const val SEARCH_ADDRESS = "search_address"
    const val NON_SERVICEABLE = "non_serviceable"
    const val WEB_PAGE_FULL = "webpage-full"
    const val IN_APP_WEB = PageConstant.IN_APP_WEB
    const val PROFILE = PageConstant.PROFILE
    const val WEB_EXTERNAL = PageConstant.WEB_EXTERNAL
    const val DEEPLINK_PROVIDER = PageConstant.DEEPLINK_PROVIDER
}

// PageName to deeplink
fun String.toDeeplink(queryParamsMap: HashMap<String, String>? = null): String {

    val queryString = StringBuilder("")
    queryParamsMap?.entries?.let {
        for ((key, value) in it) {
            if (queryString.isNotEmpty()) {
                queryString.append("&")
            }
            queryString.append("$key=$value")
        }
    }

    return if (queryString.isEmpty()) "${BlinkitPageConstant.DEEPLINK_PROVIDER}$this" else "${BlinkitPageConstant.DEEPLINK_PROVIDER}$this?$queryString"
}