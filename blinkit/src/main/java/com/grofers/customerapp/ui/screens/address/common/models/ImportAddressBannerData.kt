package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class ImportAddressBannerData(
	val image: ImageData? = null,
	val title: TextData? = null,
	val subtitle: TextData? = null,
	val button: ButtonData? = null,
	val bgColorRes: Int? = null
): Serializable, RecyclerViewDataInterface, BaseTrackingData() {

	override fun getType(): Int {
		return ViewHolderType.IMPORT_ADDRESS_BANNER
	}
}
