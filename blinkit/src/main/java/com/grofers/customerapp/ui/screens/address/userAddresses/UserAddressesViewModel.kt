package com.grofers.customerapp.ui.screens.address.userAddresses

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.blinkit.blinkitCommonsCode.common.address.models.AddressTooltipType
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.blinkit.blinkitCommonsKit.network.helpers.ExceptionHandlerHelper
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.grofers.customerapp.R
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants as PrefConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.service.api.Constants
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.zomato.commons.helpers.ResourceUtils
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UserAddressesViewModel(private val apiLocationRepo: LocationRepo): BaseViewModel(), IScreenTypeProvider {

	private val _userAddressesLiveData: MutableLiveData<AddressList> = MutableLiveData()
	private var starterConfig = UserAddressStarterConfig(pageSource = SearchActivityStarterConfig.SOURCE_PROFILE)

	val shareAddressResponseLd: LiveData<Pair<Int, FetchApiResponseModel?>>
		get() = _shareAddressResponseLd
	private val _shareAddressResponseLd = MutableLiveData<Pair<Int, FetchApiResponseModel?>>()
	val userAddressesLiveData: LiveData<AddressList>
		get() = _userAddressesLiveData

	private val _deleteAddressLiveData: MutableLiveData<String?> = MutableLiveData()
	val deleteAddressLiveData: LiveData<String?>
		get() = _deleteAddressLiveData

	fun fetchUserAddresses(onInfoUpdate: Boolean = false) {
		if (onInfoUpdate.not()) {
			_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.LOADING(getScreenType())
		}

		viewModelScope.launch(apiCoroutineContext) {
			when {
				LoginSignUpUtils.isUserLoggedIn() -> {
					val userAddressList = apiLocationRepo.fetchUserAddressList(starterConfig.pageSource)
					userAddressList.addresses?.forEachIndexed { index, address ->
						address.showBackground = true
						address.uiData?.animateOnTouch = false
						address.addressType = ViewHolderType.SAVED_LOCATION_ITEM
						address.uiData?.showBorderAnimation =
							(starterConfig.highlightedAddressIds?.contains(address.id.toLong()) == true)
						address.uiData?.tooltipType = AddressUtils.getTooltipType(address, index)
					}
					if (starterConfig.areZAddressesImported) {
						AddressUtils.trackZAddressesAdded(userAddressList, starterConfig.highlightedAddressIds)
					}
					AddressUtils.reorderAddresses(
						userAddressList, starterConfig.highlightedAddressIds ?: listOf(
							LocationHelper.getCurrentAddressId().toLong()
						)
					)
					_loadingErrorOverlayDataType.postValue(
						if (userAddressList.addresses.isNullOrEmpty()) LoadingErrorOverlayDataType.EMPTY(
							getScreenType()
						)
						else LoadingErrorOverlayDataType.NONE(getScreenType())
					)
					_userAddressesLiveData.postValue(userAddressList)
				}
			}
		}
	}

	fun deleteUserAddress(addressId: String?) {
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.LOADING(getScreenType())
		viewModelScope.launch(apiCoroutineContext) {
			addressId?.let { id ->
				val deleteAddressResponse = apiLocationRepo.deleteUserAddress(id)
				_deleteAddressLiveData.postValue(if (deleteAddressResponse.isSuccessful) id else null)
				_loadingErrorOverlayDataType.postValue(
					LoadingErrorOverlayDataType.NONE(getScreenType())
				)
			}
		}
	}

	fun updateStarterConfig(config: UserAddressStarterConfig) {
		starterConfig = config
	}

	override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(apiRequestType, throwable)
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.ERROR(getScreenType().curate(throwable), null)
	}

	override fun getScreenType() =
		ScreenType.Others.get("${Constants.GrofersApi.PATH_ADDRESSES_V4}/${starterConfig.pageSource}")

	fun fetchShareAddressData(id: Int) {
		viewModelScope.launch(Dispatchers.IO + getShareAddressExceptionHandler(id)) {
			_shareAddressResponseLd.postValue(Pair(id, apiLocationRepo.getShareAddressData(id.toString())))
		}
	}

	private fun getShareAddressExceptionHandler(id: Int): CoroutineExceptionHandler {
		return ExceptionHandlerHelper.BlinkitApiCoroutineExceptionHandler { _, throwable ->
			viewModelScope.launch(Dispatchers.Main) {
				showToast(throwable.message ?: ResourceUtils.getString(R.string.something_went_wrong_please_try_again))
			}
			_shareAddressResponseLd.postValue(Pair(id, null))
		}
	}
}
