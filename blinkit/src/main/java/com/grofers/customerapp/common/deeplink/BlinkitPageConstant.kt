package com.grofers.customerapp.common.deeplink

/**
 * Created by sachin on 09/03/22.
 */

object BlinkitPageConstant {
    const val GROCERY = "grocery"
    const val LOGIN = "login"
    const val WALLET = "wallet"
    const val ORDER_HISTORY = "order-history"
    const val USER_ADDRESS = "user-address"
    const val ABOUT_US = "about-us"
    const val NOTIFICATIONS = "notifications"
    const val CUSTOMER_SUPPORT = "customer-support-chat"
    const val SEARCH_ADDRESS = "search_address"
    const val NON_SERVICEABLE = "non_serviceable"
    const val WEB_PAGE_FULL = "webpage-full"
    const val IN_APP_WEB = "inapp-web"
    const val PROFILE = "profile"
    const val WEB_EXTERNAL = "web-external"
    const val DEEPLINK_PROVIDER = "grofers://"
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