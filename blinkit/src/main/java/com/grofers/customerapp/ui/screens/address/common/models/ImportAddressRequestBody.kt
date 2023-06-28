package com.grofers.customerapp.ui.screens.address.common.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ImportAddressRequestBody(
	@Expose @SerializedName("addresses") val addresses: List<AddressRequestBody>,
	@Expose @SerializedName("total_address_count") val addressesCount: Int,
): Serializable

data class AddressRequestBody(
	@Expose @SerializedName("name") val name: String? = null,
	@Expose @SerializedName("longitude") val lon: Double,
	@Expose @SerializedName("latitude") val lat: Double,
	@Expose @SerializedName("landmark") val landmark: String? = null,
	@Expose @SerializedName("label") val label: String? = null,
	@Expose @SerializedName("label_id") val labelId: String? = null,
	@Expose @SerializedName("line2") val line2: String? = null,
	@Expose @SerializedName("line1") val line1: String? = null,
	@Expose @SerializedName("address_meta") val addressMeta: Map<String, Any?>? = null,
	@Expose @SerializedName("display_address") val displayAddress: String? = null,
	@Expose @SerializedName("corrected_location_info") val correctedLocationInfo: Map<String, Any>? = null,
): Serializable
