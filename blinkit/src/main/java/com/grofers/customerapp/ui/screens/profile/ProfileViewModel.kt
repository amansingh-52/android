package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.views.loadingerroroverlay.LoadingErrorOverlayDataType
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import com.grofers.quickdelivery.ui.base.payments.PaymentViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import payments.zomato.commons.paymentkitutils.PaymentsResponseListener
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apiFetcher: ProfileRepository,
    paymentRepo: PaymentRepository,
) :
    PaymentViewModel<ProfileResponse>(apiFetcher, apiFetcher, paymentRepo) {

    private val _isUserLogoutSuccess: MutableLiveData<Boolean> = MutableLiveData()
    val isUserLogoutSuccess: LiveData<Boolean>
        get() = _isUserLogoutSuccess

    fun fetchMockData(emptyJsonString: String) {
        viewModelScope.launch {
            handleResponseBase(apiFetcher.fetchMockProfile(emptyJsonString), ApiRequestType.DEFAULT)
        }
    }

    override fun onAddressChange(locationAndAddress: LocationAndAddress) {}
    
    fun fetchLogoutResponse() {
        viewModelScope.launch {
            val isLogoutSuccessful = apiFetcher.fetchLogoutData().success ?: false
            if (isLogoutSuccessful && LoginSignUpUtils.isUserLoggedIn()) {
                ConfigCall.invalidate()
                viewModelScope.launch(Dispatchers.Main) {
                    LoginSignUpUtils.logoutUser(false)
                }
                QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
            }
            _isUserLogoutSuccess.postValue(isLogoutSuccessful)
            _loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.NONE(getScreenType())
        }
    }

    override fun getDefaultPaymentInstrumentListener():PaymentsResponseListener.DefaultPaymentMethod? = null
    override fun getCartId(): String = ""
    override fun getCartAmount(): Double = 0.0
    override fun startPaymentsLoading() {}
    override fun finishPaymentsLoading() {}
}