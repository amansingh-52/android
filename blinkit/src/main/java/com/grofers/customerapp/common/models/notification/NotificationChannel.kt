package com.grofers.customerapp.common.models.notification

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class NotificationChannel(
	@SerializedName("id") var id: String? = null,

	@SerializedName("name") var name: String? = null,

	@SerializedName("desc") var description: String? = null,

	@SerializedName("importance") var importance: Int = 0
): Serializable
