package com.grofers.customerapp.ui.aerobar.v2.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AerobarApiResponse(
	@Expose @SerializedName("data") val data: AerobarsData?
): Serializable

data class AerobarsData(
	@Expose @SerializedName("aerobars") var aeroBarList: ArrayList<AeroBarApiDataV2>? = ArrayList(),
	@Expose @SerializedName("polling_interval") val pollingInterval: Long? = 0
): Serializable
