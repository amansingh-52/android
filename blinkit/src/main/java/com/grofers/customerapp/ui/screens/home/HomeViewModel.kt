package com.grofers.customerapp.ui.screens.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.actions.PageLevelActionValidator
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.FetchApiActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.OfferStripChangePayload.InfoStripUpdateSource
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.common.models.MissingLocationPermissionPromptData
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.ui.customviews.stickyoverlay.interfaces.TranslateData
import com.blinkit.blinkitCommonsKit.utils.DateTimeUtil
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState.TRIGGERED
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.google.gson.Gson
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarHelperV2
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.screens.home.interfaces.IConfigCallVM
import com.grofers.customerapp.ui.screens.home.repository.HomeRepository
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.config.constants.FetchConfigState.AUTO_SELECT_NEAREST_ADDRESS
import com.grofers.quickdelivery.service.store.informationStripRuleset.actions.InformationStripRulesAction
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.ui.atomiclib.data.action.ActionItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(): BaseViewModel(), IScreenTypeProvider, IConfigCallVM {

	val showAerobarEventV2: MutableLiveData<Triple<Boolean, Boolean, Boolean>> = MutableLiveData()
	val showAerobarEvent = SingleLiveEvent<Pair<Boolean, Boolean>>()

	private val _shimmerBgVisibility = MutableLiveData<Boolean>()
	val shimmerBgVisibility: LiveData<Boolean>
		get() = _shimmerBgVisibility

	private val _aerobarVisibilityLD = MutableLiveData<Boolean>()
	val aerobarVisibilityLD: LiveData<Boolean>
		get() = _aerobarVisibilityLD

	private val _bottomBarVisibilityLD = MutableLiveData<TranslateData>()
	val bottomBarVisibilityLD: LiveData<TranslateData>
		get() = _bottomBarVisibilityLD

	private val _referralAction = MutableLiveData<List<ActionItemData>?>()
	val referralActionLD: LiveData<List<ActionItemData>?>
		get() = _referralAction

	private val _aerobarsData = MutableLiveData<Pair<ArrayList<AeroBarData?>, Long?>>()
	val aerobarsData: LiveData<Pair<ArrayList<AeroBarData?>, Long?>>
		get() = _aerobarsData

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	@Inject
	lateinit var homeRepository: HomeRepository

	private var missingLocationPermissionPromptData: MissingLocationPermissionPromptData? = null
	private var isLocationRequestedInThisSession = false

	val actionValidator by lazy { PageLevelActionValidator() }

	override fun fetchPrimaryConfigAndPages(
		fetchConfigState: FetchConfigState, selectedAddress: Address?, customFeedApiParams: ApiParams?
	) {
		viewModelScope.launch {
			ConfigCall.fetchConfigAndPages(
				fetchConfigState = fetchConfigState, selectedAddress = selectedAddress, customFeedApiParams
			)
		}
	}

	override fun prefetchPages() {
		viewModelScope.launch(exceptionHandlerForLogger) {
			ConfigCall.prefetchPages()
		}
	}

	fun fetchReferralPopup() {
		val gameId = PreferencesManager.get(
			CommonLib.SharedPrefsKeys.GAME_IDENTIFIER, ""
		)
		if (gameId.isNotEmpty()) {
			viewModelScope.launch(Dispatchers.IO + exceptionHandlerForLogger) {
				val params = Gson().toJsonTree(
					hashMapOf(Pair(CommonLib.SharedPrefsKeys.GAME_IDENTIFIER, gameId))
				).asJsonObject
				_referralAction.postValue(homeRepository.fetchReferralAction(params).actions)
				PreferencesManager.deleteStringNow(
					CommonLib.SharedPrefsKeys.GAME_IDENTIFIER
				)
			}
		}
	}

	fun fetchApiActionData(fetchApiData: FetchApiActionData) {
		viewModelScope.launch(Dispatchers.IO + getExceptionHandlerForFetchApi(fetchApiData.failureActions)) {
			fetchApiData.debounceTime?.let { delay(it) }

			val response = homeRepository.callBackendActionFetchApi(fetchApiData)
			fetchApiMutableLiveData.postValue(response)
		}
	}

	fun onAeroBarShown() {
		val action = InformationStripRulesAction.UpdateInfoStripData(
			isAeroBarVisible = true, source = InfoStripUpdateSource.AEROBAR
		)
		globalStore.dispatch(action)
		_aerobarVisibilityLD.value = true
	}

	fun onAeroBarHidden() {
		val action = InformationStripRulesAction.UpdateInfoStripData(
			isAeroBarVisible = false, source = InfoStripUpdateSource.AEROBAR
		)
		globalStore.dispatch(action)
		_aerobarVisibilityLD.value = false
	}

	fun onBottomBarViewStateChange(bottomBarViewData: TranslateData) {
		_bottomBarVisibilityLD.value = bottomBarViewData
	}

	private fun shouldRefreshLocationPermissionCount(noOfDays: Int) =
		DateTimeUtil.isTimestampOlderThan(getLocationPromptRefreshTimestamp(), noOfDays)

	private fun resetLocationPromptViewCount() = setLocationPromptViewCount(0)

	private fun setLocationPromptViewCount(count: Int) {
		PreferencesManager.putIntNow(
			Constants.SharedPrefsKeys.LOCATION_PROMPT_VIEW_COUNT, count
		)
	}

	private fun getLocationPromptViewCount(): Int {
		return PreferencesManager.getInt(
			Constants.SharedPrefsKeys.LOCATION_PROMPT_VIEW_COUNT, 0
		)
	}

	private fun setLocationPromptRefreshTimestamp() {
		PreferencesManager.putLongNow(
			Constants.SharedPrefsKeys.LOCATION_PROMPT_COUNT_LAST_REFRESHED_ON, System.currentTimeMillis()
		)
	}

	private fun getLocationPromptRefreshTimestamp() = PreferencesManager.getLong(
		Constants.SharedPrefsKeys.LOCATION_PROMPT_COUNT_LAST_REFRESHED_ON, 0
	)

	fun requestingLocationPrompt() {
		isLocationRequestedInThisSession = true
		setLocationPromptViewCount(getLocationPromptViewCount() + 1)
	}

	fun shouldPromptWithSystemPopup() = getMissingLocationPromptInfo()?.promptWithSystemDialog ?: false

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
				val currentPromptViewCount = if (shouldRefreshLocationPermissionCount(it.numberOfDays)) {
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

	fun triggerAppRefresh(fetchConfigState: FetchConfigState) {
		when (fetchConfigState) {
			FetchConfigState.MANUAL_LOCATION_UPDATE, FetchConfigState.IN_SESSION_LOCATION_FETCH, AUTO_SELECT_NEAREST_ADDRESS -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.MANUAL_LOCATION_CHANGE, LocationAndAddressAppRefresh(
						AddressAndLocationHelper.getSelectedAppLocation(),
						AddressAndLocationHelper.getCurrentAddress(),
						TRIGGERED
					)
				)
			}
			FetchConfigState.LOGOUT -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.LOGOUT, AppRefreshData(TRIGGERED)
				)
			}
			FetchConfigState.LOGIN -> {
				AppRefreshHelper.triggerAppRefresh(
					AppRefreshTrigger.ACCESS_TOKEN_REFRESH, AppRefreshData(TRIGGERED)
				)
			}
			else -> {
				AppRefreshHelper.triggerAppRefresh(AppRefreshTrigger.DEFAULT)
			}
		}
	}

	fun getMissingLocationPromptInfo(): MissingLocationPermissionPromptData? {

		if (missingLocationPermissionPromptData == null) {
			missingLocationPermissionPromptData = remoteConfigUtils.missingPermissionPromptInfo
		}
		return missingLocationPermissionPromptData
	}

	fun showAerobarIfPossible(notified: Boolean = false, addDelayTransition: Boolean = false) {
		showAerobarEventV2.postValue(Triple(true, notified, addDelayTransition))
	}

	fun showAerobarIfPossible(notified: Boolean = false) {
		showAerobarEvent.postValue(Pair(true, notified))
	}

	fun setLoadingOverlay() {
		_loadingErrorOverlayDataType.postValue(
			LoadingErrorOverlayDataType.LOADING(
				getScreenType(), null
			)
		)
	}

	fun setConfigLoadingErrorOverlay(fetchConfigState: FetchConfigState, customFeedApiParams: ApiParams? = null) {
		_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.ERROR(getScreenType(), {
			setLoadingOverlay()
			viewModelScope.launch {
				ConfigCall.fetchConfigAndPages(fetchConfigState, customFeedApiParams = customFeedApiParams)
			}
		}))
	}

	fun removeOverlay() {
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.NONE(getScreenType())
	}

	override fun onErrorMain(requestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(requestType, throwable)
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.ERROR(getScreenType().curate(throwable), null)
	}

	fun fetchAerobarData() {
		viewModelScope.launch(Dispatchers.IO + exceptionHandlerForLogger) {
			val aerobarDataApiResponse = homeRepository.fetchAerobarsData()
			_aerobarsData.postValue(
				Pair(
					AeroBarHelperV2.getAeroBarDataFromApiData(
						aerobarDataApiResponse.data?.aeroBarList, 0
					), aerobarDataApiResponse.data?.pollingInterval
				)
			)
		}
	}

	override fun getScreenType() = ScreenType.HomeActivity
}
