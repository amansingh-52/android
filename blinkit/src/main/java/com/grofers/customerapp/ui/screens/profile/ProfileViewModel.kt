package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.models.LocationAndAddress
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.grofers.customerapp.common.logoutCall.AppLogout
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.ui.base.payments.BasePaymentViewModel
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apiFetcher: ProfileRepository,
    paymentRepo: PaymentRepository,
) :
    BasePaymentViewModel<ProfileResponse>(apiFetcher, apiFetcher, paymentRepo) {

    private val _userLogoutEvent: MutableLiveData<Boolean> = MutableLiveData()
    val userLogoutEvent: LiveData<Boolean>
        get() = _userLogoutEvent
    private val _isUserLogoutSuccess: MutableLiveData<Boolean> = MutableLiveData()
    val isUserLogoutSuccess: LiveData<Boolean>
        get() = _isUserLogoutSuccess
    private val _isUserLoginSuccess = MutableLiveData<Boolean>()
    val isUserLoginSuccess: LiveData<Boolean>
        get() = _isUserLoginSuccess

    fun fetchMockData(emptyJsonString: String) {
        viewModelScope.launch {
            handleResponseBase(apiFetcher.fetchMockProfile(emptyJsonString), ApiRequestType.DEFAULT)
        }
    }

    override fun onUserAccessTokenRefresh() {
        createPaymentsClient()
        _isUserLoginSuccess.value = true
        super.onUserAccessTokenRefresh()
    }

    override fun onUserLogout() {
        _userLogoutEvent.value = true
    }

    override fun onAddressChange(locationAndAddress: LocationAndAddress) {}

    fun fetchLogoutResponse() {
        viewModelScope.launch(exceptionLoggingCoroutineContext) {
            val state = AppLogout.logoutUser()
            _isUserLogoutSuccess.postValue(state)
            _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
        }
    }
}