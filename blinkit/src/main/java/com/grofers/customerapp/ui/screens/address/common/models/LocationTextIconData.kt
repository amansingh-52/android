package com.grofers.customerapp.ui.screens.address.common.models

import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LocationTextIconData(
	var loading: Boolean = false,
	var title: ZTextData? = null,
	var icon: ZIconData? = null,
	val itemType: Int,
	val layoutConfigData: LayoutConfigData = LayoutConfigData(),
	val iconLayoutConfigData: LayoutConfigData = LayoutConfigData(),
	val bgResId: Int? = null,
	val showSeparator: Boolean = false
): Serializable, RecyclerViewDataInterface {

	override fun getType(): Int = itemType
}
