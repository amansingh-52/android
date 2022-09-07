package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class SectionHeaderData(
    var title: ZTextData? = null,
    var topSpacing: Int? = null,
): Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = ViewHolderType.SECTION_HEADER
}