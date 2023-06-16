package com.grofers.customerapp.ui.screens.address.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.zomato.ui.atomiclib.data.action.ActionItemData
import java.io.Serializable

data class SubmitZAddressResponse(
	@Expose @SerializedName("success") val success: Boolean? = null,
	@Expose @SerializedName("message") val message: String? = null,
	@Expose @SerializedName("actions") val actions: List<ActionItemData> = mutableListOf(),
	@Expose @SerializedName("address_ids") val addressIds: List<Long> = mutableListOf()
): Serializable
