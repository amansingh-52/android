package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import android.view.View
import com.grofers.customerapp.databinding.ItemLocationHeaderBinding
import com.grofers.customerapp.ui.screens.address.common.models.SectionHeaderData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setTextData

/**
 * Created by Himanshu Yadav
 */
class LocationSectionHeaderVM(private val itemBinding: ItemLocationHeaderBinding): ItemViewModel<SectionHeaderData?>() {

	private var currentData: SectionHeaderData? = null

	fun getData(): SectionHeaderData? = currentData

	override fun setItem(item_T: SectionHeaderData?) {
		currentData = item_T

		currentData?.let { headerData ->
			itemBinding.locationItem.setTextData(headerData.title)
			itemBinding.locationItemSeparator.visibility = View.GONE
		}
	}
}
