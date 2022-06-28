package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.ScreenType
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.views.loadingErrorOverlay.LoadingErrorOverlayDataType
import com.example.blinkitCommonsKit.base.views.loadingErrorOverlay.ApiRequestType
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabSelectedListener
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.zomato.commons.common.SingleLiveEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : BaseViewModel(),
    OnTabSelectedListener {
    val showAerobarEvent = SingleLiveEvent<Pair<Boolean, Boolean>>()
    private val _shimmerBgVisibility = MutableLiveData<Boolean>()
    val shimmerBgVisibility: LiveData<Boolean>
        get() = _shimmerBgVisibility

    private val _aerobarVisibilityLD = MutableLiveData<Boolean>()
    val aerobarVisibilityLD: LiveData<Boolean>
        get() = _aerobarVisibilityLD

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    fun fetchFeedAndConfigs(shouldFetchNearestAddress: Boolean, selectedAddress: Address?) {
        viewModelScope.launch(apiCoroutineContext) {
            val currentLocation = LatLon(
                LocationHelper.getCurrentLat(),
                LocationHelper.getCurrentLong()
            )
            viewModelScope.launch(apiCoroutineContext) {
                ConfigCall.fetchPrimaryConfigAndFeed(
                    currentLocation,
                    shouldFetchNearestAddress = shouldFetchNearestAddress,
                    selectedAddress,
                    remoteConfigUtils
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