package com.grofers.customerapp.ui.screens.address.locationPicker

import android.text.InputType
import android.text.TextUtils
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsCode.common.address.common.models.AddressTemplate
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsCode.common.address.common.models.Field
import com.blinkit.blinkitCommonsCode.common.address.common.models.FieldTemplate
import com.blinkit.blinkitCommonsCode.common.address.common.models.FieldType
import com.blinkit.blinkitCommonsCode.common.address.common.models.LocationTag
import com.blinkit.blinkitCommonsCode.common.address.common.models.TextField
import com.blinkit.blinkitCommonsCode.common.address.map.models.Polygon
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.network.helpers.ExceptionHandlerHelper
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.gson.Gson
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.location.DeviceLocation
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.service.location.LocationProvider
import com.grofers.customerapp.service.location.LocationService
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.locationPicker.models.SaveAddressResponse
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.zomato.commons.common.SingleLiveEvent
import com.zomato.commons.helpers.nonNull
import com.zomato.ui.atomiclib.data.inputtext.ZInputTypeData.Companion.INPUT_TYPE_NUMBER
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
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

class LocationRepo :
    BaseRepository<AddressList, LocalityApi>(
        LocalityApi::class.java,
        NetworkConstants.BLINKIT_TAG
    ) {
    private var deviceLocation = DeviceLocation
    private var remoteConfigUtils = RemoteConfigUtils()
    private var locationProvider = LocationProvider(remoteConfigUtils, deviceLocation)
    private val recentSearchesDao: RecentLocationSearchesDao by lazy { DatabaseManager.database.recentSearchesDao() }
    private var poiIdentifierTag: String? = null
    private var currentPolygon: Polygon? = null
    private var finalAddressTemplate: AddressTemplate? = getDefaultAddressTemplate()
    val notifyTagSnippetChangeLd = MutableLiveData<Pair<LocationTag?, Boolean>?>(null)
    val fieldsValidityStateLd = MutableLiveData<Boolean>()
    val scrollRvToErrorEventLd = SingleLiveEvent<Int>()
    var selectedFieldTemplate: FieldTemplate? = null
    val addressFieldsLd = MutableLiveData<List<UniversalRvData>>()
    var initialLocationTag: LocationTag? = null

    val searchResultsLd: LiveData<List<GooglePlacesLocationObject>>
        get() = _searchResultsLd
    private val _searchResultsLd = MutableLiveData<List<GooglePlacesLocationObject>>()

    val loaderViewLd: LiveData<Boolean>
        get() = _loaderViewLd
    private val _loaderViewLd = MutableLiveData(false)

    private var _getSearchSuggestionsJob: Job? = null

    var locationService: LocationService = locationProvider.getInstance()

     private fun getDefaultAddressTemplate(): AddressTemplate? {
        return BlinkitApplication.applicationContext()?.assets?.open("default_address_template.json")
            ?.bufferedReader()
            .use { it?.readText() }?.let {
                Gson().fromJson(it, AddressTemplate::class.java)
            }
    }

    suspend fun getLocationInfo(
        id: String?,
        lat: String?,
        lon: String?,
        poi: Boolean?,
        addressId: Int? = null,
    ): ApiLocationInfoResponse {
        _loaderViewLd.postValue(true)
        if (id?.isNotEmpty() == true) {
            locationService.resetAutoCompleteSessionToken()
        }
        val locationInfo = service.getLocationInfo(id, lat, lon, poi, addressId)
        /*
        if location info is not a place id api and
        user is moving pin inside the same polygon
        don't set address template
         */
        if (id == null && !isLatLonInsideCurrentPolygon(lat, lon)) {
            notifyTagSnippetChangeLd.postValue(null)
            initialLocationTag = null
            locationInfo.addressTemplateData?.let {
                finalAddressTemplate = it
            } ?: run {
                Timber.e(Throwable("Address template data missing in location info"))
                finalAddressTemplate = getDefaultAddressTemplate()
            }
            poiIdentifierTag = getPoiIdentifierTag(finalAddressTemplate)
            transformTemplates()
            currentPolygon = locationInfo.poiData?.polygons?.firstOrNull { it.isInside }
        }
        return locationInfo
    }

    private fun isLatLonInsideCurrentPolygon(lat: String?, lon: String?): Boolean {
        if (lat == null || lon == null) return false
        return currentPolygon?.let {
            AddressUtils.isPointInsidePolygon(LatLng(lat.toDouble(), lon.toDouble()), it.coordinates.map {LatLng(it.latitude, it.longitude)})
        } ?: false
    }

    private fun getPoiIdentifierTag(addressTemplateData: AddressTemplate?): String? {
        return addressTemplateData?.selectedTemplateId?.let { selectedTemplateId ->
            addressTemplateData.fieldTemplates?.firstOrNull { it.id == selectedTemplateId }?.fields?.firstOrNull {
                it.locationTag != null
            }?.locationTag?.tags?.firstOrNull { it.isSelected == true && it.otherTextField == null}?.tagText?.text
        }
    }

    fun getSearchSuggestionResults(query: String, placesClient: PlacesClient) {
        _getSearchSuggestionsJob?.cancel()
        _getSearchSuggestionsJob =
            CoroutineScope(Dispatchers.IO).launch(ExceptionHandlerHelper.defaultExceptionHandler) {
                locationService.getSuggestionsForString(
                    query,
                    LocationHelper.getCurrentLat(),
                    LocationHelper.getCurrentLong(),
                    placesClient
                ) { response ->
                    val predictionList = mutableListOf<GooglePlacesLocationObject>()
                    for (prediction in response.autocompletePredictions) {
                        predictionList.add(
                            GooglePlacesLocationObject(
                                null,
                                prediction.placeId,
                                prediction.getFullText(null).toString()
                            )
                        )
                    }
                    _searchResultsLd.postValue(predictionList)
                }
            }
    }

    fun clearSuggestionResults() {}

    private fun getUserAddressesFetchedCallback(it: CancellableContinuation<AddressList>): Callback<AddressList> {
        return object : Callback<AddressList> {
            override fun onResponse(
                call: Call<AddressList>,
                response: Response<AddressList>
            ) {
                _loaderViewLd.value = false
                response.body()?.let { it1 ->
                    when (it1.addresses?.isNotEmpty()) {
                        true -> it.resumeWith(Result.success(it1))
                        false -> it.resumeWith(Result.failure(Throwable(LocationConstants.EMPTY_ADDRESS_LIST)))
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
        apiParams: ApiParams?,
        forceRefresh: Boolean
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

    suspend fun fetchUserAddressList(): AddressList {
        return service.getUserAddressList()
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
            query,
            latitude,
            longitude,
            placesClient,
            onSuccessListener
        )
    }

    suspend fun saveUserAddress(address: Address): SaveAddressResponse {
        return service.saveUserAddress(address)
    }

    suspend fun storeRecentLocationSearch(address: Address): Long {
        return recentSearchesDao.insertLocations(address)
    }

    suspend fun checkIfLocationExistsInDB(address: Address?): Boolean {
        return address?.let {
            recentSearchesDao.locationExists(it.lat, it.lon)
        } ?: false
    }

    fun fetchRecentSearches(): Flow<List<Address>> {
        return recentSearchesDao.getAll()
    }

    private fun transformTemplates() {
        val itemsList = mutableListOf<UniversalRvData>()
        if (finalAddressTemplate == null) return
        finalAddressTemplate?.selectedTemplateId?.let { templateId ->
            selectedFieldTemplate =
                finalAddressTemplate?.fieldTemplates?.firstOrNull { it.id == templateId }
            if (initialLocationTag == null) {
                initialLocationTag = selectedFieldTemplate?.fields
                    ?.firstOrNull { it.locationTag != null }
                    ?.locationTag
            }
            val lastAddressField =
                selectedFieldTemplate?.fields?.lastOrNull { it.textfield != null }
            selectedFieldTemplate?.fields?.forEach { field ->
                when (field.type) {
                    FieldType.LOCATION_TAGS.value -> {
                        val tagsList = mutableListOf<AddressTag>()
                        val addressTagField = AddressTagField(
                            tagsList,
                            "",
                            field.locationTag?.title?.text.nonNull(),
                            field.locationTag?.isOptional ?: false,
                            field.id.nonNull(),
                            field.locationTag?.errorText?.text
                        ).apply {
                            shouldShake = false
                        }
                        var selectedTag: AddressTag? = null
                        field.locationTag?.tags?.forEach { tag ->
                            val addressTag = AddressTag(
                                tag.tagText?.text.nonNull(),
                                tag.tagText?.text.nonNull(),
                                tag.otherTextField != null,
                                tag.tagText?.text.nonNull()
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
                                AddressTextFieldView.INPUT_FIELD_PHONE_ID,
                                true
                            ) == true) {
                                true -> CommonUtils.REQUIRED_PHONE_LENGTH
                                else -> null
                            },
                        ).apply {
                            shouldShake = false
                        }
                        itemsList.add(addressField)
                    }
                }
            }
        }
        addressFieldsLd.postValue(itemsList)
    }

    private fun checkValidity() {
        fieldsValidityStateLd.value = areTextFieldsValid() && areTagFieldsValid()
    }

    private fun areTextFieldsValid(): Boolean {
        selectedFieldTemplate?.fields?.forEach { field ->
            field.textfield?.takeIf { it.isOptional == false }?.apply {
                if (TextUtils.isEmpty(value?.text) || field.id?.lowercase() == AddressTextFieldView.INPUT_FIELD_PHONE_ID && value?.text?.length != CommonUtils.REQUIRED_PHONE_LENGTH) {
                    return false
                }
            }
        }
        return true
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

    fun updateTag(newTag: AddressTag, selected: Boolean) {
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
                updateSelectedTemplate()
            } else {
                notifyTagSnippetChangeLd.value = Pair(initialLocationTag,false)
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
        var isFirstField = true
        selectedFieldTemplate?.fields?.forEach { field ->
            field.textfield?.takeIf { it.isOptional == false }?.apply {
                if (TextUtils.isEmpty(value?.text) || (field.id?.lowercase() == AddressTextFieldView.INPUT_FIELD_PHONE_ID && value?.text?.length != CommonUtils.REQUIRED_PHONE_LENGTH)) {
                    if (isFirstField) {
                        checkAndScrollField(field)
                        isFirstField = false
                    }
                }
            }
            if (shakeTag) {
                field.locationTag?.let {
                    initialLocationTag?.takeIf { it.isOptional == false }?.apply {
                        if (tags?.firstOrNull { option -> option.isSelected == true } == null) {
                            if (isFirstField) {
                                checkAndScrollField(field)
                                isFirstField = false
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkAndScrollField(field: Field) {
        val idx = addressFieldsLd.value
            ?.indexOfFirst {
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

    fun saveAddressInputFields(identifier: String, text: String) {
        updateFields(identifier, text)
        checkValidity()
    }

    private fun updateFields(identifier: String, text: String) {
        selectedFieldTemplate?.fields?.firstOrNull { identifier == it.id }?.apply {
            textfield?.let {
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
            ?.run { true }
            ?: false
    }

    private fun updateSelectedTemplate() {
        val selectedTag = initialLocationTag?.tags
            ?.firstOrNull { it.isSelected == true }
        val newTemplateId = finalAddressTemplate?.fieldTemplateMapping
            ?.firstOrNull { it.fieldValue == selectedTag?.tagText?.text }
            ?.templateId
        finalAddressTemplate?.fieldTemplates?.firstOrNull { it.id == newTemplateId }
            ?.fields?.firstOrNull { it.locationTag != null }
            ?.let {
                it.locationTag = initialLocationTag
            }
        // if same template is selected again, let's not reload template
        if (finalAddressTemplate?.selectedTemplateId == newTemplateId) {
            notifyTagSnippetChangeLd.postValue(Pair(initialLocationTag, false))
            return
        }
        finalAddressTemplate?.selectedTemplateId = newTemplateId
        finalAddressTemplate?.let {
            transformTemplates()
        }
    }
}