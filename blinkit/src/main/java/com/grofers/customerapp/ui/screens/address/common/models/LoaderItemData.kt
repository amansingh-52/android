package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class LoaderItemData(
	val show: Boolean = false
): Serializable, RecyclerViewDataInterface {

	override fun getType(): Int = AddressViewHolderType.LOADER
}
