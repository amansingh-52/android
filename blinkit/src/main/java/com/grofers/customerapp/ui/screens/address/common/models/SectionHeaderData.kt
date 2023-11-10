package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class SectionHeaderData(
	var title: ZTextData? = null,
): Serializable, RecyclerViewDataInterface {

	override fun getType(): Int = AddressViewHolderType.SECTION_HEADER
}
