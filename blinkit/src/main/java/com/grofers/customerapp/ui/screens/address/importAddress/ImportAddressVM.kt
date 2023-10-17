package com.grofers.customerapp.ui.screens.address.importAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.interaction.BaseBlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.models.PageMeta
import com.blinkit.blinkitCommonsKit.network.helpers.ExceptionHandlerHelper
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType.BOUNCE
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.ui.snippets.typecompoundbutton.CompoundButtonGroupSnippetDataType
import com.blinkit.blinkitCommonsKit.ui.snippets.typecompoundbutton.items.base.models.CompoundButtonDataType
import com.blinkit.blinkitCommonsKit.ui.snippets.typecompoundbutton.items.base.models.CompoundButtonType
import com.blinkit.blinkitCommonsKit.ui.snippets.typecompoundbutton.items.typeimagetext.models.CompoundButtonDataTypeImageText
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.AddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.SubmitZAddressResponse
import com.grofers.quickdelivery.ui.snippets.data.CompoundButtonGroupData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.TagData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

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

	fun applyTransformation(data: AddressList): List<UniversalRvData> {
		return listOf(CompoundButtonGroupSnippetDataType(items = data.addresses?.map {
			CompoundButtonDataTypeImageText(
				imageData = ImageData(
					url = it.uiData?.leftImage ?: "", height = 48, width = 48
				),
				titleData = TextData(
					text = it.label, font = TextSizeData(
						weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
					)
				),
				subtitle1Data = TextData(
					text = it.displayAddressLine, font = TextSizeData(
						weight = FontName.REGULAR, size = VariationType.VARIATION_300
					)
				),
				checkedBgColor = ColorData(ColorName.WHITE),
				uncheckedBgColor = ColorData(ColorName.WHITE),
				layoutConfigData = LayoutConfigData(
					paddingBottom = R.dimen.sushi_spacing_base,
					paddingTop = R.dimen.sushi_spacing_base,
					paddingStart = R.dimen.sushi_spacing_base,
					paddingEnd = R.dimen.sushi_spacing_base,
					marginTop = R.dimen.sushi_spacing_base,
				),
				titleLayoutConfigData = LayoutConfigData(marginStart = R.dimen.sushi_spacing_base),
				cornerRadius = 12f,
				isChecked = false,
				id = it.uiData?.formId,
				buttonType = CompoundButtonType.CHECK_BOX,
				titleTag = TagData(
					tagText = TextData(
						text = it.uiData?.distance, font = TextSizeData(
							weight = FontName.MEDIUM, size = VariationType.VARIATION_50
						), color = ColorData(ColorName.TEAL, VariationType.VARIATION_600)
					),
					tagColorData = ColorData(ColorName.WHITE, transparency = 1.0),
					borderColor = ColorData(ColorName.WHITE, transparency = 1.0),
				)
			).apply {
				clickAnimation = BOUNCE
			}
		}?.toMutableList()))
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
