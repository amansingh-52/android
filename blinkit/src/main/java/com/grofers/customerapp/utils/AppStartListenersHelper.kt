package com.grofers.customerapp.utils

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.firebase.crashlytics.FirebaseCrashLogger
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState.LOADING
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger.MANUAL_LOCATION_CHANGE
import com.blinkit.droiddex.DroidDex
import com.blinkit.droiddex.constants.PerformanceClass
import com.blinkit.droiddex.constants.PerformanceClass.Companion.name
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import com.grofers.quickdelivery.init.QuickDeliveryLib
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object AppStartListenersHelper: CoroutineScope by ProcessLifecycleOwner.get().lifecycleScope {

	private var primaryConfigListenerJob: Job? = null
	private var addressChangeListenerJob: Job? = null

	fun init() {
		setPrimaryConfigListener()
		setAddressChangeListener()
		addDroidDexListenersForCrashlytics()
	}

	fun removeListeners() {
		primaryConfigListenerJob?.cancel()
		addressChangeListenerJob?.cancel()
	}

	private fun setPrimaryConfigListener() {
		primaryConfigListenerJob?.cancel()
		primaryConfigListenerJob = launch(CommonUtils.loggerExceptionHandler) {
			ConfigCall.primaryConfigFlow.collectLatest {
				when (it) {
					is PrimaryCallRequestModel.Success -> {
						if (it.response.isServiceArea.not()) {
							QuickDeliveryLib.stackManager.peekRunningActivity()?.get()?.let { peekActivity ->
								DeeplinkHelper.handleDeeplinkActionData(
									peekActivity, BlinkitPageConstant.NON_SERVICEABLE.toDeeplink()
								)
							}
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
		addressChangeListenerJob?.cancel()
		addressChangeListenerJob = launch(CommonUtils.loggerExceptionHandler) {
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
					ConfigCall.fetchConfigAndPages(it.fetchConfigState, it.selectedAddress)
				}
			}
		}
	}

	private fun addDroidDexListenersForCrashlytics() {
		listOf(
			PerformanceClass.CPU,
			PerformanceClass.MEMORY,
			PerformanceClass.STORAGE,
			PerformanceClass.NETWORK,
			PerformanceClass.BATTERY
		).forEach { pc ->
			DroidDex.getPerformanceLevelLd(pc).observe(ProcessLifecycleOwner.get()) { level ->
				FirebaseCrashLogger.setKey(pc.name().lowercase() + Constants.LEVEL, level.name)
			}
		}
	}
}
