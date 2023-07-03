package com.grofers.customerapp.ui.screens.address.common.models

import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AddressList(
	@Expose @SerializedName("addresses") var addresses: List<Address>? = null,
	@Expose @SerializedName("message") var message: String? = null,
	@Expose @SerializedName("import_address_data") var importAddressData: ImportAddressData? = null
): Serializable

data class ImportAddressData(
	@Expose @SerializedName("banner_data") val bannerData: BannerData? = null,
	@Expose @SerializedName("header_data") val headerData: HeaderData? = null,
): Serializable

data class BannerData(
	@Expose @SerializedName("title") val title: String? = null,
	@Expose @SerializedName("subtitle") val subtitle: String? = null,
	@Expose @SerializedName("image_url") val imageUrl: String? = null,
	@Expose @SerializedName("right_button_text") val rightButtonText: String? = null
): Serializable

data class HeaderData(
	@Expose @SerializedName("title") val title: String? = null,
	@Expose @SerializedName("right_button_text") val rightButtonText: String? = null
): Serializable
