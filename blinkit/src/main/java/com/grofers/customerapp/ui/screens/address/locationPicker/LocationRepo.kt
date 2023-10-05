package com.grofers.customerapp.ui.screens.address.locationPicker

import android.text.InputType
import android.text.TextUtils
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsKit.models.address.AddressTemplate
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.address.FieldTemplate
import com.blinkit.blinkitCommonsKit.models.address.Polygon
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.base.globalStore.formData.models.FormElement
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.EmptyAddressException
import com.blinkit.blinkitCommonsKit.models.FieldType
import com.blinkit.blinkitCommonsKit.models.FormField
import com.blinkit.blinkitCommonsKit.models.LocationTag
import com.blinkit.blinkitCommonsKit.models.TextField
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.network.helpers.ExceptionHandlerHelper
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.LOCATION_INFO
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.ui.snippets.typebuttonandicon.TextSnippetDataTypeButtonAndIcon
import com.blinkit.blinkitCommonsKit.ui.snippets.typeheader.ImageTextSnippetDataTypeHeader
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.formData.FormDataUtils
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.gson.Gson
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.location.DeviceLocation
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.service.location.LocationProvider
import com.grofers.customerapp.service.location.LocationService
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.locationPicker.models.SaveAddressResponse
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.ui.screens.ofse.view.OfseFragment
import com.grofers.quickdelivery.ui.screens.ofse.view.OfseV2Fragment
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.helpers.nonNull
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.image.Border
import com.zomato.ui.atomiclib.data.inputtext.ZInputTypeData.Companion.INPUT_TYPE_NUMBER
import com.zomato.ui.atomiclib.data.radiobutton.RadioButtonLayoutData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import timber.log.Timber

class LocationRepo: BaseRepository<AddressList, LocalityApi>(LocalityApi::class.java) {

	private var deviceLocation = DeviceLocation
	private var remoteConfigUtils = RemoteConfigUtils()
	private var locationProvider = LocationProvider(remoteConfigUtils, deviceLocation)
	private val recentSearchesDao: RecentLocationSearchesDao by lazy { DatabaseManager.database.recentSearchesDao() }
	private var poiIdentifierTag: String? = null
	private var currentPolygon: Polygon? = null
	private var finalAddressTemplate: AddressTemplate? = getDefaultAddressTemplate()
	private var displayAddressModel: DisplayAddressModel? = null
	val notifyTagSnippetChangeLd = MutableLiveData<Pair<LocationTag?, Boolean>?>(null)
	val fieldsValidityStateLd = MutableLiveData<Boolean>()
	val scrollRvToErrorEventLd = SingleLiveEvent<Int>()
	var selectedFieldTemplate: FieldTemplate? = null
	val addressFieldsLd = MutableLiveData<List<UniversalRvData>>()
	var initialLocationTag: LocationTag? = null
	val initialRadioButtonData
		get() = finalAddressTemplate?.radioButtonData

	val searchResultsLd: LiveData<List<GooglePlacesLocationObject>>
		get() = _searchResultsLd
	private val _searchResultsLd = MutableLiveData<List<GooglePlacesLocationObject>>()

	val loaderViewLd: LiveData<Boolean>
		get() = _loaderViewLd
	private val _loaderViewLd = MutableLiveData(false)

	private var _getSearchSuggestionsJob: Job? = null

	var locationService: LocationService = locationProvider.getInstance()

	private fun getDefaultAddressTemplate(): AddressTemplate? {
		return BlinkitApplication.getApplicationContext().assets
			?.open("default_address_template.json")
			?.bufferedReader()
			?.use { it.readText() }
			?.let { Gson().fromJson(it, AddressTemplate::class.java) }
	}

	suspend fun getLocationInfo(
		locationInfoQuery: LocationInfoQuery
	): ApiLocationInfoResponse {
		_loaderViewLd.postValue(true)
		if (locationInfoQuery.placeId?.isNotEmpty() == true) {
			locationService.resetAutoCompleteSessionToken()
		}
		var alternateReceiverName: String? = null
		var alternatePhoneNumber: String? = null
		if (locationInfoQuery.addressId == null) {
			val formData =
				FormDataUtils.getFormRequestBody(formIds = listOf(OfseFragment.OFSE_INPUT_BOTTOMSHEET_FORM_CLIENT))[OfseV2Fragment.OFSE_INPUT_BOTTOMSHEET_FORM_CLIENT]
			alternateReceiverName =
				(formData?.get(OfseV2Fragment.OFSE_INPUT_RECEIVER_NAME) as? FormElement)?.data as? String

			alternatePhoneNumber =
				(formData?.get(OfseV2Fragment.OFSE_INPUT_RECEIVER_NUMBER) as? FormElement)?.data as? String
		}

		val locationInfo = KeyValueCacheUtils.getLocationInfo() ?: run {
			service.getLocationInfo(
				placeID = locationInfoQuery.placeId,
				lat = locationInfoQuery.lat,
				lon = locationInfoQuery.lon,
				poi = locationInfoQuery.poi,
				addressId = locationInfoQuery.addressId,
				title = locationInfoQuery.title,
				description = locationInfoQuery.description,
				isPinMoved = locationInfoQuery.isPinMoved,
				alternateReceiverName = alternateReceiverName,
				alternateReceiverNumber = alternatePhoneNumber
			)
		}
		KeyValueCacheUtils.removeKeyValueData(LOCATION_INFO)
		displayAddressModel = locationInfo.displayAddress
		// if location info is not a place id api and
		// user is moving pin inside the same polygon
		// don't set address template
		if (locationInfoQuery.placeId == null && isLatLonInsideCurrentPolygon(
				locationInfoQuery.lat, locationInfoQuery.lon
			).not()
		) {
			notifyTagSnippetChangeLd.postValue(null)
			initialLocationTag = null
			locationInfo.addressTemplateData?.let {
				finalAddressTemplate = it
			} ?: run {
				Timber.e(Throwable("Address template data missing in location info"))
				finalAddressTemplate = getDefaultAddressTemplate()
			}
			poiIdentifierTag =
				getPoiIdentifierTag(finalAddressTemplate) ?: getFirstPoiIdentifierTag(finalAddressTemplate)
			postAddressFields(finalAddressTemplate?.radioButtonData)
			currentPolygon = locationInfo.poiData?.polygons?.firstOrNull { it.isInside }
		}
		return locationInfo
	}

	private fun isLatLonInsideCurrentPolygon(lat: String?, lon: String?): Boolean {
		if (lat == null || lon == null) return false
		return currentPolygon?.let {
			AddressUtils.isPointInsidePolygon(
				LatLng(lat.toDouble(), lon.toDouble()),
				it.coordinates.map { LatLng(it.latitude, it.longitude) })
		} ?: false
	}

	private fun getPoiIdentifierTag(addressTemplateData: AddressTemplate?): String? {
		return addressTemplateData?.selectedTemplateId?.let { selectedTemplateId ->
			addressTemplateData.fieldTemplates?.firstOrNull { it.id == selectedTemplateId }?.fields?.firstOrNull {
				it.locationTag != null
			}?.locationTag?.tags?.firstOrNull { it.isSelected == true && it.otherTextField == null }?.tagText?.text
		}
	}

	private fun getFirstPoiIdentifierTag(addressTemplateData: AddressTemplate?): String? {
		return addressTemplateData?.selectedTemplateId?.let { selectedTemplateId ->
			addressTemplateData.fieldTemplates?.firstOrNull { it.id == selectedTemplateId }?.fields?.firstOrNull {
				it.locationTag != null
			}?.locationTag?.tags?.getSafely(0)?.tagText?.text
		}
	}

	fun getSearchSuggestionResults(query: String, placesClient: PlacesClient) {
		_getSearchSuggestionsJob?.cancel()
		_getSearchSuggestionsJob =
			CoroutineScope(Dispatchers.IO).launch(ExceptionHandlerHelper.defaultExceptionHandler) {
				locationService.getSuggestionsForString(
					query, LocationHelper.getCurrentLat(), LocationHelper.getCurrentLong(), placesClient
				) { response ->
					val predictionList = mutableListOf<GooglePlacesLocationObject>()
					for (prediction in response.autocompletePredictions) {
						predictionList.add(
							GooglePlacesLocationObject(
								null, prediction.placeId, prediction.getFullText(null).toString()
							)
						)
					}
					_searchResultsLd.postValue(predictionList)
				}
			}
	}

	fun clearSuggestionResults() {}

	private fun getUserAddressesFetchedCallback(it: CancellableContinuation<AddressList>): Callback<AddressList> {
		return object: Callback<AddressList> {
			override fun onResponse(
				call: Call<AddressList>, response: Response<AddressList>
			) {
				_loaderViewLd.value = false
				response.body()?.let { it1 ->
					when (it1.addresses?.isNotEmpty()) {
						true -> it.resumeWith(Result.success(it1))
						false -> it.resumeWith(Result.failure(EmptyAddressException))
						else -> {}
					}
					return
				}
				it.resumeWith(Result.failure(Throwable(response.message())))
			}

			override fun onFailure(call: Call<AddressList>, t: Throwable) {
				_loaderViewLd.value = false
				it.resumeWith(Result.failure(t))
			}
		}
	}

	override suspend fun fetchPageDataFromApi(
		apiParams: ApiParams?, forceRefresh: Boolean
	): AddressList? {
		return when (LoginSignUpUtils.isUserLoggedIn()) {
			true -> {
				_loaderViewLd.postValue(true)
				suspendCancellableCoroutine {
					service.userAddresses?.enqueue(getUserAddressesFetchedCallback(it))
				}
			}
			false -> {
				null
			}
		}
	}

	override fun transformData(data: AddressList): RvListHolder {
		return CuratedDataHolder(mutableListOf())
	}

	suspend fun fetchUserAddressList(pageSource: String?): AddressList {
		return if (LocationHelper.canFetchDeviceLocation()) service.getUserAddressList(
			currentLat = AddressAndLocationHelper.currentDeviceLocation?.latitude,
			currentLong = AddressAndLocationHelper.currentDeviceLocation?.longitude,
			source = pageSource
		) else {
			service.getUserAddressList(source = pageSource)
		}
	}

	suspend fun deleteUserAddress(addressId: String): Response<Any?> {
		return service.deleteUserAddress(addressId)
	}

	suspend fun getSearchSuggestions(
		query: String,
		latitude: String,
		longitude: String,
		placesClient: PlacesClient,
		onSuccessListener: OnSuccessListener<FindAutocompletePredictionsResponse>
	) {
		return locationService.getSuggestionsForString(
			query, latitude, longitude, placesClient, onSuccessListener
		)
	}

	suspend fun saveUserAddress(address: Address): SaveAddressResponse {
		return service.saveUserAddress(address)
	}

	suspend fun storeRecentLocationSearch(address: Address) {
		return recentSearchesDao.replaceNewLocationWithOldOnes(address)
	}

	suspend fun checkIfLocationExistsInDB(address: Address?): Boolean {
		return address?.let {
			recentSearchesDao.locationExists(it.lat, it.lon)
		} ?: false
	}

	fun fetchRecentSearches(): Flow<List<Address>> {
		return recentSearchesDao.getAll()
	}

	private fun updateRadioButtonSelection(formFieldDataType2: FormFieldDataType2?): FormFieldDataType2? {
		val selectedCompoundButtonId = formFieldDataType2?.inputData?.get(formFieldDataType2.id)
		formFieldDataType2?.inputFields?.forEach { formField ->
			(formField.formFieldData as? RadioButtonLayoutData)?.let { radioButtonLayout ->
				radioButtonLayout.items?.forEach { item ->
					item.isDefaultSelected = (item.id == selectedCompoundButtonId)
				}
			}
		}
		return formFieldDataType2
	}

	fun getCurrentHeuristics() =
		selectedFieldTemplate?.fields?.firstOrNull { it.id == KEY_HEURISTICS }?.textfield?.value?.text?.getNotEmpty()

	private fun transformTemplates(): List<UniversalRvData>? {
		val itemsList = mutableListOf<UniversalRvData>()
		if (finalAddressTemplate == null) return null
		finalAddressTemplate?.selectedTemplateId?.let { templateId ->
			selectedFieldTemplate = finalAddressTemplate?.fieldTemplates?.firstOrNull { it.id == templateId }
			if (initialLocationTag == null) {
				initialLocationTag = selectedFieldTemplate?.fields?.firstOrNull { it.locationTag != null }?.locationTag
			}
			val lastAddressField = selectedFieldTemplate?.fields?.lastOrNull { it.textfield != null }
			selectedFieldTemplate?.fields?.forEach { field ->
				when (field.type) {
					FieldType.LOCATION_TAGS.value -> {
						val tagsList = mutableListOf<AddressTag>()
						val addressTagField = AddressTagField(
							list = tagsList,
							tagText = "",
							title = field.locationTag?.title,
							isOptional = field.locationTag?.isOptional ?: false,
							identifier = field.id.nonNull(),
							errorMessage = field.locationTag?.errorText?.text,
							showTags = field.locationTag?.isHidden?.not() ?: true
						).apply {
							shouldShake = false
						}
						var selectedTag: AddressTag? = null
						field.locationTag?.tags?.forEach { tag ->
							val addressTag = AddressTag(
								tag.tagText?.text.nonNull(),
								tag.tagText?.text.nonNull(),
								tag.otherTextField != null,
								tag.tagText?.text.nonNull(),
								tag.image,
							)
							if (tag.otherTextField != null) {
								addressTagField.tagText = tag.otherTextField?.value?.text ?: ""
							}
							if (tag.isSelected == true) {
								selectedTag = addressTag
							}
							tagsList.add(
								addressTag
							)
						}
						addressTagField.selectedAddressTag = selectedTag

						itemsList.add(addressTagField)
					}
					FieldType.TEXTFIELD.value -> {
						val addressField = AddressField(
							field.textfield?.value?.text.nonNull(),
							field.id.nonNull(),
							field.textfield?.errorText?.text.nonNull(),
							field.textfield?.placeholder?.text.nonNull(),
							field.textfield?.isOptional ?: false,
							textHint = field.textfield?.helpText?.text.nonNull(),
							inputType = when (field.textfield?.inputType) {
								INPUT_TYPE_NUMBER -> InputType.TYPE_CLASS_NUMBER
								else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
							},
							imeAction = if (field == lastAddressField) {
								EditorInfo.IME_ACTION_DONE
							} else {
								EditorInfo.IME_ACTION_NEXT
							},
							maxCharLimit = when (field.id?.equals(
								AddressTextFieldView.INPUT_FIELD_PHONE_ID, true
							) == true) {
								true -> CommonUtils.REQUIRED_PHONE_LENGTH
								else -> null
							},
							isHidden = field.textfield?.isHidden ?: false
						).apply {
							shouldShake = false
							shouldFocus = false
						}
						itemsList.add(addressField)
					}
					FieldType.TEXTBOX.value -> {
						itemsList.add(
							TextSnippetDataTypeButtonAndIcon(
								titleData = TextData(
									text = field.textBox?.value?.text ?: displayAddressModel?.addressLine,
									maxLines = field.textBox?.value?.maxLines ?: 3,
									color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
									font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_300)
								), rightButtonData = field.textBox?.rightButton?.apply {
									layoutConfig = LayoutConfigData(paddingEnd = R.dimen.sushi_spacing_base)
								}, border = Border(
									width = 1f,
									colors = arrayListOf(ColorData(ColorName.GREY, VariationType.VARIATION_400)),
									radius = 8f,
								), floatingLabel = TextData(
									text = field.textBox?.placeholder?.text,
									color = ColorData(ColorName.GREY, VariationType.VARIATION_900),
									font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_100)
								)
							)
						)
					}
					FieldType.LABEL.value -> {
						field.label.let {
							val isLabelEmpty = (it?.text.isNullOrEmpty())
							itemsList.add(
								ImageTextSnippetDataTypeHeader(
									titleData = it,
									identificationData = IdentificationData(id = field.id, comparisonHash = null),
									layoutConfigData = LayoutConfigData(
										paddingTop = if (!isLabelEmpty) R.dimen.sushi_spacing_extra else R.dimen.sushi_spacing_femto,
										paddingBottom = if (!isLabelEmpty) R.dimen.sushi_spacing_mini else R.dimen.sushi_spacing_femto,
										paddingStart = if (!isLabelEmpty) R.dimen.sushi_spacing_base else R.dimen.sushi_spacing_femto,
										paddingEnd = if (!isLabelEmpty) R.dimen.sushi_spacing_base else R.dimen.sushi_spacing_femto
									)
								)
							)
						}
					}
				}
			}
		}
		return itemsList
	}

	private fun postAddressFields(radioButtonData: FormFieldDataType2?) {
		val itemsList = mutableListOf<UniversalRvData>()
		radioButtonData?.also { itemsList.add(it) }
		transformTemplates()?.also {
			itemsList.addAll(it)
		}
		addressFieldsLd.postValue(itemsList)
	}

	private fun checkValidity() {
		fieldsValidityStateLd.value = areTextFieldsValid() && areTagFieldsValid()
	}

	private fun isPhoneFieldValid(field: FormField): Boolean {
		return when (field.textfield?.isOptional) {
			true -> AddressUtils.getOptionalPhoneFieldValidity(field.textfield?.value?.text)
			false -> AddressUtils.getMandatoryPhoneFieldValidity(field.textfield?.value?.text)
			else -> true
		}
	}

	private fun isDefaultFieldValid(field: FormField): Boolean {
		field.textfield?.takeIf { it.isOptional == false }?.apply {
			if (TextUtils.isEmpty(value?.text)) {
				return false
			}
		}
		return true
	}

	private fun areTextFieldsValid(): Boolean {
		selectedFieldTemplate?.fields?.forEach { field ->
			if (!isSpecificFieldValid(field)) {
				return false
			}
		}
		return true
	}

	private fun isSpecificFieldValid(field: FormField): Boolean {
		return when (field.id?.lowercase()) {
			AddressTextFieldView.INPUT_FIELD_PHONE_ID -> {
				isPhoneFieldValid(field)
			}
			else -> {
				isDefaultFieldValid(field)
			}
		}
	}

	private fun areTagFieldsValid(): Boolean {
		selectedFieldTemplate?.fields?.forEach { field ->
			field.locationTag?.takeIf { it.isOptional == false }?.apply {
				if (tags?.firstOrNull { tag -> tag.isSelected == true } == null) {
					return false
				}
			}
		}
		return true
	}

	fun updateTag(newTag: AddressTag, selected: Boolean, formFieldDataType: FormFieldDataType2?) {
		if (selected) {
			initialLocationTag?.tags?.forEach { tag ->
				tag.takeIf { tag.tagText?.text == newTag.identifier }?.apply {
					isSelected = true
				} ?: kotlin.run {
					tag.isSelected = false
				}
			}
			checkValidity()
			if (!isTemplateFilledPartially()) {
				updateSelectedTemplate(getTemplateId(), formFieldDataType)
			} else {
				notifyTagSnippetChangeLd.value = Pair(initialLocationTag, false)
			}
		}
	}

	fun updateTagValue(tag: AddressTag, value: String) {
		initialLocationTag?.tags?.forEach { option ->
			option.takeIf { option.tagText?.text == tag.identifier }?.apply {
				otherTextField?.let {
					it.value?.let { textData ->
						textData.text = value
					} ?: kotlin.run {
						it.value = TextData(value)
					}
				} ?: kotlin.run {
					otherTextField = TextField(TextData(value))
				}
			}
		}
		checkValidity()
	}

	fun scrollToFirstInvalidField(shakeTag: Boolean) {
		selectedFieldTemplate?.fields?.forEach { field ->
			if (!isSpecificFieldValid(field)) {
				checkAndScrollToField(field)
				return
			}
			if (shakeTag) {
				field.locationTag?.let {
					initialLocationTag?.takeIf { it.isOptional == false }?.apply {
						if (tags?.firstOrNull { option -> option.isSelected == true } == null) {
							checkAndScrollToField(field)
							return
						}
					}
				}
			}
		}
	}

	fun getInvalidFieldIds() = selectedFieldTemplate?.fields?.filter { isSpecificFieldValid(it).not() }?.map { it.id }

	private fun checkAndScrollToField(field: FormField) {
		val idx = addressFieldsLd.value?.indexOfFirst {
			when (it) {
				is AddressField -> {
					(it as? AddressField)?.identifier == field.id
				}
				is AddressTagField -> (it as? AddressTagField)?.identifier == field.id
				else -> false
			}
		}
		if (idx != -1) {
			scrollRvToErrorEventLd.value = idx
		}
	}

	fun saveAddressInputFields(identifier: String, text: String, isOptional: Boolean, isHidden: Boolean) {
		updateFields(identifier, text, isOptional, isHidden)
		checkValidity()
	}

	private fun updateFields(identifier: String, text: String, isOptional: Boolean, isHidden: Boolean) {
		selectedFieldTemplate?.fields?.firstOrNull { identifier == it.id }?.apply {
			textfield?.let {
				it.isOptional = isOptional
				it.isHidden = isHidden
				it.value?.let { textdata ->
					textdata.text = text
				} ?: kotlin.run {
					it.value = TextData(text)
				}
			}
		}
	}

	fun selectInitialTemplateTag() {
		initialLocationTag?.tags?.forEach { tag ->
			tag.isSelected = tag.tagText?.text == poiIdentifierTag
		}
		notifyTagSnippetChangeLd.value = Pair(initialLocationTag, true)
	}

	private fun isTemplateFilledPartially(): Boolean {
		return selectedFieldTemplate?.fields
			?.firstOrNull { it.textfield?.value?.text?.isNotBlank() == true }
			?.run { true } ?: false
	}

	private fun updateSelectedTemplate(newTemplateId: Int?, formFieldDataType: FormFieldDataType2?) {
		// if same template is selected again, let's not reload template
		if (finalAddressTemplate?.selectedTemplateId == newTemplateId) {
			notifyTagSnippetChangeLd.postValue(Pair(initialLocationTag, false))
			return
		}
		finalAddressTemplate?.selectedTemplateId = newTemplateId
		finalAddressTemplate?.let {
			postAddressFields(updateRadioButtonSelection(formFieldDataType))
		}
	}

	private fun getTemplateId(): Int? {
		val selectedTag = initialLocationTag?.tags?.firstOrNull { it.isSelected == true }
		val newTemplateId =
			finalAddressTemplate?.fieldTemplateMapping?.firstOrNull { it.fieldValue == selectedTag?.tagText?.text }?.templateId
		finalAddressTemplate?.fieldTemplates?.firstOrNull { it.id == newTemplateId }?.fields
			?.firstOrNull { it.locationTag != null }
			?.let {
				it.locationTag = initialLocationTag
			}
		return newTemplateId
	}

	companion object {

		const val KEY_HEURISTICS = "heuristics"
	}
}
