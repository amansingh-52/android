package com.grofers.customerapp.ui.screens.login.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.common.User
import com.grofers.customerapp.common.models.application.UserAttributes
import com.zomato.ui.atomiclib.data.action.ActionItemData
import java.io.Serializable

data class Verification(
	@Expose @SerializedName("access_token") var accessToken: String? = null,
	@Expose @SerializedName("message") var message: String? = null,
	@Expose @SerializedName("success") var isSuccess: Boolean = false,
	@Expose @SerializedName("user") var user: User? = null,
	@Expose @SerializedName("verified") var isVerified: Boolean = false,
	@Expose @SerializedName("referral_valid") var isReferralValid: Boolean = false,
	@Expose @SerializedName("referee_benefit") var refereeBenefit: String? = null,
	@Expose @SerializedName("referral_code") var referralCode: String? = null,
	@Expose @SerializedName("user_profile_data") var userAttributes: UserAttributes? = null,
	@Expose @SerializedName("post_login_actions") var postLoginActions: List<ActionItemData>? = null
): Serializable
