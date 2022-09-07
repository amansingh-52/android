package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class SeeMoreData(
    val title: String? = null,
    val bgColor: String? = null,
    val borderColor: String? = null,
    val titleColor: String? = null
) : Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = ViewHolderType.SEE_MORE
}