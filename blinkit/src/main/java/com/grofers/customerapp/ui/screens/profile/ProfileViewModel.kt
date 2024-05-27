package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseRvDataHolderImpl
import com.blinkit.blinkitCommonsKit.models.LocationAndAddress
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.config.userstate.AppUserState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
	private val apiFetcher: ProfileRepository,
): BaseRvDataHolderImpl<ProfileResponse>(apiFetcher, apiFetcher) {

	private val _isUserLogoutSuccess: MutableLiveData<Boolean> = MutableLiveData()
	val isUserLogoutSuccess: LiveData<Boolean>
		get() = _isUserLogoutSuccess
	private val _isUserLoginSuccess = MutableLiveData<Boolean>()
	val isUserLoginSuccess: LiveData<Boolean>
		get() = _isUserLoginSuccess

	fun fetchMockData(emptyJsonString: String) {
		viewModelScope.launch {
			handleResponseBase(ApiRequestType.DEFAULT, responseData = apiFetcher.fetchMockProfile(emptyJsonString))
		}
	}

	override fun onUserAccessTokenRefresh() {
		_isUserLoginSuccess.value = true
		super.onUserAccessTokenRefresh()
	}

	override fun onUserLogout() {}

	override fun onAddressChanged(locationAndAddress: LocationAndAddress) {}

	fun fetchLogoutResponse(shouldLogoutFromAllDevices: Boolean = false) {
		viewModelScope.launch(apiCoroutineContext) {
			val state = AppUserState.logoutUser(shouldLogoutFromAllDevices = shouldLogoutFromAllDevices)
			_isUserLogoutSuccess.postValue(state)
			_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
		}
	}

	override fun getScreenType(): ScreenType = ScreenType.Profile
}
