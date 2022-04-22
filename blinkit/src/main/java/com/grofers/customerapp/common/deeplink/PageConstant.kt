package com.grofers.customerapp.common.deeplink

/**
 * Created by sachin on 09/03/22.
 */
object PageConstant {
    const val GROCERY =  "grocery"
    const val WIDGETIZED_LAYOUT = "layout"
    const val PRODUCT_DETAIL = "pdp"
    const val SEARCH_LISTING = "search-products"
    const val CART = "cart"
    const val ORDER_HISTORY_LISTING = "order_history"
    const val TRACK_ORDER = "track-order"
    const val THANK_YOU = "thank-you"

    const val HOME = "home"
    const val LOGIN = "login"
    const val PROFILE = "profile"
    const val OC_WALLET = "oc-wallet"
    const val WALLET = "wallet"
    const val WINWIN = "grofers_rewards"
    const val SPIN_WHEEL = "spin-wheel"
    const val SHARE_SOCIAL = "share-social"
    const val GOBD_REWARDS = "gobd-rewards"
    const val GOBD_REWARD_SELECTION = "gobd-reward-selection"
    const val GOBD_REWARD_REDEEMED = "gobd-reward-redeemed"
    const val ORDER_DETAIL = "order-history-detail"
    const val WEB_EXTERNAL = "web-external"

    const val ORDER_HISTORY = "order-history"
    const val PRODUCT_LISTING = "listing"
    const val COLLECTION = "collection-products"
    const val REORDER = "collection-products"
    const val PAYMENT = "payment"
    const val DEV_SETTING_SCREEN = "dev-setting-screen"
    const val GIFTING_DETAIL = "gifting-detail"


    const val DEEPLINK_PROVIDER = "grofers://"

    fun buildDeeplink(pageName: String, queryParams: String? = null): String {
        return if(queryParams.isNullOrEmpty()) "$DEEPLINK_PROVIDER$pageName" else "$DEEPLINK_PROVIDER$pageName?$queryParams"
    }
}