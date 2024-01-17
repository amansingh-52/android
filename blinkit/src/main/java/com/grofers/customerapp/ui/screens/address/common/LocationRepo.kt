package com.grofers.customerapp.ui.screens.address.common

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.FormField
import com.blinkit.blinkitCommonsKit.models.LocationTag
import com.blinkit.blinkitCommonsKit.models.TextField
import com.blinkit.blinkitCommonsKit.models.address.AddressTemplate
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.FieldTemplate
import com.blinkit.blinkitCommonsKit.models.address.Polygon
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.LOCATION_INFO
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.gson.Gson
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.AddressSnippetFactoryHelper
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.customerapp.ui.screens.address.common.models.SaveAddressResponse
import com.grofers.customerapp.ui.screens.address.common.models.ShareAddressRequestBody
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.atomiclib.data.radiobutton.RadioButtonLayoutData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import timber.log.Timber

class LocationRepo: BaseRepository<AddressList, LocalityApi>(LocalityApi::class.java) {

	private val recentSearchesDao: RecentLocationSearchesDao by lazy { DatabaseManager.database.recentSearchesDao() }
	private var poiIdentifierTag: String? = null
	private var currentPolygon: Polygon? = null
	private var finalAddressTemplate: AddressTemplate? = getDefaultAddressTemplate()
	private var displayAddressModel: DisplayAddressModel? = null
	private val locationService by lazy { GoogleMapsService() }
	val notifyTagSnippetChangeLd = MutableLiveData<Pair<LocationTag?, Boolean>?>(null)
	val fieldsValidityStateLd = MutableLiveData<Boolean>()
	val scrollRvToErrorEventLd = SingleLiveEvent<Int>()
	var selectedFieldTemplate: FieldTemplate? = null
	val addressFieldsLd = MutableLiveData<List<UniversalRvData>>()
	var initialLocationTag: LocationTag? = null
	val initialRadioButtonData
		get() = finalAddressTemplate?.radioButtonData

	private fun getDefaultAddressTemplate(): AddressTemplate? {
		return BlinkitApplication.getApplicationContext().assets
			?.open("default_address_template.json")
			?.bufferedReader()
			?.use { it.readText() }
			?.let { Gson().fromJson(it, AddressTemplate::class.java) }
	}

	override suspend fun fetchPageDataFromApi(apiParams: ApiParams?, forceRefresh: Boolean) = null

	suspend fun getShareAddressData(id: String) = service.getShareAddressData(ShareAddressRequestBody(addressId = id))

	suspend fun getLocationInfo(
		locationInfoQuery: LocationInfoQuery
	): ApiLocationInfoResponse {
		if (locationInfoQuery.placeId?.isNotEmpty() == true) {
			locationService.resetAutoCompleteSessionToken()
		}

		val receiverDetails = CartDataProvider.getOfseContactData(locationInfoQuery.addressId)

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
				receiverName = receiverDetails?.receiverName,
				receiverPhone = receiverDetails?.receiverPhone,
				source = locationInfoQuery.source,
				queryMeta = locationInfoQuery.queryMeta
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
			AddressUtils.isPointInsidePolygon(LatLng(lat.toDouble(), lon.toDouble()),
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

	override fun transformData(data: AddressList): RvListHolder {
		return CuratedDataHolder(mutableListOf())
	}

	suspend fun fetchUserAddressList(pageSource: String?, queryMeta: String? = null): AddressList {
		return if (LocationHelper.canFetchDeviceLocation()) service.getUserAddressList(
			currentLat = AddressAndLocationHelper.currentDeviceLocation?.latitude,
			currentLong = AddressAndLocationHelper.currentDeviceLocation?.longitude,
			source = pageSource,
			queryMeta = queryMeta
		) else {
			service.getUserAddressList(
				source = pageSource,
				queryMeta = queryMeta
			)
		}
	}

	suspend fun deleteUserAddress(addressId: String): Response<Any?> {
		return service.deleteUserAddress(addressId)
	}

	fun getSearchSuggestions(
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
		if (finalAddressTemplate == null) return null

		finalAddressTemplate?.selectedTemplateId?.let { templateId ->
			selectedFieldTemplate = finalAddressTemplate?.fieldTemplates?.firstOrNull { it.id == templateId }

			if (initialLocationTag == null) {
				initialLocationTag = selectedFieldTemplate?.fields?.firstOrNull { it.locationTag != null }?.locationTag
			}

			return AddressSnippetFactoryHelper
				.getSnippets(selectedFieldTemplate ?: return emptyList(), displayAddressModel)
				.mapNotNull { it.data }
		}
		return emptyList()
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
		addressFieldsLd.value?.indexOfFirst {
			when (it) {
				is AddressField -> {
					(it as? AddressField)?.identifier == field.id
				}
				is AddressTagField -> (it as? AddressTagField)?.identifier == field.id
				else -> false
			}
		}?.takeIf { it != -1 }?.let {
			scrollRvToErrorEventLd.value = it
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
