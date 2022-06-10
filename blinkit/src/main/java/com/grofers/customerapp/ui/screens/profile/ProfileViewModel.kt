package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.views.loadingErrorOverlay.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.common.models.LocationAndAddress
import com.example.blinkitCommonsKit.base.views.loadingErrorOverlay.ApiRequestType
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.logoutCall.AppLogout
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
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

    fun fetchMockData(emptyJsonString: String) {
        viewModelScope.launch {
            handleResponseBase(apiFetcher.fetchMockProfile(emptyJsonString), ApiRequestType.DEFAULT)
        }
    }

    override fun onUserAccessTokenRefresh() {
        viewModelScope.launch(apiCoroutineContext) {
            createPaymentsClient()
        }
        super.onUserAccessTokenRefresh()
    }

    override fun onUserLogout() {
        _userLogoutEvent.value = true
    }

    override fun onAddressChange(locationAndAddress: LocationAndAddress) {}

    fun fetchLogoutResponse() {
        viewModelScope.launch {
            val state = AppLogout.logoutUser()
            _isUserLogoutSuccess.postValue(state)
            _loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.NONE(getScreenType())
        }
    }
}