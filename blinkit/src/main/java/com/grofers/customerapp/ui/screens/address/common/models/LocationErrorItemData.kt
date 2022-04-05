package com.grofers.customerapp.ui.screens.address.common.models

import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LocationErrorItemData(
    var query: String = "",
    var showErrorState: Boolean = false,
    var errorTitle: String = ResourceUtils.getString(R.string.location_not_found)
) : Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = ViewHolderType.ERROR_ITEM
}
