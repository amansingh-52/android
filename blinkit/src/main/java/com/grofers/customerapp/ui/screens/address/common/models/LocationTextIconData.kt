package com.grofers.customerapp.ui.screens.address.common.models

import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LocationTextIconData(
    var loading: Boolean = false,
    var title: ZTextData? = null,
    var icon: ZIconData? = null,
    var topSpacing: Int? = null,
    val itemType: Int
): Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = itemType
}
