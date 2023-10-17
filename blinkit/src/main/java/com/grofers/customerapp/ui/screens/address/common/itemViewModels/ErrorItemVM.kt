package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import com.grofers.customerapp.databinding.ItemLocationErrorBinding
import com.grofers.customerapp.ui.screens.address.common.models.LocationErrorItemData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel

/**
 * Created by Himanshu Yadav
 */
class ErrorItemVM(private val itemBinding: ItemLocationErrorBinding): ItemViewModel<LocationErrorItemData?>() {

	private var currentData: LocationErrorItemData? = null

	fun getData(): LocationErrorItemData? = currentData

	override fun setItem(item_T: LocationErrorItemData?) {
	}
}
