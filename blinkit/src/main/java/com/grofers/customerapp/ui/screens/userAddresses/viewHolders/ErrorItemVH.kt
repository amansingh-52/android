package com.grofers.customerapp.ui.screens.userAddresses.viewHolders

import com.grofers.customerapp.databinding.ItemLocationErrorBinding
import com.grofers.customerapp.ui.screens.userAddresses.models.LocationErrorItemData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
/**
 * Created by Himanshu Yadav
 */
class ErrorItemVH(private val itemBinding: ItemLocationErrorBinding) :
    ItemViewModel<LocationErrorItemData?>() {

    private var currentData: LocationErrorItemData? = null

    fun getData(): LocationErrorItemData? = currentData

    override fun setItem(item_T: LocationErrorItemData?) {

    }
}