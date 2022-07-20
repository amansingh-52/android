package com.grofers.customerapp.ui.screens.address.locationPicker

import android.location.Location
import android.view.Gravity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseRvDataHolderImpl
import com.blinkit.blinkitCommonsKit.base.rv.updater.SetClearItemsAdapterUpdater
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LocationSearchVM(
        private val repo: LocationRepo,
        private val params: HashMap<String, Any?>?,
        private val placesClient: PlacesClient
): BaseRvDataHolderImpl<AddressList>(repo, repo), ILocationSearchViewModel, BLocationItemView.LocationItemClickListener{

    val addressSelectionEventLd: LiveData<Address?>
        get() = _addressSelectionEventLd
    val suggestionSelectionEventLd: LiveData<Address?>
        get() = _suggestionSelectionEventLd
    val deviceLocationInfoLd: LiveData<Address?>
        get() = _deviceLocationInfoLd
    val progressViewLd: LiveData<Boolean>
        get() = repo.loaderViewLd
    val apiFailureLd: LiveData<Throwable>
        get() = _apiFailureLd
    val isListEmptyLd: LiveData<Boolean?>
        get() = _isListEmptyLd

    private val _suggestionSelectionEventLd = MutableLiveData<Address?>()
    private val _addressSelectionEventLd = MutableLiveData<Address?>()
    private val _deviceLocationInfoLd = MutableLiveData<Address?>()
    private val _apiFailureLd = MutableLiveData<Throwable>()
    private val _isListEmptyLd = MutableLiveData<Boolean?>()
    private val searchSuggestionsObserver: Observer<List<GooglePlacesLocationObject>> = Observer<List<GooglePlacesLocationObject>> {
        updateSearchResultsData(it)
    }

    private var curatedAddressList: MutableList<UniversalRvData> = mutableListOf()

    private var searchSuggestionsLd: LiveData<ArrayList<GooglePlacesLocationObject>>? = null

    init {
        repo.searchResultsLd.observeForever(searchSuggestionsObserver)
    }

    private fun getCuratedRvData(responseData: AddressList): List<UniversalRvData> {
        val list = mutableListOf<UniversalRvData>()
        list.add(
                ZTextViewItemRendererData(
                        ZTextItemData(
                                ZTextData.create(
                                        text = "saved address",
                                        textViewType = ZTextViewType.MEDIUM_400,
                                        textColorRes = R.color.GRC3,
                                        maxLines = 1
                                ),
                                layoutConfigData = LayoutConfigData(marginStart = R.dimen.margin_4),
                        )
                )
        )
        updateAddressesData(responseData, list)
        curatedAddressList = list
        return list
    }

    override suspend fun doOnSuccess(responseData: AddressList, apiRequestType: ApiRequestType?) {
        getCuratedRvData(responseData).let {
            withContext(Dispatchers.Main) {
                _isListEmptyLd.value = false
                universalListUpdateEvent.value = SetClearItemsAdapterUpdater(it)
            }
        }
    }

    private fun updateAddressesData(responseData: AddressList, list: MutableList<UniversalRvData>) {
        responseData.addresses?.forEach {
            list.add(
                    BLocationItemViewRendererData(
                            ZTextItemData(
                                    ZTextData.create(
                                            text = it.label,
                                            textViewType = ZTextViewType.REGULAR_400,
                                            textColorRes = R.color.GRC1,
                                            maxLines = 1
                                    ),
                                    layoutConfigData = LayoutConfigData(marginTop = R.dimen.margin_4, marginBottom = R.dimen.margin_2),
                            ),
                            ZTextItemData(
                                    ZTextData.create(
                                            text = AddressUtils.getDisplayString(it),
                                            textViewType = ZTextViewType.REGULAR_200,
                                            textColorRes = R.color.GRC2,
                                            maxLines = 2
                                    ),
                                    layoutConfigData = LayoutConfigData(marginBottom = R.dimen.margin_4),
                            ),
                            BIconItemData(
                                    ZIconData.create(
                                            null,
                                            AddressUtils.getAddressLabelIcon(it),
                                            size = R.dimen.font_icon_size_24
                                    ),
                                    layoutConfigData = LayoutConfigData(marginEnd = R.dimen.margin_16, paddingStart = R.dimen.padding_8, paddingEnd = R.dimen.padding_8, paddingTop = R.dimen.padding_8, paddingBottom = R.dimen.padding_8, layoutGravity = Gravity.CENTER_VERTICAL),
                                    bgDrawable = R.drawable.all_rounded_grey_12dp,
                                    iconColor = R.color.GRC2
                            ),
                            action = ActionItemData(actionType = ACTION_ADDRESS_CLICK, actionData = it)
                    )
            )
        }
    }

    private fun updateSearchResultsData(response: List<GooglePlacesLocationObject>) {
        val list = mutableListOf<UniversalRvData>()
        response.forEach {
            list.add(
                    BLocationItemViewRendererData(
                            ZTextItemData(
                                    ZTextData.create(
                                            text = getTitleText(it.description ?: ""),
                                            textViewType = ZTextViewType.REGULAR_400,
                                            textColorRes = R.color.GRC1,
                                            maxLines = 1
                                    ),
                                    layoutConfigData = LayoutConfigData(marginTop = R.dimen.margin_4, marginBottom = R.dimen.margin_2),
                            ),
                            ZTextItemData(
                                    ZTextData.create(
                                            text = it.description,
                                            textViewType = ZTextViewType.REGULAR_200,
                                            textColorRes = R.color.GRC2,
                                            maxLines = 2
                                    ),
                                    layoutConfigData = LayoutConfigData(marginBottom = R.dimen.margin_4),
                            ),
                            BIconItemData(
                                    ZIconData.create(
                                            null,
                                        ResourceUtils.getString(com.zomato.ui.lib.R.string.icon_font_location),
                                            size = R.dimen.font_icon_size_24
                                    ),
                                    layoutConfigData = LayoutConfigData(marginEnd = R.dimen.margin_16, paddingStart = R.dimen.padding_8, paddingEnd = R.dimen.padding_8, paddingTop = R.dimen.padding_8, paddingBottom = R.dimen.padding_8, layoutGravity = Gravity.CENTER_VERTICAL),
                                    bgDrawable = R.drawable.all_rounded_grey_12dp,
                                    iconColor = R.color.GRC2
                            ),
                            action = ActionItemData(actionType = ACTION_SUGGESTION_CLICK, actionData = it)
                    )
            )
        }
        _isListEmptyLd.value = false
        universalListUpdateEvent.value = SetClearItemsAdapterUpdater(list)
    }

    private fun getTitleText(name: String): String? {
        val firstCommaIndex = name.indexOf(",")
        return when(firstCommaIndex != -1) {
            true -> name.substring(0, firstCommaIndex).trim()
            false -> null
        }
    }

    override fun onSearchQueryChanged(query: String) {
        val lenQuery = query.length
        if (lenQuery > 2) {
            repo.getSearchSuggestionResults(query, placesClient)
        } else if (lenQuery in 1..2) {
            repo.clearSuggestionResults()
        }
        else {
            resetSearchResults()
        }
    }

    override fun onDeviceLocationFetched(location: Location) {
        viewModelScope.launch(Dispatchers.IO + defaultExceptionHandler) {
            val locationInfoResponse: ApiLocationInfoResponse = repo.getLocationInfo(
                null,
                location.latitude.toString(),
                location.longitude.toString(),
                null
            )
            withContext(Dispatchers.Main) {
                doSuccess(locationInfoResponse)
            }
        }
    }

    override fun resetSearchResults() {
       when (curatedAddressList.isNotEmpty()) {
           true -> {
               universalListUpdateEvent.value = SetClearItemsAdapterUpdater(curatedAddressList)
           }
           false -> {
               _isListEmptyLd.value = true
           }
       }
    }

    private fun doSuccess(locationInfoResponse: ApiLocationInfoResponse) {
        val address = Address(
            lat = locationInfoResponse.coordinate.lat,
            lon = locationInfoResponse.coordinate.lon,
            displayLineFirst = locationInfoResponse.displayAddress.addressLine,
            displayLineSecond = locationInfoResponse.displayAddress.description
        )
        _deviceLocationInfoLd.value = address
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        throwable?.let {
            when (throwable.message == LocationConstants.EMPTY_ADDRESS_LIST) {
                true -> {
                    _isListEmptyLd.value = true
                    universalListUpdateEvent.value = SetClearItemsAdapterUpdater(emptyList())
                }
                false -> {
                    _apiFailureLd.value = it
                }
            }
        } ?: run {
            _isListEmptyLd.value = true
            universalListUpdateEvent.value = SetClearItemsAdapterUpdater(emptyList())
        }
    }

    override fun onCleared() {
        searchSuggestionsLd?.removeObserver(searchSuggestionsObserver)
        super.onCleared()
    }

    companion object {
        const val ACTION_ADDRESS_CLICK = "address_selected"
        const val ACTION_SUGGESTION_CLICK = "suggestion_selected"
    }

    class Factory(
            private val repo: LocationRepo,
            private val params: HashMap<String, Any?>?,
            private val placesClient: PlacesClient
    ): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LocationSearchVM(repo, params, placesClient) as T
        }
    }

    fun sendClickEvent(clickSource : String) {
        InteractionAnalytics.trackClick(
            hashMapOf(
                Pair(
                    Constants.EVENT_NAME,
                    EventConstants.Name.PICK_LOCALITY_CLICKED
                ),
                Pair(EventConstants.Key.EVENT_SOURCE_IDENTIFIER, clickSource)
            )
        )
    }

    override fun onLocationSelected(data: BLocationItemViewRendererData?, clickAction: ActionItemData?) {
            when (clickAction?.actionType){
                ACTION_ADDRESS_CLICK -> {
                    val address = (clickAction.actionData as? Address)
                    _addressSelectionEventLd.value = address
                    sendClickEvent(EventConstants.Value.SAVED_ADDRESS)
                }
                ACTION_SUGGESTION_CLICK -> {
                    val loc1 = (clickAction.actionData as? GooglePlacesLocationObject)
                    sendClickEvent(EventConstants.Value.SEARCH_RESULT)
                    viewModelScope.launch(Dispatchers.IO + defaultExceptionHandler) {
                        val locationInfoResponse: ApiLocationInfoResponse =
                            repo.getLocationInfo(loc1?.placeId, null, null, null)
                        withContext(Dispatchers.Main) {
                            val address = Address(
                                lat = locationInfoResponse.coordinate.lat,
                                lon = locationInfoResponse.coordinate.lon,
                                displayLineFirst = locationInfoResponse.displayAddress.addressLine,
                                displayLineSecond = locationInfoResponse.displayAddress.description
                            )
                            _suggestionSelectionEventLd.value = address
                        }
                    }
                }
            }
    }
}

