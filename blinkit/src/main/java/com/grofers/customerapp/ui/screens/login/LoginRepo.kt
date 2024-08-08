package com.grofers.customerapp.ui.screens.login

import com.blinkit.base.utility.extensions.toObject
import com.blinkit.blinkitCommonsKit.base.api.interfaces.BaseApiPageFetcher
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.commonWidgetizedUiKit.models.actions.CountryCode
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import com.blinkit.network.repository.NetworkKitRepository
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.transformers.CountryCodeBottomSheetTransformer
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.utils.ApiUtils

class LoginRepo: BaseApiPageFetcher<Verification>, NetworkKitRepository<LoginApi>(LoginApi::class.java) {

	suspend fun verifyUser(phone: String, countryCode: String): Verification {
		return service.verifyUser(phone, countryCode)
	}

	suspend fun requestVerificationCode(phone: String, countryCode: String): NumberVerification {
		val params: MutableMap<String, String> = HashMap()
		params[ApiConstants.Params.USER_PHONE] = phone
		params[ApiConstants.Params.COUNTRY_CODE] = countryCode
		params[ApiConstants.Params.BUILD_VARIANT] = ApiUtils.getBuildVariant()
		return service.requestVerificationCode(params.toMap())
	}

	suspend fun verifyPhone(
		requestCode: String, mPhoneNumber: String, countryCode: String, entrySource: String?
	): Verification {
		val params: HashMap<String, String> = HashMap()
		params[ApiConstants.Params.VERIFY_CODE] = requestCode
		params[ApiConstants.Params.USER_PHONE] = mPhoneNumber
		params[ApiConstants.Params.COUNTRY_CODE] = countryCode
		params[ApiConstants.Params.ADV_ID] = DeviceInfo.getAdvertisingId()
		entrySource?.let { params[ApiConstants.Params.SOURCE] = it }
		return service.verifyPhone(params.toMap())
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

	fun fetchCountryCodeResponse(disabledCountries: List<Int>?): CwBasePageResponse {
		val disabledCountriesList = disabledCountries.orEmpty()
		val countryCodeList = BlinkitApplication.getApplicationContext().assets
			.open("login/login_code.json")
			.bufferedReader()
			.use { it.readText() }
			.toObject<List<CountryCode>>()
			?.filter { it.id !in disabledCountriesList }
		return CountryCodeBottomSheetTransformer.transformCwPageResponse(countryCodeList)
	}

	override suspend fun fetchPageDataFromApi(apiParams: ApiParams?, forceRefresh: Boolean): Verification? = null
}
