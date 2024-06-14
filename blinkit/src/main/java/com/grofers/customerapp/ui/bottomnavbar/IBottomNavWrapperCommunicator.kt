package com.grofers.customerapp.ui.bottomnavbar

import com.grofers.quickdelivery.config.response.BottomTabData

interface IBottomNavWrapperCommunicator {

	fun onBottomNavSetupComplete(selectedTab: BottomTabData?) {}

	fun onBottomNavTabSelected(position: Int?) {}

	fun onBottomNavShown(animate: Boolean) {}

	fun onBottomNavHidden(animate: Boolean) {}

	fun onBottomNavViewPagerSetupComplete() {}

	fun getProcessedDeeplink(): String? = null
}
