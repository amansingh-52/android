package com.grofers.customerapp.ui.screens.login

import com.blinkit.blinkitCommonsKit.base.api.interfaces.BaseApiPageFetcher
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.utils.ApiUtils

class LoginRepo: BaseApiPageFetcher<Verification>, RetrofitRepo<LoginApi>(LoginApi::class.java) {

	suspend fun verifyUser(phone: String): Verification {
		return service.verifyUser(phone)
	}

	suspend fun requestVerificationCode(phone: String): NumberVerification {
		val params: MutableMap<String, String> = HashMap()
		params[ApiConstants.Params.USER_PHONE] = phone
		params[ApiConstants.Params.BUILD_VARIANT] = ApiUtils.getBuildVariant()
		return service.requestVerificationCode(params.toMap())
	}

	suspend fun verifyPhone(requestCode: String, mPhoneNumber: String, entrySource: String?): Verification {
		val params: HashMap<String, String> = HashMap()
		params[ApiConstants.Params.VERIFY_CODE] = requestCode
		params[ApiConstants.Params.USER_PHONE] = mPhoneNumber
		params[ApiConstants.Params.ADV_ID] = DeviceInfo.getAdvertisingId()
		entrySource?.let { params[ApiConstants.Params.SOURCE] = it }
		return service.verifyPhone(params.toMap())
	}

	suspend fun verifyTruecaller(payload: String, signature: String): Verification {
		val params: HashMap<String, String> = HashMap()
		params[ApiConstants.Params.PAYLOAD] = payload
		params[ApiConstants.Params.SIGNATURE] = signature
		return service.verifyTruecaller(params.toMap())
	}

	suspend fun verifyZlogin(ztoken: String, clientId: String?): Verification {
		val params: HashMap<String, String> = HashMap()
		params[ApiConstants.Params.ZTOKEN] = ztoken
		clientId?.let {
			params[ApiConstants.Params.CLIENT_ID] = it
		}
		params[ApiConstants.Params.ADV_ID] = DeviceInfo.getAdvertisingId()
		return service.verifyZlogin(params.toMap())
	}

	suspend fun fetchUserDetails(ztoken: String, clientId: String): UserDetailResponse {
		val params: HashMap<String, String> = HashMap()
		params[ApiConstants.Params.ZTOKEN] = ztoken
		params[ApiConstants.Params.CLIENT_ID] = clientId
		return service.fetchUserDetails(params.toMap())
	}

	override suspend fun fetchPageDataFromApi(
		apiParams: ApiParams?, forceRefresh: Boolean
	): Verification? {
		return null
	}
}
