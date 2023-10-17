package com.grofers.customerapp.ui.screens.address.common.models

import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LocationTextIconData(
	val title: ZTextData? = null,
	val leftIcon: ZIconData? = null,
	val rightIcon: ZIconData? = null,
	val itemType: Int,
): Serializable, RecyclerViewDataInterface {

	override fun getType(): Int = itemType
}
