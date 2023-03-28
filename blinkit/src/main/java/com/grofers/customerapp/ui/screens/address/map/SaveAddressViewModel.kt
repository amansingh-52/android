package com.grofers.customerapp.ui.screens.address.map

import android.os.Bundle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.interaction.BaseBlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.permissions.PermissionRationaleData
import com.blinkit.blinkitCommonsKit.utils.permissions.PermissionRationaleType
import com.blinkit.blinkitCommonsKit.tracking.Constants as TrackingConstants
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SaveAddressViewModel(
    private val repo: LocationRepo,
    snippetInteractionProvider: BaseBlinkitSnippetInteractionProvider
) : BaseViewModel(), BaseBlinkitSnippetInteractionProvider by snippetInteractionProvider {

    val toastMessageLd = MutableLiveData<String>()
    val notifyTagSnippetChangeLd = repo.notifyTagSnippetChangeLd
    val saveButtonTextLd = MutableLiveData<String?>()
    val fieldsValidityStateLd = repo.fieldsValidityStateLd
    val scrollRvToErrorEventLd = repo.scrollRvToErrorEventLd
    val searchBarVisibilityLd = MutableLiveData<Int>()
    val mapLocationChangeLd: LiveData<Bundle?>
        get() = _mapLocationChangeLd
    private val _mapLocationChangeLd = MutableLiveData<Bundle?>()
    val addEditAddressLd: MutableLiveData<Address>
        get() = _addEditAddressLd
    private val _addEditAddressLd = MutableLiveData<Address>()
    val locationInfoLd: LiveData<ApiLocationInfoResponse>
        get() = _locationInfoLd
    val addressFieldsLd = repo.addressFieldsLd
    private val _locationInfoLd = MutableLiveData<ApiLocationInfoResponse>()
    private var _locationInfoJob: Job? = null

    fun getLocationInfo(latLng: LatLng, addressId: Int?) {
        _locationInfoJob?.cancel()
        _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(ScreenType.ADD_ADDRESS))
        _locationInfoJob = viewModelScope.launch(apiCoroutineContext) {
            val locationInfo = repo.getLocationInfo(
                null, latLng.latitude.toString(), latLng.longitude.toString(), true, addressId
            )
            _locationInfoLd.postValue(locationInfo)
            locationInfo.addressTemplateData?.let {
                saveButtonTextLd.postValue(it.primaryButton?.text)
            }
        }
    }

    fun updateMapLocation(newBundle: Bundle?) {
        _mapLocationChangeLd.postValue(newBundle)
    }

    fun saveUserAddress(address: Address) {
        viewModelScope.launch(apiCoroutineContext) {
            address.aliasId = _locationInfoLd.value?.aliasId
            address.templateInfo = repo.selectedFieldTemplate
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
                    _addEditAddressLd.postValue(it)
                }
            }
        }
    }

    fun storeSuggestedAddress(address: Address?) {
        viewModelScope.launch(apiCoroutineContext) {
            val locationExists = repo.checkIfLocationExistsInDB(address)
            if (locationExists.not()) {
                address?.let { repo.storeRecentLocationSearch(it) }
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
                }
            }
        }
    }

    override fun onAddressTagTextChanged(tag: AddressTag, value: String) {
        repo.updateTagValue(tag, value)
    }

    override fun onLocationFieldTextChanged(identifier: String, text: String) {
        repo.saveAddressInputFields(identifier, text)
    }

    override fun onAddressTagStateChanged(tag: AddressTag, selected: Boolean) {
        trackTagSelected(tag)
        repo.updateTag(tag, selected)
    }

    override fun onAddressTagTextCrossClicked(identifier: String?, text: String) {
        trackFieldClicked(identifier, "cross")
        repo.selectInitialTemplateTag()
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        _loadingErrorOverlayDataType.value =
            LoadingErrorOverlayDataType.ERROR(ScreenType.ADD_ADDRESS, null)
    }

    override fun onAddressFieldFocussed(field: AddressField?) {
        if (field?.text?.isEmpty() == true && field.identifier != AddressTextFieldView.INPUT_FIELD_PHONE_ID) {
            trackFieldClicked(field.identifier, "text")
        }
    }

    override fun onAddressTagFieldFocussed(field: AddressField?) {
        if (field?.text?.isEmpty() == true) {
            trackFieldClicked(field.identifier, "text")
        }
    }

    override fun onAddressFieldCrossClicked(field: AddressField?) {
        trackFieldClicked(field?.identifier, "cross")
    }

    fun shakeButtonOrMsg(shakeTag: Boolean) {
        repo.scrollToFirstInvalidField(shakeTag)
    }

    fun getSelectedTagText(): String {
        return repo.initialLocationTag?.tags?.firstOrNull { it.isSelected == true }?.tagText?.text
            ?: AnalyticsDefaultValue.STRING.value
    }

    override fun onAddressFieldContactClicked(field: AddressField?) {
        trackFieldClicked(field?.identifier, AddressTextFieldView.INPUT_FIELD_PHONE_ID)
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
    }
}