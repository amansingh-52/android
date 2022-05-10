package com.grofers.customerapp.ui.screens.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.Verification
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.BaseApiVMImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginVM (private val repo: LoginRepo): BaseApiVMImpl<Verification>(repo) {
    val requestOtpLd: LiveData<NumberVerification>
        get() = _requestOtpLd
    val verifyOtpLd: LiveData<Verification>
        get() = _verifyOtpLd
    val verifyUserLd: LiveData<Verification>
        get() = _verifyUserLd
    val verifyTruecallerLd: LiveData<Verification>
        get() = _verifyTruecallerLd

    private val _requestOtpLd = MutableLiveData<NumberVerification>()
    private val _verifyOtpLd = MutableLiveData<Verification>()
    private val _verifyUserLd = MutableLiveData<Verification>()
    private val _verifyTruecallerLd = MutableLiveData<Verification>()
    private val apiCoroutineContext = Dispatchers.IO + defaultExceptionHandler


    fun requestOtp(phone: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val requestVerificationResponse = repo.requestVerificationCode(phone)
            _requestOtpLd.postValue(requestVerificationResponse)
        }
    }

    fun verifyOtp(requestCode: String, mPhoneNumber: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val verifyOtpResponse = repo.verifyPhone(requestCode, mPhoneNumber)
            _verifyOtpLd.postValue(verifyOtpResponse)
        }
    }

    fun verifyUser(phone: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val verifyUserResponse = repo.verifyUser(phone)
            _verifyUserLd.postValue(verifyUserResponse)
        }
    }

    fun verifyTruecaller(payload: String, signature: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val verifyTrueCallerResponse = repo.verifyTruecaller(payload, signature)
            _verifyTruecallerLd.postValue(verifyTrueCallerResponse)
        }
    }

    override suspend fun handleResult(responseData: Verification, apiRequestType: ApiRequestType) {
//        TODO("Not yet implemented")
    }
}