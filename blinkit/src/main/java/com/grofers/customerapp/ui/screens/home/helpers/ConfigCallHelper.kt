package com.grofers.customerapp.ui.screens.home.helpers

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.ui.screens.home.interfaces.ConfigCallsHandler
import com.grofers.customerapp.ui.screens.home.interfaces.IConfigCallVM
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.lifecycle.ObserverNullable
import com.zomato.lifecycle.observeNullable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal class ConfigCallHelper(private var activity: FragmentActivity, private val configCallVM: IConfigCallVM) {

	private val configCallsHandler by lazy {
		activity as? ConfigCallsHandler
	}

	fun fetchConfigAndPages(fetchConfigState: FetchConfigState, selectedAddress: Address? = null, customFeedApiParams :ApiParams? = null) {
		if (canFetchConfig()) {
			configCallsHandler?.showLoader(fetchConfigState)
			configCallVM.fetchPrimaryConfigAndPages(
				fetchConfigState, selectedAddress, customFeedApiParams
			)
		}
	}

	fun makePrefetchPagesCallsIfAppLaunchedInDegradedMode() {
		if (QuickDeliveryLib.quickDeliverySDKCallback.isDegradedAppLaunch() && ConfigCall.isPrefetchPagesFetched.not()) {
			configCallVM.prefetchPages()
		}
	}

	fun invalidate() {
		ConfigCall.invalidate()
	}

	fun setupConfigFlowObservers() {
		activity.lifecycleScope.launch {
			ConfigCall.primaryConfigFlow.collectLatest {
				it ?: return@collectLatest

				(it as? PrimaryCallRequestModel.Success)?.let { successModel ->
					if (successModel.response.isServiceArea.not()) return@collectLatest
				}

				configCallsHandler?.handlePrimaryConfigResponse(it)
			}
		}

		//Please Do not change this to lambda expression "https://stackoverflow.com/questions/47025233/android-lifecycle-library-cannot-add-the-same-observer-with-different-lifecycle"
		ConfigCall.secondaryConfigLD.observeNullable(
			activity,
			object: ObserverNullable<Pair<SecondaryConfigResponse?, FetchConfigState>?> {
				override fun onChanged(t: Pair<SecondaryConfigResponse?, FetchConfigState>?) {
					t?.first?.let { response ->
						configCallsHandler?.handleSecondaryConfigResponse(response)
					}
				}
			})
	}

	private fun canFetchConfig() = LocationHelper.isPreviousLatLonPresent()
}
