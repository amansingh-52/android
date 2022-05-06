package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabSelectedListener
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.ScreenType
import com.grofers.quickdelivery.base.views.loadingerroroverlay.LoadingErrorOverlayDataType
import com.zomato.commons.common.SingleLiveEvent
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: HomeRepository) : BaseViewModel(),
    OnTabSelectedListener {
    val showAerobarEvent = SingleLiveEvent<Pair<Boolean, Boolean>>()
    private val _shimmerBgVisibility = MutableLiveData<Boolean>()
    val shimmerBgVisibility: LiveData<Boolean>
        get() = _shimmerBgVisibility

    private val _aerobarVisibilityLD = MutableLiveData<Boolean>()
    val aerobarVisibilityLD: LiveData<Boolean>
        get() = _aerobarVisibilityLD

    fun fetchConfigs(shouldFetchNearestAddress: Boolean, previousLatLon: LatLon?) {
        viewModelScope.launch(apiCoroutineContext) {
            val currentLocation = LatLon(
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
                PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.LONGITUDE, "0.0"
                )
            )
            viewModelScope.launch(apiCoroutineContext) {
                ConfigCall.fetchPrimaryConfig(
                    currentLocation,
                    shouldFetchNearestAddress = shouldFetchNearestAddress,
                    previousLatLon
                )
            }
            viewModelScope.launch(apiCoroutineContext) {
                ConfigCall.fetchSecondaryConfig(
                    PreferencesManager.get(
                        CommonLib.SharedPrefsKeys.OFFER_ZONE_LAST_VISIT_TS,
                        "0"
                    )
                )
            }
        }
    }
    fun onAeroBarShown() {
        _aerobarVisibilityLD.value = true
    }

    fun onAeroBarHidden() {
        _aerobarVisibilityLD.value = false
    }

    fun getLocationInfo(id: String?, lat: String?, lon: String?) {
        _shimmerBgVisibility.value = true

        viewModelScope.launch(apiCoroutineContext) {
            val response = repository.getLocationInfo(id, lat, lon)

            val address = Address(
                lat = response.coordinate.lat,
                lon = response.coordinate.lon,
                addressLineFirst = response.displayAddress.addressLine,
                addressLineSecond = response.displayAddress.description
            )
            LocationHelper.onLocationChanged(address)
            AddressUtils.sendAddressToQdSdk(address)
            _shimmerBgVisibility.postValue(false)
        }
    }

    override fun onTabSelected(tabData: BottomTabData?) {
        tabData?.let {
            showAerobarIfPossible(tabData.position)
        }
    }

    fun showAerobarIfPossible(position: Int, notified: Boolean = false) {
        val tab = "home-tab"
        showAerobarEvent.postValue(Pair(canShowAerobarForTab(tab), notified))
    }

    private fun canShowAerobarForTab(tabId: String): Boolean {
        return when (tabId) {
            BottomTabIds.HOME_TAB.route -> true
            else -> false
        }
    }

    fun setLocationError() {
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.ERROR(getScreenType(), null)
    }

    fun setLoadingOverlay() {
        _loadingErrorOverlayDataType.postValue(
            LoadingErrorOverlayDataType.LOADING(
                getScreenType(),
                null
            )
        )
    }

    fun removeOverlay() {
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.NONE(getScreenType())
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.ERROR(getScreenType(), null)
    }

    private fun getScreenType() = ScreenType.HOME_ACTIVITY

}