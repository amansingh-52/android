package com.grofers.customerapp.ui.component.bottomnavigationbar

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.grofers.customerapp.ui.screens.home.TempFragment
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.quickdelivery.common.deeplink.BlinkitDeeplinkHelper
import com.grofers.quickdelivery.common.deeplink.BlinkitModelFetcher
import com.grofers.quickdelivery.ui.screens.feed.views.FeedFragment
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.views.WidgetizedLayoutFragment

/**
 * Created by sachin on 25/03/22.
 */
object TabFragmentProvider {
    fun get(tab: BottomTabData): Fragment {

        return when  {
            tab.deeplink!=null -> {
                val model = BlinkitModelFetcher.getModel(tab.deeplink)
                val fragment = WidgetizedLayoutFragment()
                fragment.arguments = Bundle().apply {
                    putSerializable(BlinkitDeeplinkHelper.MODEL,model)
                }
                fragment
            }
            tab.tabId == "home-tab" -> FeedFragment.newInstance()
            tab.tabId == "account-tab" -> ProfileFragment.newInstance(null)
            else -> FeedFragment.newInstance()
        }
    }
}