package com.grofers.customerapp.ui.screens.address.map

import android.os.Bundle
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
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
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
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.radiobutton.RadioButtonLayoutData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2
import com.zomato.ui.lib.data.textfield.FormFieldConstants
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.blinkit.blinkitCommonsKit.tracking.Constants as TrackingConstants

class SaveAddressViewModel(
	private val repo: LocationRepo, snippetInteractionProvider: BaseBlinkitSnippetInteractionProvider
): BaseViewModel(), BaseBlinkitSnippetInteractionProvider by snippetInteractionProvider, IScreenTypeProvider {

	val toastMessageLd = MutableLiveData<String>()
	val notifyTagSnippetChangeLd = repo.notifyTagSnippetChangeLd
	val saveButtonTextLd = MutableLiveData<String?>()
	val fieldsValidityStateLd = repo.fieldsValidityStateLd
	val scrollRvToErrorEventLd = repo.scrollRvToErrorEventLd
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
	val addressFieldsLd = repo.addressFieldsLd
	private val _locationInfoLd = MutableLiveData<ApiLocationInfoResponse>()
	private var _locationInfoJob: Job? = null
	val updateSnippetActionLd: LiveData<MutableList<ActionItemData>?>
		get() = _updateSnippetActionLd
	private val _updateSnippetActionLd = MutableLiveData<MutableList<ActionItemData>?>()
	private var selectedFormFieldData: FormFieldDataType2? = null
	private var selectedRadioButtonId: String? = null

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
			_locationInfoLd.postValue(locationInfo)
			locationInfo.addressTemplateData?.let {
				saveButtonTextLd.postValue(it.primaryButton?.text)
			}
			initialHeuristics = repo.getCurrentHeuristics()
		}
	}

	fun updateMapLocation(newBundle: Bundle?) {
		_mapLocationChangeLd.postValue(newBundle)
	}

	fun saveUserAddress(address: Address) {
		viewModelScope.launch(apiCoroutineContext) {
			address.aliasId = _locationInfoLd.value?.aliasId
			address.templateInfo = repo.selectedFieldTemplate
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

	fun getCurrentHeuristics() = repo.getCurrentHeuristics()

	fun getInvalidFields() = repo.getInvalidFieldIds()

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
		repo.updateTagValue(tag, value)
	}

	override fun onLocationFieldTextChanged(field: AddressField?) {
		field?.let {
			repo.saveAddressInputFields(field.identifier, field.text, field.optional, field.isHidden)
		}
	}

	override fun onAddressTagStateChanged(tag: AddressTag, selected: Boolean) {
		trackTagSelected(tag)
		repo.updateTag(tag, selected, selectedFormFieldData)
	}

	override fun onAddressTagTextCrossClicked(identifier: String?, text: String) {
		trackFieldClicked(identifier, KEY_CROSS)
		repo.selectInitialTemplateTag()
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
		repo.scrollToFirstInvalidField(shakeTag)
	}

	fun getSelectedTagText(): String {
		return repo.initialLocationTag?.tags?.firstOrNull { it.isSelected == true }?.tagText?.text
			?: AnalyticsDefaultValue.STRING.value
	}

	fun getSelectedAddressFlow(
		formFieldDataType2: FormFieldDataType2? = selectedFormFieldData ?: repo.initialRadioButtonData
	): String {
		return ((formFieldDataType2?.inputFields?.firstOrNull { it.type == FormFieldConstants.RADIO_BUTTON_LAYOUT }?.formFieldData as? RadioButtonLayoutData)?.items?.firstOrNull {
			it.isDefaultSelected == true
		}?.titleData?.text ?: AnalyticsDefaultValue.STRING.value)
	}

	fun getSelectedOtherText(): TextData? {
		return repo.initialLocationTag?.tags?.firstOrNull { it.isSelected == true }?.otherTextField?.value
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
