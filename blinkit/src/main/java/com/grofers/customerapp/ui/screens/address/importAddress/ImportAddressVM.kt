package com.grofers.customerapp.ui.screens.address.importAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.models.PageMeta
import com.blinkit.blinkitCommonsKit.network.helpers.ExceptionHandlerHelper
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.AddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.SubmitZAddressResponse
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ImportAddressVM(private val repo: ImportAddressRepo): BaseViewModel(), IScreenTypeProvider {

	val responseLd: LiveData<AddressList>
		get() = _responseLd
	private val _responseLd = MutableLiveData<AddressList>()

	val submitErrorThrowableLd: LiveData<Throwable>
		get() = _submitErrorThrowableLd
	private val _submitErrorThrowableLd = MutableLiveData<Throwable>()

	val importAddressResponseLd: LiveData<SubmitZAddressResponse>
		get() = _importAddressResponseLd
	private val _importAddressResponseLd = MutableLiveData<SubmitZAddressResponse>()

	val showSubmitLoaderLd: LiveData<Boolean>
		get() = _showSubmitLoaderLd
	private val _showSubmitLoaderLd = MutableLiveData<Boolean>()

	val importedAddressesMapLd: LiveData<MutableMap<String, Address>>
		get() = _importedAddressesMapLd

	private val _importedAddressesMapLd = MutableLiveData<MutableMap<String, Address>>(mutableMapOf())

	fun fetchInitialData() {
		viewModelScope.launch(apiCoroutineContext) {
			_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.LOADING(getScreenType()))
			val data = repo.getImportedAddresses()
			if (data.addresses.isNullOrEmpty()) {
				_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.EMPTY(getScreenType()))
			} else {
				_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
			}
			_pageTrackingMetaLd.postValue(
				PageMeta(
					name = ImportAddressFragment.IMPORT_ADDRESS_FRAGMENT,
					customData = hashMapOf(EventConstants.Key.ADDRESS_COUNT to (data.addresses?.size ?: 0))
				)
			)
			_responseLd.postValue(data)
		}
	}

	fun addAddressToMap(id: String) {
		_responseLd.value?.addresses?.find { it.uiData?.formId == id }?.let { address ->
			_importedAddressesMapLd.value?.let {
				it[id] = address
				_importedAddressesMapLd.postValue(it)
			}
		}
	}

	fun removeAddressFromMap(id: String) {
		_importedAddressesMapLd.value?.let { map ->
			map.remove(id)?.also {
				_importedAddressesMapLd.postValue(map)
			}
		}
	}

	fun applyTransformation(data: AddressList): List<RecyclerViewDataInterface> {
		val snippetDataList: MutableList<RecyclerViewDataInterface> = mutableListOf()
		data.importAddressData?.bannerData?.let {
			snippetDataList.add(AddressUtils.getImportAddressBanner(it))
		}
		snippetDataList.addAll(data.addresses?.map {
			it.apply {
				addressType = ViewHolderType.SAVED_LOCATION_ITEM
				showBackground = true
			}
		} ?: mutableListOf())
		return snippetDataList
	}

	override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(apiRequestType, throwable)
		_loadingErrorOverlayDataType.postValue(
			LoadingErrorOverlayDataType.ERROR(getScreenType().curate(throwable), refreshClickListener = {
				fetchInitialData()
			})
		)
	}

	fun submitImportedAddresses() {
		viewModelScope.launch(Dispatchers.IO + submitExceptionHandler) {
			_showSubmitLoaderLd.postValue(true)
			val data = repo.submitSelectedAddresses(
				ImportAddressRequestBody(
					addresses = getSelectedAddresses(), addressesCount = responseLd.value?.addresses?.size ?: 0
				)
			)
			_showSubmitLoaderLd.postValue(false)
			_importAddressResponseLd.postValue(data)
		}
	}

	private fun getSelectedAddresses(): List<AddressRequestBody> {
		val addresses = mutableListOf<AddressRequestBody>()
		_importedAddressesMapLd.value?.forEach { map ->
			addresses.add(
				AddressRequestBody(
					name = map.value.name,
					line1 = map.value.addressLineFirst,
					line2 = map.value.addressLineSecond,
					addressMeta = map.value.addressMeta,
					displayAddress = map.value.displayAddressLine,
					label = map.value.label,
					labelId = map.value.labelId,
					landmark = map.value.landmark,
					lat = map.value.lat,
					lon = map.value.lon,
					correctedLocationInfo = map.value.correctedLocationInfo
				)
			)
		}
		return addresses
	}

	private val submitExceptionHandler = ExceptionHandlerHelper.BlinkitApiCoroutineExceptionHandler { _, throwable ->
		_submitErrorThrowableLd.postValue(throwable)
	}

	override fun getScreenType(): ScreenType = ScreenType.ImportAddress
}
