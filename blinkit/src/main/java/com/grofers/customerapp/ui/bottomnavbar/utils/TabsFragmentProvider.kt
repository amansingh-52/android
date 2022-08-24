package com.grofers.customerapp.ui.bottomnavbar.utils

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper
import com.grofers.quickdelivery.common.deeplink.QDModelFetcher
import com.grofers.quickdelivery.ui.screens.feed.views.FeedFragment
import com.grofers.quickdelivery.ui.screens.searchListing.views.SearchListingFragment
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.views.WidgetizedLayoutFragment

/**
 * Created by sachin on 25/03/22.
 */
object TabsFragmentProvider {
    fun getFragment(tabData: BottomTabData): Fragment {
        val bundle = Bundle()
        val VIEW_PAGER_FRAGMENT = "view_pager_fragment"
        bundle.putBoolean(VIEW_PAGER_FRAGMENT, true)
        return when {
            tabData.tabId == BottomTabIds.HOME_TAB.route -> {
                bundle.putBoolean(FeedFragment.SHOW_SCROLL_TO_TOP_PILL, ConfigCall.getAppPrimaryConfigData?.showBottomBar?.not() ?: false)
                val feedFragment = FeedFragment.newInstance(bundle)
                feedFragment
            }
            
            tabData.tabId == BottomTabIds.SEARCH_TAB.route -> SearchListingFragment.newInstance(bundle)
            
            tabData.tabId == BottomTabIds.ACCOUNT_TAB.route -> ProfileFragment.newInstance(bundle)
            
            tabData.deeplink != null -> WidgetizedLayoutFragment.newInstance(bundle.apply {
                putSerializable(
                    QDDeeplinkHelper.MODEL,
                    QDModelFetcher.getModel(tabData.deeplink)
                )
            })
            
            else -> FeedFragment.newInstance()
        }
    }
}