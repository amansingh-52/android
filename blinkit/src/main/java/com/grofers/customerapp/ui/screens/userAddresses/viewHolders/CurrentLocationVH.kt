package com.grofers.customerapp.ui.screens.userAddresses.viewHolders

import com.grofers.customerapp.databinding.ItemCurrentLocationDetailBinding
import com.grofers.customerapp.ui.screens.userAddresses.models.LocationTextIconData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
/**
 * Created by Himanshu Yadav
 */
class CurrentLocationVH(private val itemBinding: ItemCurrentLocationDetailBinding) : ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null
    fun getData() : LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T
        item_T ?: return


    }
}