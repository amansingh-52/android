package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.common.models.MissingLocationPermissionPromptData
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.utils.util.DateTimeUtil
import com.google.gson.Gson
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabSelectedListener
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.service.store.informationStripRuleset.actions.InformationStripRulesAction
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.ui.atomiclib.data.action.ActionItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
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

    private val _referralAction = MutableLiveData<List<ActionItemData>?>()
    val referralActionLD: LiveData<List<ActionItemData>?>
        get() = _referralAction

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    @Inject
    lateinit var homeRepository: HomeRepository

    private var missingLocationPermissionPromptData: MissingLocationPermissionPromptData? = null
    private var isLocationRequestedInThisSession = false

    fun fetchFeedAndConfigs(shouldFetchNearestAddress: Boolean, selectedAddress: Address?, fetchParallelFeed: Boolean = false, refreshFeedOnConfig: Boolean) {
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
                    remoteConfigUtils,
                    fetchParallelFeed,
                    refreshFeedOnConfig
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


    fun fetchReferralPopup() {
        val gameId = PreferencesManager.get(
            CommonLib.SharedPrefsKeys.GAME_IDENTIFIER,
            ""
        )
        if (gameId.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO + exceptionHandlerForLogger) {
                val params = Gson().toJsonTree(
                    hashMapOf(
                        Pair(
                            CommonLib.SharedPrefsKeys.GAME_IDENTIFIER,
                            gameId
                        )
                    )
                ).asJsonObject
                _referralAction.postValue(homeRepository.fetchReferralAction(params).actions)
                PreferencesManager.deleteStringNow(
                    CommonLib.SharedPrefsKeys.GAME_IDENTIFIER
                )
            }
        }
    }

    fun onAeroBarShown() {
        GlobalAppStore.getStore().dispatch(InformationStripRulesAction.UpdateAeroBarVisibility(true))
        _aerobarVisibilityLD.value = true
    }

    fun onAeroBarHidden() {
        GlobalAppStore.getStore().dispatch(InformationStripRulesAction.UpdateAeroBarVisibility(false))
        _aerobarVisibilityLD.value = false
    }

    override fun onTabSelected(tabData: BottomTabData?) {
        tabData?.let {
            showAerobarIfPossible(tabData.position)
        }
    }

    private fun shouldRefreshLocationPermissionCount(noOfDays: Int) =
        DateTimeUtil.isTimestampOlderThan(getLocationPromptRefreshTimestamp(), noOfDays)

    private fun resetLocationPromptViewCount() = setLocationPromptViewCount(0)

    private fun setLocationPromptViewCount(count: Int) {
        PreferencesManager.putIntNow(
            Constants.SharedPrefsKeys.LOCATION_PROMPT_VIEW_COUNT,
            count
        )
    }

    private fun getLocationPromptViewCount(): Int {
        return PreferencesManager.getInt(
            Constants.SharedPrefsKeys.LOCATION_PROMPT_VIEW_COUNT,
            0
        )
    }

    private fun setLocationPromptRefreshTimestamp() {
        PreferencesManager.putLongNow(
            Constants.SharedPrefsKeys.LOCATION_PROMPT_COUNT_LAST_REFRESHED_ON,
            System.currentTimeMillis()
        )
    }

    private fun getLocationPromptRefreshTimestamp() = PreferencesManager.getLong(
        Constants.SharedPrefsKeys.LOCATION_PROMPT_COUNT_LAST_REFRESHED_ON,
        0
    )


    fun requestingLocationPrompt() {
        isLocationRequestedInThisSession = true
        setLocationPromptViewCount(getLocationPromptViewCount() + 1)
    }

    fun shouldPromptWithSystemPopup() =
        getMissingLocationPromptInfo()?.promptWithSystemDialog ?: false

    fun canShowLocationPermission(): Boolean {
        if (getLocationPromptRefreshTimestamp() == 0L) {
            isLocationRequestedInThisSession = true
            setLocationPromptRefreshTimestamp()
            return false
        }
        return !isLocationRequestedInThisSession && getMissingLocationPromptInfo()?.let {
            if (it.frequency < 0 || it.numberOfDays < 0) {
                true
            } else {
                val currentPromptViewCount =
                    if (shouldRefreshLocationPermissionCount(it.numberOfDays)) {
                        setLocationPromptRefreshTimestamp()
                        resetLocationPromptViewCount()
                        0
                    } else {
                        getLocationPromptViewCount()
                    }
                it.frequency > currentPromptViewCount
            }
        } ?: false
    }

    fun getMissingLocationPromptInfo(): MissingLocationPermissionPromptData? {

        if (missingLocationPermissionPromptData == null) {
            missingLocationPermissionPromptData = remoteConfigUtils.missingPermissionPromptInfo
        }
        return missingLocationPermissionPromptData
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