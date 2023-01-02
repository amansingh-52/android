package com.grofers.customerapp.ui.screens.login

import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.blinkit.blinkitCommonsKit.base.api.interfaces.BaseApiPageFetcher
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.common.api.ApiConstants
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.utils.ApiUtils
import com.grofers.quickdelivery.base.RetrofitRepo

class LoginRepo: BaseApiPageFetcher<Verification>, RetrofitRepo<LoginApi>(LoginApi::class.java, NetworkConstants.BLINKIT_TAG) {
    suspend fun verifyUser(phone: String): Verification {
        return service.verifyUser(phone)
    }

    suspend fun requestVerificationCode(phone: String): NumberVerification {
        val params: MutableMap<String, String> = HashMap()
        params[ApiConstants.Params.USER_PHONE] = phone
        params[ApiConstants.Params.BUILD_VARIANT] = ApiUtils.getBuildVariant()
        return service.requestVerificationCode(params.toMap())
    }

    suspend fun verifyPhone(requestCode: String, mPhoneNumber: String): Verification {
        val params: HashMap<String, String> = HashMap()
        params[ApiConstants.Params.VERIFY_CODE] = requestCode
        params[ApiConstants.Params.USER_PHONE] = mPhoneNumber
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
        return service.verifyZlogin(params.toMap())
    }

    suspend fun fetchUserDetails(ztoken: String, clientId: String): UserDetailResponse {
        val params: HashMap<String, String> = HashMap()
        params[ApiConstants.Params.ZTOKEN] = ztoken
        params[ApiConstants.Params.CLIENT_ID] = clientId
        return service.fetchUserDetails(params.toMap())
    }

    override suspend fun fetchPageDataFromApi(
        apiParams: ApiParams?,
        forceRefresh: Boolean
    ): Verification? {
        return null
    }
}