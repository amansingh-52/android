package com.grofers.customerapp.ui.screens.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseApiVMImpl
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.grofers.customerapp.ui.screens.login.models.NumberVerification
import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.grofers.customerapp.ui.screens.login.models.Verification
import kotlinx.coroutines.launch

class LoginVM(private val repo: LoginRepo): BaseApiVMImpl<Verification>(repo) {

	val showLoader: LiveData<Boolean>
		get() = _showLoader
	val requestOtpLd: LiveData<NumberVerification>
		get() = _requestOtpLd
	val verifyOtpLd: LiveData<Verification>
		get() = _verifyOtpLd
	val verifyUserLd: LiveData<Verification>
		get() = _verifyUserLd
	val verifyTruecallerLd: LiveData<Verification>
		get() = _verifyTruecallerLd
	val verifyZloginLd: LiveData<Verification>
		get() = _verifyZloginLd
	val isErrorLd: LiveData<Boolean>
		get() = _isErrorLd
	val fetchUserDetailsLd: LiveData<UserDetailResponse>
		get() = _fetchUserDetailsLd

	private val _showLoader = MutableLiveData<Boolean>()

	private var _requestOtpLd = MutableLiveData<NumberVerification>()
	private val _verifyOtpLd = MutableLiveData<Verification>()
	private val _verifyUserLd = MutableLiveData<Verification>()
	private val _verifyTruecallerLd = MutableLiveData<Verification>()
	private val _verifyZloginLd = MutableLiveData<Verification>()
	private val _isErrorLd = MutableLiveData<Boolean>(false)
	private val _fetchUserDetailsLd = MutableLiveData<UserDetailResponse>()

	fun resetRequestOtp() {
		_requestOtpLd = MutableLiveData<NumberVerification>()
	}

	fun setShowLoaderValue(showLoader: Boolean) {
		_showLoader.value = showLoader
	}

	fun requestOtp(phone: String) {
		viewModelScope.launch(apiCoroutineContext) {
			val requestVerificationResponse = repo.requestVerificationCode(phone)
			_requestOtpLd.postValue(requestVerificationResponse)
		}
	}

	fun verifyOtp(requestCode: String, mPhoneNumber: String, source: String?) {
		viewModelScope.launch(apiCoroutineContext) {
			val verifyOtpResponse = repo.verifyPhone(requestCode, mPhoneNumber, source)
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

	fun verifyZlogin(ztoken: String, clientId: String?) {
		_showLoader.postValue(true)
		viewModelScope.launch(apiCoroutineContext) {
			val verifyZloginResponse = repo.verifyZlogin(ztoken, clientId)
			_verifyZloginLd.postValue(verifyZloginResponse)
		}
	}

	override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(apiRequestType, throwable)
		_isErrorLd.postValue(true)
		_showLoader.postValue(false)
	}

	fun setButtonLoader(showLoader: Boolean) {
		_showLoader.postValue(showLoader)
	}

	override suspend fun handleResult(responseData: Verification, apiRequestType: ApiRequestType) {
//        TODO("Not yet implemented")
	}

	fun fetchUserDetails(ztoken: String, clientId: String) {
		_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.LOADING(getScreenType()))
		viewModelScope.launch(apiCoroutineContext) {
			val fetchUserDetailsResponse = repo.fetchUserDetails(ztoken, clientId)
			if (fetchUserDetailsResponse.success == true) {
				if (fetchUserDetailsResponse.data?.valid == true) {
					_loadingErrorOverlayDataType.postValue(
						LoadingErrorOverlayDataType.NONE(
							getScreenType()
						)
					)
				}
			}
			_fetchUserDetailsLd.postValue(fetchUserDetailsResponse)
		}
	}

}
