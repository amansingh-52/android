package com.grofers.customerapp.base.deeplink

import com.zomato.chatsdk.activities.ChatSDKDeepLinkRouter

enum class AppActions(private val host: String) {
    CITY_PROMOTIONS("citywide"),
    CATEGORY("category"),
    PRODUCT("product"),
    PDP("pdp"),
    CART("cart"),
    PENDING_CHECKOUT("pending_checkout"),  // Same as CART, need to distinguish for Notifications
    ORDERS("order-history"),
    ORDER("order-history-detail"),
    FEEDBACK("feedback"),  // Same as ORDER, need to distinguish for Notifications
    NOTIFICATION("notification-center"),
    HOME("home"), WALLET("wallet"),
    ABOUT_US("about-us"),
    REFERRAL("referral"),
    SEARCH_MERCHANTS("search-merchants"),
    SEARCH_PRODUCTS("search-products"),
    UPDATE("open-app-store"),
    SPLASH("splash"),
    HELP("help"),
    CALL_US("call-us"),
    RATE_US("rate-us"),
    SHARE("share"),
    COPY_CLIPBOARD("copy-clipboard"),
    WEB_FULL("webpage-full"),
    WEB_POP("web-dialog"),
    WEB_EXTERNAL("web-external"),
    COLLECTION_PRODUCTS("collection-products"),
    PREVIOUSLY_BOUGHT("previously-bought"),
    WIDGET_LAYOUT("layout"),
    MEMBERSHIP_INFO("membership-info"),
    LOGIN("login"), FEED("feed"),
    DOUBLE_ACTION_DIALOG("dialog"),
    DEAL_STORE("deal-store"),
    DEAL_DETAIL("deal-detail"),
    SOCIETY_GROUPS("society-groups"),
    WIN_WIN_REWARDS("grofers_rewards"),
    AR_SCANNER("ar-scanner"),
    IN_APP_WEBVIEW("inapp-web"),
    PAYMENT("payment"),
    PAYMENT_TAB_LAYOUT("payment-tab-layout"),
    MANAGE_PAYMENT("manage-payment"),
    SHARE_SOCIAL("share-social"),
    FILTERS("filters"),
    ADDRESSES("addresses"),
    CHOOSE_ADDRESS("choose-address"),
    CHOOSE_SLOT("choose-slot"),
    INBOX("inbox"),
    THANK_YOU("thank-you"),
    LISTING("listing"),
    ZOMATO_CUSTOMER_SUPPORT_CHAT("customer-support-chat"),
    UNIFIED_SUPPORT(ChatSDKDeepLinkRouter.CHAT_DEEPLINK_HOST),
    DELIVERY_EXPERIENCE_SHARE("delivery-experience-share");

    override fun toString(): String {
        return host
    }

    companion object {
        const val GROFERS_DOMAIN = "grofers://"
        fun fromString(host: String?): AppActions? {
            if (host != null) {
                for (appAction in values()) {
                    if (host.equals(appAction.host, ignoreCase = true)) {
                        return appAction
                    }
                }
            }
            return null
        }
    }
}
