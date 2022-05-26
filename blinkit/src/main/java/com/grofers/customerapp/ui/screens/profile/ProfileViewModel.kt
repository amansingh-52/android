package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.views.loadingerroroverlay.LoadingErrorOverlayDataType
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.grofers.quickdelivery.ui.base.payments.BasePaymentViewModel
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import com.zomato.commons.logging.ZCrashLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apiFetcher: ProfileRepository,
    paymentRepo: PaymentRepository,
) :
    BasePaymentViewModel<ProfileResponse>(apiFetcher, apiFetcher, paymentRepo) {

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
            createPaymentsClient(callback = null)
        }
        super.onUserAccessTokenRefresh()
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
                BlinkitAnalyticsLibCommunicatorImpl.onAppLogout()
                BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
                    UserModel(
                        null,
                        AnalyticsDefaultValue.STRING.value,
                        AnalyticsDefaultValue.STRING.value
                    )
                )
                ZCrashLogger.setUserIdentifier("null")
                ZCrashLogger.setString(CommonLib.SharedPrefsKeys.USER_ID, "null")
                deletePaymentsClient()
            }
            _isUserLogoutSuccess.postValue(isLogoutSuccessful)
            _loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.NONE(getScreenType())
        }
    }
}