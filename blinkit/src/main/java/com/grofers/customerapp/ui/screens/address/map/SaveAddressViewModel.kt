package com.grofers.customerapp.ui.screens.address.map

import android.os.Bundle
import android.text.TextUtils
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateFormFieldSnippetType2
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.interaction.BaseBlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.models.FormField
import com.blinkit.blinkitCommonsKit.models.LocationTag
import com.blinkit.blinkitCommonsKit.models.TextField
import com.blinkit.blinkitCommonsKit.models.address.AddressTemplate
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.FieldTemplate
import com.blinkit.blinkitCommonsKit.models.address.Polygon
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.ui.snippets.typebuttonandicon.TextSnippetDataTypeButtonAndIcon
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.permissions.PermissionRationaleData
import com.blinkit.blinkitCommonsKit.utils.permissions.PermissionRationaleType
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.AddressSnippetFactoryHelper
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.radiobutton.RadioButtonLayoutData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2
import com.zomato.ui.lib.data.textfield.FormFieldConstants
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber
import com.blinkit.blinkitCommonsKit.tracking.Constants as TrackingConstants

class SaveAddressViewModel(
	private val repo: LocationRepo, snippetInteractionProvider: BaseBlinkitSnippetInteractionProvider
): BaseViewModel(), BaseBlinkitSnippetInteractionProvider by snippetInteractionProvider, IScreenTypeProvider {

	val toastMessageLd = MutableLiveData<String>()
	val saveButtonTextLd = MutableLiveData<String?>()
	val notifyTagSnippetChangeLd = MutableLiveData<Pair<LocationTag?, Boolean>?>(null)
	val fieldsValidityStateLd = MutableLiveData<Boolean>()
	val scrollRvToErrorEventLd = SingleLiveEvent<Int>()
	val addressFieldsLd = MutableLiveData<List<UniversalRvData>>()

	var initialHeuristics: String? = null
		private set
	val mapLocationChangeLd: LiveData<Bundle?>
		get() = _mapLocationChangeLd
	private val _mapLocationChangeLd = MutableLiveData<Bundle?>()
	val addEditAddressLd: MutableLiveData<Address>
		get() = _addEditAddressLd
	private val _addEditAddressLd = MutableLiveData<Address>()

	val changeButtonClickedLd: LiveData<Boolean>
		get() = _changeButtonClickedLd
	private val _changeButtonClickedLd = MutableLiveData<Boolean>()
	val locationInfoLd: LiveData<ApiLocationInfoResponse>
		get() = _locationInfoLd
	private val _locationInfoLd = MutableLiveData<ApiLocationInfoResponse>()
	private var _locationInfoJob: Job? = null
	val updateSnippetActionLd: LiveData<MutableList<ActionItemData>?>
		get() = _updateSnippetActionLd
	private val _updateSnippetActionLd = MutableLiveData<MutableList<ActionItemData>?>()
	private var selectedFormFieldData: FormFieldDataType2? = null
	private var selectedRadioButtonId: String? = null
	private var poiIdentifierTag: String? = null
	private var currentPolygon: Polygon? = null
	private var finalAddressTemplate: AddressTemplate? = getDefaultAddressTemplate()
	private var displayAddressModel: DisplayAddressModel? = null
	private var selectedFieldTemplate: FieldTemplate? = null
	private var initialLocationTag: LocationTag? = null
	private val initialRadioButtonData
		get() = finalAddressTemplate?.radioButtonData

	fun getLocationInfo(
		latLng: LatLng,
		addressId: Int?,
		isPinMoved: Boolean = false,
		pageSource: String? = null,
		queryMeta: String? = null,
		placeId: String? = null
	) {
		_locationInfoJob?.cancel()
		_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
		_locationInfoJob = viewModelScope.launch(apiCoroutineContext) {
			val locationInfo = repo.getLocationInfo(
				LocationInfoQuery(
					placeId = placeId,
					lat = latLng.latitude.toString(),
					lon = latLng.longitude.toString(),
					poi = true,
					addressId = addressId,
					isPinMoved = isPinMoved,
					source = pageSource,
					queryMeta = queryMeta
				)
			)
			displayAddressModel = locationInfo.displayAddress
			// if location info is not a place id api and
			// user is moving pin inside the same polygon
			// don't set address template
			if (isLatLonInsideCurrentPolygon(
					latLng.latitude.toString(), latLng.longitude.toString()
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
			_locationInfoLd.postValue(locationInfo)
			locationInfo.addressTemplateData?.let {
				saveButtonTextLd.postValue(it.primaryButton?.text)
			}
			initialHeuristics = getCurrentHeuristics()
		}
	}

	fun updateMapLocation(newBundle: Bundle?) {
		_mapLocationChangeLd.postValue(newBundle)
	}

	fun saveUserAddress(address: Address) {
		viewModelScope.launch(apiCoroutineContext) {
			address.aliasId = _locationInfoLd.value?.aliasId
			address.templateInfo = selectedFieldTemplate
			address.recipientFlowId = selectedRadioButtonId
			address.pincode = address.location_info?.get(KEY_POSTAL_CODE) as? String
			val saveAddressResponse = repo.saveUserAddress(address)
			saveAddressResponse.message?.getNotEmpty()?.let {
				toastMessageLd.postValue(it)
			} ?: run {
				if (saveAddressResponse.success == false) {
					toastMessageLd.postValue(ResourceUtils.getString(R.string.something_went_wrong_please_try_again))
				}
			}
			if (saveAddressResponse.success == true) {
				saveAddressResponse.address?.let {
					CartDataProvider.resetOfseFormData()
					_addEditAddressLd.postValue(it)
				}
			}
		}
	}

	fun resetFields() {
		addressFieldsLd.value?.forEach {
			when (it) {
				is AddressTagField -> {
					it.shouldShake = false
				}
				is AddressField -> {
					it.shouldShake = false
					it.shouldFocus = false
				}
			}
		}
		toastMessageLd.value = ""
		_changeButtonClickedLd.value = false
	}

	private fun requestContact(identifier: String?) {
		trackFieldClicked(identifier, AddressTextFieldView.INPUT_FIELD_PHONE_ID)
		handleClickActionEvent(
			ActionItemData(
				actionData = PermissionRationaleData(
					true,
					PermissionRationaleType.CONTACT,
					title = ResourceUtils.getString(com.blinkit.blinkitCommonsKit.R.string.contacts_permission_title),
					description = ResourceUtils.getString(com.blinkit.blinkitCommonsKit.R.string.contacts_permission_description),
					deniedDescription = ResourceUtils.getString(com.blinkit.blinkitCommonsKit.R.string.contacts_permission_denied_description)
				)
			)
		)
	}

	override fun onAddressTagTextChanged(tag: AddressTag, value: String) {
		updateTagValue(tag, value)
	}

	override fun onLocationFieldTextChanged(field: AddressField?) {
		field?.let {
			saveAddressInputFields(field.identifier, field.text, field.optional, field.isHidden)
		}
	}

	override fun onAddressTagStateChanged(tag: AddressTag, selected: Boolean) {
		trackTagSelected(tag)
		updateTag(tag, selected, selectedFormFieldData)
	}

	override fun onAddressTagTextCrossClicked(identifier: String?, text: String) {
		trackFieldClicked(identifier, KEY_CROSS)
		selectInitialTemplateTag()
	}

	override fun onTypeButtonClicked(currentData: TextSnippetDataTypeButtonAndIcon?) = onHeuristicsButtonClicked()

	override fun onTextSnippetTypeButtonAndIconClicked(currentData: TextSnippetDataTypeButtonAndIcon?) =
		onHeuristicsButtonClicked()

	private fun onHeuristicsButtonClicked() {
		trackFieldClicked(LocationRepo.KEY_HEURISTICS, KEY_CHANGE)
		_changeButtonClickedLd.value = true
	}

	override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(apiRequestType, throwable)
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.ERROR(getScreenType().curate(throwable), null)
	}

	override fun onAddressFieldFocussed(field: AddressField?) {
		trackFieldClicked(field?.identifier, KEY_TEXT)
	}

	override fun onAddressTagFieldFocussed(field: AddressField?) {
		trackFieldClicked(field?.identifier, KEY_TEXT)
	}

	override fun onAddressFieldCrossClicked(field: AddressField?) {
		trackFieldClicked(field?.identifier, KEY_CROSS)
	}

	fun shakeButtonOrMsg(shakeTag: Boolean) {
		scrollToFirstInvalidField(shakeTag)
	}

	fun getSelectedTagText(): String {
		return initialLocationTag?.tags?.firstOrNull { it.isSelected == true }?.tagText?.text
			?: AnalyticsDefaultValue.STRING.value
	}

	fun getSelectedAddressFlow(
		formFieldDataType2: FormFieldDataType2? = selectedFormFieldData ?: initialRadioButtonData
	): String {
		return ((formFieldDataType2?.inputFields?.firstOrNull { it.type == FormFieldConstants.RADIO_BUTTON_LAYOUT }?.formFieldData as? RadioButtonLayoutData)?.items?.firstOrNull {
			it.isDefaultSelected == true
		}?.titleData?.text ?: AnalyticsDefaultValue.STRING.value)
	}

	fun getSelectedOtherText(): TextData? {
		return initialLocationTag?.tags?.firstOrNull { it.isSelected == true }?.otherTextField?.value
	}

	override fun onAddressFieldContactClicked(field: AddressField?) {
		requestContact(field?.identifier)
	}

	private fun getSelectedRadioOptionId(formFieldUpdateAction: UpdateFormFieldSnippetType2?): String? {
		return formFieldUpdateAction?.radioButtonState?.firstOrNull { it.isSelected == true }?.checkBoxId
	}

	override fun onFormFieldType2SnippetInteracted(
		currentData: FormFieldDataType2?, clickAction: ActionItemData?, secondaryClickActions: List<ActionItemData>?
	) {

		var updatedRadioButtonSelectionId: String? = null
		val list = mutableListOf<ActionItemData>()
		clickAction?.let { list.add(it) }
		secondaryClickActions?.let { list.addAll(it) }
		list.forEach {
			(it.actionData as? UpdateFormFieldSnippetType2)?.let { actionData ->
				updatedRadioButtonSelectionId = getSelectedRadioOptionId(actionData)
			}
		}

		// Added this check as onFormFieldType2Snippet send an interactions callback for default values
		// Since in Address Flow we always have default values and don't want its actions to trigger
		if (selectedRadioButtonId != updatedRadioButtonSelectionId) {
			_updateSnippetActionLd.postValue(list)
		}

		// current value update
		selectedFormFieldData = currentData
		selectedRadioButtonId = updatedRadioButtonSelectionId
	}

	fun getInvalidFieldIds() = selectedFieldTemplate?.fields?.filter { isSpecificFieldValid(it).not() }?.map { it.id }

	fun getCurrentHeuristics() =
		selectedFieldTemplate?.fields?.firstOrNull { it.id == LocationRepo.KEY_HEURISTICS }?.textfield?.value?.text?.getNotEmpty()

	private fun getDefaultAddressTemplate(): AddressTemplate? {
		return BlinkitApplication.getApplicationContext().assets
			?.open("default_address_template.json")
			?.bufferedReader()
			?.use { it.readText() }
			?.let { Gson().fromJson(it, AddressTemplate::class.java) }
	}

	private fun isLatLonInsideCurrentPolygon(lat: String?, lon: String?): Boolean {
		if (lat == null || lon == null) return false
		return currentPolygon?.let { polygon ->
			AddressUtils.isPointInsidePolygon(LatLng(lat.toDouble(), lon.toDouble()),
				polygon.coordinates.map { coordinate -> LatLng(coordinate.latitude, coordinate.longitude) })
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

	private fun updateTag(newTag: AddressTag, selected: Boolean, formFieldDataType: FormFieldDataType2?) {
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

	private fun updateTagValue(tag: AddressTag, value: String) {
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

	private fun scrollToFirstInvalidField(shakeTag: Boolean) {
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

	private fun saveAddressInputFields(identifier: String, text: String, isOptional: Boolean, isHidden: Boolean) {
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

	private fun selectInitialTemplateTag() {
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

	private fun trackTagSelected(tag: AddressTag) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				TrackingConstants.EVENT_NAME to AnalyticsEvent.AddressTagSelected.event,
				TrackingConstants.LABEL to tag.title,
				TrackingConstants.PREV_LABEL to getSelectedTagText()
			)
		)
	}

	private fun trackFieldClicked(identifier: String?, source: String) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				TrackingConstants.EVENT_NAME to AnalyticsEvent.AddressFieldClicked.event,
				TrackingConstants.LABEL to getSelectedTagText(),
				TrackingConstants.EVENT_SOURCE_IDENTIFIER to (identifier ?: AnalyticsDefaultValue.STRING.value),
				TrackingConstants.CLICK_SOURCE to source
			)
		)
	}

	companion object {

		const val KEY_POSTAL_CODE = "postal_code"
		const val KEY_CROSS = "cross"
		const val KEY_TEXT = "text"
		const val KEY_CHANGE = "change"
	}

	override fun getScreenType(): ScreenType = ScreenType.AddAddress
}
