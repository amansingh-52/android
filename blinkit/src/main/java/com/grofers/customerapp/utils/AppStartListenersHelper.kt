package com.grofers.customerapp.utils

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState.LOADING
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger.MANUAL_LOCATION_CHANGE
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import com.grofers.quickdelivery.init.QuickDeliveryLib
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object AppStartListenersHelper: CoroutineScope by ProcessLifecycleOwner.get().lifecycleScope {

	fun init() {
		addAppStartListeners()
	}

	private fun addAppStartListeners() {
		setPrimaryConfigListener()
		setAddressChangeListener()
	}

	private fun setPrimaryConfigListener() {
		launch(CommonUtils.loggerExceptionHandler) {
			ConfigCall.primaryConfigFlow.collectLatest {
				when (it) {
					is PrimaryCallRequestModel.Success -> {
						if (it.response.isServiceArea.not()) {
							DeeplinkHelper.handleDeeplinkActionData(
								BlinkitApplication.getApplicationContext(),
								BlinkitPageConstant.NON_SERVICEABLE.toDeeplink()
							)
						}
					}
					is PrimaryCallRequestModel.Failure -> {
						QuickDeliveryLib.stackManager.endStack(QuickDeliveryLib.SDK_ROOT_STACK)
					}
					else -> {}
				}
			}
		}
	}

	private fun setAddressChangeListener() {
		launch(CommonUtils.loggerExceptionHandler) {
			AddressUtils.getAppAddressRefreshFlow().collectLatest {
				if (LocationHelper.isPreviousLatLonPresent()) {
					AppRefreshHelper.triggerAppRefresh(
						MANUAL_LOCATION_CHANGE, LocationAndAddressAppRefresh(
							AddressAndLocationHelper.getSelectedAppLocation(),
							AddressAndLocationHelper.getCurrentAddress(),
							LOADING,
							pageId = it.pageId,
						)
					)
					QuickDeliveryLib.quickDeliverySDKCallback.onAddressChanged()
					ConfigCall.fetchConfigAndTriggerRefresh(it.fetchConfigState, it.selectedAddress)
				}
			}
		}
	}
}
