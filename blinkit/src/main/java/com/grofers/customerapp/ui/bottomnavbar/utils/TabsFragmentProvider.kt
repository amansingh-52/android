package com.grofers.customerapp.ui.bottomnavbar.utils

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.commonWidgetizedUiKit.constants.CwConstants
import com.blinkit.commonWidgetizedUiKit.ui.view.fragment.CwFragment
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.quickdelivery.ui.screens.searchListing.views.SearchListingFragment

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
				PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.FEED_PAGE_LAUNCH_TO_RENDER)
				CwFragment.newInstance(CwFragment.getModel(pageUrl = CwConstants.Deeplink.FEED_DEEPLINK), true)
			}

			tabData.tabId == BottomTabIds.SEARCH_TAB.route -> SearchListingFragment.newInstance(bundle)

			tabData.tabId == BottomTabIds.ACCOUNT_TAB.route -> ProfileFragment.newInstance(bundle)

			tabData.deeplink != null -> CwFragment.newInstance(
				CwFragment.getModel(pageUrl = CommonUtils.getCwDeeplink(tabData.deeplink)), true
			)

			else -> CwFragment.newInstance(CwFragment.getModel(pageUrl = CwConstants.Deeplink.FEED_DEEPLINK), true)
		}
	}
}
