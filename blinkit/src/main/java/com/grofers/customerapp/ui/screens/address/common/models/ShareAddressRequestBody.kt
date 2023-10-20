package com.grofers.customerapp.ui.screens.address.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ShareAddressRequestBody(
	@Expose @SerializedName("address_id") val addressId: String
): Serializable
