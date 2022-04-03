package com.grofers.customerapp.ui.screens.userAddresses.models

import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LocationTextIconData(
    var loading: Boolean = false,
    var title: String? = null,
    var icon: IconData? = null,
    val itemType: Int
): Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = itemType
}
