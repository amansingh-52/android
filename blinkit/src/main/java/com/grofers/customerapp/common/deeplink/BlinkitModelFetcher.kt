package com.grofers.customerapp.common.deeplink

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.blinkit.blinkitCommonsKit.models.base.QDBaseModel
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.extensions.convertToNonNullableMap
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.NotificationActivity
import com.grofers.customerapp.ui.screens.aboutUs.AboutUsActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.views.UserAddressesActivity
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.nonServiceableView.NonServiceableViewActivity
import com.grofers.customerapp.ui.screens.profile.views.ProfileActivity
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.ui.screens.wallet.views.WalletActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.common.deeplink.QDModelFetcher
import com.grofers.quickdelivery.ui.screens.orderhistory.BlinkitOrderHistoryActivity
import com.zomato.chatsdk.activities.ChatSDKDeepLinkRouter
import com.zomato.commons.helpers.getSafely

/**
 * Created by sachin on 09/03/22.
 */
object BlinkitModelFetcher {
    fun getModel(uriString: String, extraParams: Map<String, Any>? = null): QDBaseModel? {
        val uri = Uri.parse(uriString)
        val hostPage: String? = if (uri.host!=BlinkitPageConstant.GROCERY) uri.host else uri.pathSegments.getSafely(0)
        val queryParameters = uri.queryParameterNames.map {
            Pair(it, uri.getQueryParameter(it) as Any)
        }.toMap().convertToNonNullableMap().toMutableMap().apply {
            extraParams?.let { putAll(it) }
        }

        CommonUtils.setPageToOpenPostLogin(null)

        return getResolvedModel(hostPage, queryParameters, uriString, extraParams)
    }

    private fun getQDBaseModel(
        hostPage: String?,
        queryParameters: MutableMap<String, Any>
    ) = when (hostPage) {
        BlinkitPageConstant.LOGIN -> if (!LoginSignUpUtils.isUserLoggedIn()) ActivityLogin.getModel(
            queryParameters
        ) else null
        BlinkitPageConstant.USER_ADDRESS -> UserAddressesActivity.getModel()
            .loginIfRequired(true)
        BlinkitPageConstant.ORDER_HISTORY -> BlinkitOrderHistoryActivity.getModel()
            .loginIfRequired(true)
        BlinkitPageConstant.ABOUT_US -> AboutUsActivity.getModel()
        BlinkitPageConstant.NOTIFICATIONS -> NotificationActivity.getModel()
            .loginIfRequired(true)
        BlinkitPageConstant.CUSTOMER_SUPPORT -> CustomerSupportActivity.getModel(queryParameters)
            .loginIfRequired(true)
        BlinkitPageConstant.WALLET -> WalletActivity.getModel().loginIfRequired(true)
        BlinkitPageConstant.SEARCH_ADDRESS -> SearchAddressActivity.getModel(queryParameters)
        BlinkitPageConstant.NON_SERVICEABLE -> NonServiceableViewActivity.getModel()
        BlinkitPageConstant.PROFILE -> ProfileActivity.getModel(queryParameters)
        BlinkitPageConstant.WEB_PAGE_FULL -> ChromeCustomTab.getWebPageModel(queryParameters)
        BlinkitPageConstant.WEB_EXTERNAL -> ChromeCustomTab.getWebModel(queryParameters)
        else -> null
    }

    fun getCustomIntent(context: Context, uriString: String) : Intent? {
        CommonUtils.setPageToOpenPostLogin(null)

        val uri = Uri.parse(uriString)

        return when(if (uri.host!=BlinkitPageConstant.GROCERY) uri.host else uri.pathSegments.getSafely(0)) {
            ChatSDKDeepLinkRouter.CHAT_DEEPLINK_HOST -> Intent(context, ChatSDKDeepLinkRouter::class.java).apply {
                putExtra(ChatSDKDeepLinkRouter.URI, uriString)
            }
            else -> null
        }
    }

    private fun QDBaseModel?.loginIfRequired(openPagePostLogin: Boolean = false): QDBaseModel? {
        CommonUtils.setPageToOpenPostLogin(if (LoginSignUpUtils.isUserLoggedIn()
                .not() && openPagePostLogin
        ) this else null)

        return if (LoginSignUpUtils.isUserLoggedIn()) this else ActivityLogin.getModel(
            hashMapOf(
                CommonLib.BundleConstants.SOURCE to LoginEntrySource.OTHERS
            )
        )
    }

    private fun getResolvedModel(
        hostPage: String?,
        queryParameters: MutableMap<String, Any>,
        uriString: String,
        extraParams: Map<String, Any>?
    ): QDBaseModel? {
        return if ((queryParameters[CommonLib.REQUIRES_LOGIN] as? String).toBoolean()) {
            getQDBaseModel(hostPage, queryParameters)
                ?: QDModelFetcher.getModel(uriString, extraParams)
                    ?.loginIfRequired(true)
        } else {
            getQDBaseModel(hostPage, queryParameters)
        }
    }
}