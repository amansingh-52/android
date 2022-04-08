package com.grofers.customerapp.ui.screens.address.common.viewHolders

import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ItemAddressLoaderBinding
import com.grofers.customerapp.ui.screens.address.common.models.LoaderItemData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel

class LoaderVH(private val itemBinding: ItemAddressLoaderBinding) : ItemViewModel<LoaderItemData?>()  {

    override fun setItem(item_T: LoaderItemData?) {
        item_T?.let {
            itemBinding.progress.visibleGoneIf(it.show)
        }
    }
}