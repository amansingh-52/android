package com.grofers.customerapp.ui.bottomnavbar.utils

import android.os.Bundle
import androidx.fragment.app.Fragment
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
        return when {
            tabData.tabId == BottomTabIds.HOME_TAB.route -> FeedFragment.newInstance()
            
            tabData.tabId == BottomTabIds.SEARCH_TAB.route -> SearchListingFragment.newInstance(null)
            
            tabData.tabId == BottomTabIds.ACCOUNT_TAB.route -> ProfileFragment.newInstance(null)
            
            tabData.deeplink != null -> WidgetizedLayoutFragment.newInstance(Bundle().apply {
                putSerializable(
                    QDDeeplinkHelper.MODEL,
                    QDModelFetcher.getModel(tabData.deeplink)
                )
            }).apply {
                shouldHandleCartStrip=false
            }
            
            else -> FeedFragment.newInstance()
        }
    }
}