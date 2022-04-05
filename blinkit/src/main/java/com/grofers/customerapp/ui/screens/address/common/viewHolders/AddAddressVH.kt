package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData

/**
 * Created by Himanshu Yadav
 */
class AddAddressVH(
    private val itemBinding: ItemLocationTextIconBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null
    fun getData(): LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T

        currentData?.let { itemData ->
            itemBinding.locationItem.setTextData(itemData.title)
            itemBinding.locationIcon.setIconData(itemData.icon)
            itemBinding.locationForward.visibility = View.GONE
            itemBinding.bottomSeparator.visibility = View.VISIBLE

            itemBinding.locationItem.setOnClickListener {
                interaction?.onAddAddressClick()
            }
        }
    }
}