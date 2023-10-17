package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData

/**
 * Created by Himanshu Yadav
 */
class AddAddressVM(
	private val itemBinding: ItemLocationTextIconBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<LocationTextIconData?>() {

	private var currentData: LocationTextIconData? = null

	override fun setItem(item_T: LocationTextIconData?) {
		currentData = item_T

		currentData?.let { itemData ->
			itemBinding.locationItem.setTextData(itemData.title)
			itemBinding.leftIcon.setIconData(itemData.leftIcon)
			itemBinding.rightIcon.setIconData(itemData.rightIcon)

			itemBinding.root.setOnClickListener {
				interaction?.onAddAddressClick()
			}
		}
	}
}
