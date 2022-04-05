package com.grofers.customerapp.ui.screens.userAddresses.viewHolders

import android.view.View
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ItemLocationHeaderBinding
import com.grofers.customerapp.ui.screens.userAddresses.models.LocationTextIconData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setTextData

/**
 * Created by Himanshu Yadav
 */
class LocationSectionHeaderVH(private val itemBinding: ItemLocationHeaderBinding) :
    ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null

    fun getData(): LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T

        currentData?.let { headerData ->
            itemBinding.locationItem.setTextData(headerData.title)
            val paddingTop = headerData.topSpacing ?: ResourceUtils.getDimension(R.dimen.padding_12).toInt()
            val paddingStart = ResourceUtils.getDimension(R.dimen.padding_12).toInt()
            val paddingEnd = ResourceUtils.getDimension(R.dimen.padding_12).toInt()
            itemBinding.locationItem.setPadding(paddingStart,paddingTop,paddingEnd,0)
            itemBinding.locationItemSeparator.visibility = View.GONE
        }
    }
}