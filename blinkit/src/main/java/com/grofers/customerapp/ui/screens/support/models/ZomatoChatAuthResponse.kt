package com.grofers.customerapp.ui.screens.support.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ZomatoChatAuthResponse(
	@SerializedName("accessTokenObj") @Expose val accessToken: AccessToken
) {

	data class AccessToken(
		@SerializedName("token") @Expose val token: String, @SerializedName("payload") @Expose val payload: Payload
	) {

		data class Payload(
			@SerializedName("displayName") @Expose val displayName: String,
			@SerializedName("uid") @Expose val userId: String,
			@SerializedName("clientId") @Expose val clientId: Int,
			@SerializedName("email") @Expose val email: String,
			@Expose @SerializedName("exp") val tokenExpiryTime: Long?
		)
	}
}
