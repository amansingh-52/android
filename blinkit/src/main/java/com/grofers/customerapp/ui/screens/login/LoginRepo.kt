package com.grofers.customerapp.ui.screens.login

import com.blinkit.blinkitCommonsKit.base.ApiParams
import com.blinkit.blinkitCommonsKit.base.BaseApiPageFetcher
import com.grofers.customerapp.common.api.ApiConstants
import com.blinkit.blinkitCommonsKit.network.NetworkConstants
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.customerapp.utils.ApiUtils
import com.grofers.quickdelivery.base.*
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder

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

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): Verification? {
        return null
    }
}