package com.grofers.customerapp.ui.screens.home.helpers

import androidx.lifecycle.LifecycleOwner
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateAeroBarVisibilityData
import com.blinkit.blinkitCommonsKit.network.helpers.AccessTokenAndAuthKeyHelper
import com.blinkit.blinkitCommonsKit.utils.constants.EnabledFeatures
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.ui.aerobar.AeroBarHelper
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarHelperV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarObservableV2
import com.grofers.customerapp.ui.screens.home.HomeViewModel
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.isFeatureEnabled
import com.grofers.quickdelivery.ui.customViews.aerobar.CrystalAerobarProvider

object HomeAerobarHelper {

	fun setupAerobar(activity: BaseActivity<*>, primaryConfigResponse: PrimaryConfigResponse) {
		if (primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.SHOW_AEROBAR_V2) && AccessTokenAndAuthKeyHelper.isUserLoggedIn()) {
			AeroBarV2.apply {
				init(activity, primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.APP_REVAMP))
				addAeroBarObservable(activity as? AeroBarObservableV2)
			}
		}
	}

	fun updateAerobarVisibilty(activity: BaseActivity<*>, updateAeroBarVisibilityData: UpdateAeroBarVisibilityData) {
		if (AccessTokenAndAuthKeyHelper.isUserLoggedIn()) {
			if (HostAppHelper.enabledFeatures?.contains(EnabledFeatures.SHOW_AEROBAR_V2) == true) {
				AeroBarHelperV2.updateAeroBarVisibility(activity, updateAeroBarVisibilityData.isVisible)
			} else {
				AeroBarHelper.updateAeroBarVisibility(activity, updateAeroBarVisibilityData.isVisible)
			}
		}
	}

	fun refreshAerobars(viewLifecycleOwner: LifecycleOwner, homeViewModel: HomeViewModel) {
		if (AccessTokenAndAuthKeyHelper.isUserLoggedIn()) {
			if (HostAppHelper.enabledFeatures?.contains(EnabledFeatures.SHOW_AEROBAR_V2) == true) {
				AeroBarV2.refreshAerobars()
			} else {
				homeViewModel.showAerobarIfPossible()
				CrystalAerobarProvider.updateAerobars(viewLifecycleOwner)
			}
		}
	}
}
