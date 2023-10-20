package com.grofers.customerapp.ui.screens.address.common.viewholders

import android.view.View
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLoaderButtonData
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.LocationDetailVM
import com.zomato.ui.atomiclib.utils.rv.ItemViewHolder

class LocationDetailVH(rootView: View, viewModel: LocationDetailVM):
	ItemViewHolder<Address, LocationDetailVM>(rootView, viewModel) {

	override fun setItem(item: Address?, payload: MutableList<Any>?) {
		payload?.forEach { data ->
			when (data) {
				is UpdateLoaderButtonData -> {
					viewModel.updateShareLoaderState(data)
				}
			}
		}
	}
}
