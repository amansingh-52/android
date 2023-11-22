package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class GooglePlacesLocationObject(
	@Expose @SerializedName("types") val types: List<String>? = null,
	@Expose @SerializedName("place_id") val placeId: String? = null,
	@Expose @SerializedName("description") var description: String? = null
): Serializable, RecyclerViewDataInterface {

	override fun getType(): Int = AddressViewHolderType.SUGGESTION_ITEM
}
