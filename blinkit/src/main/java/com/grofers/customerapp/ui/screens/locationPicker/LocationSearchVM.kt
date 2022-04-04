package com.grofers.customerapp.ui.screens.locationPicker

import android.location.Location
import android.view.Gravity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.userAddresses.models.Address
import com.grofers.customerapp.ui.screens.userAddresses.models.AddressList
import com.grofers.customerapp.ui.screens.userAddresses.models.ApiLocationInfoResponse
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.BaseRvDataHolderImpl
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.UserAddress
import com.grofers.quickdelivery.base.rv.updater.SetItemDataUpdater
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LocationSearchVM(
        private val repo: LocationRepo,
        private val params: HashMap<String, Any?>?
): BaseRvDataHolderImpl<AddressList>(repo, repo), ILocationSearchViewModel, BLocationItemView.LocationItemClickListener{

    val addressSelectionEventLd: LiveData<UserAddress>
        get() = _addressSelectionEventLd
    val suggestionSelectionEventLd: LiveData<LocationDetails>
        get() = _suggestionSelectionEventLd
    val deviceLocationInfoLd: LiveData<LocationDetails>
        get() = _deviceLocationInfoLd
    val progressViewLd: LiveData<Boolean>
        get() = repo.loaderViewLd
    val apiFailureLd: LiveData<Throwable>
        get() = _apiFailureLd
    val isListEmptyLd: LiveData<Boolean?>
        get() = _isListEmptyLd

    private val _suggestionSelectionEventLd = MutableLiveData<LocationDetails>()
    private val _addressSelectionEventLd = MutableLiveData<UserAddress>()
    private val _deviceLocationInfoLd = MutableLiveData<LocationDetails>()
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
                universalListUpdateEvent.value = SetItemDataUpdater(it)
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
                                            text = it.addressLineFirst + it.addressLineSecond,
                                            textViewType = ZTextViewType.REGULAR_200,
                                            textColorRes = R.color.GRC2,
                                            maxLines = 2
                                    ),
                                    layoutConfigData = LayoutConfigData(marginBottom = R.dimen.margin_4),
                            ),
                            BIconItemData(
                                    ZIconData.create(
                                            null,
                                            getIconBasedOnLabel(it.label),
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

    private fun getIconBasedOnLabel(label: String?) :String {
        val iconRes = when (label) {
            Address.LABEL_HOME -> com.zomato.ui.atomiclib.R.string.icon_font_home_line
            Address.LABEL_OFFICE -> com.zomato.ui.atomiclib.R.string.icon_font_office_bag
            else -> com.zomato.ui.atomiclib.R.string.icon_font_location_pin
        }
        return AtomicUiKit.getString(iconRes)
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
                                            AtomicUiKit.getString(com.grofers.quickdelivery.R.string.qd_icon_font_search),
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
        universalListUpdateEvent.value = SetItemDataUpdater(list)
    }

    private fun getTitleText(name: String): String {
        val firstCommaIndex = name.indexOf(",");
        return name.substring(0, firstCommaIndex).trim()
    }

    override fun onSearchQueryChanged(query: String) {
        val lenQuery = query.length
        if (lenQuery > 2) {
            repo.getSearchSuggestionResults(query)
        } else if (lenQuery in 1..2) {
            repo.clearSuggestionResults()
        }
        else {
            resetSearchResults()
        }
    }

    override fun onDeviceLocationFetched(location: Location) {
        viewModelScope.launch(Dispatchers.IO + defaultExceptionHandler) {
            val locationInfoResponse: ApiLocationInfoResponse =  repo.getLocationInfo(null, location.latitude.toString(), location.longitude.toString())
            withContext(Dispatchers.Main) {
                doSuccess(locationInfoResponse)
            }
        }
    }

    override fun resetSearchResults() {
       when (curatedAddressList.isNotEmpty()) {
           true -> {
               universalListUpdateEvent.value = SetItemDataUpdater(curatedAddressList)
           }
           false -> {
               _isListEmptyLd.value = true
           }
       }
    }

    private fun doSuccess(locationInfoResponse: ApiLocationInfoResponse) {
        val location = LocationDetails(
            latitude = locationInfoResponse.coordinate.lat,
            longitude = locationInfoResponse.coordinate.lon,
            displayLocation = locationInfoResponse.displayAddress.addressLine
        )
        _deviceLocationInfoLd.value = location
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        throwable?.let {
            when (throwable.message == LocationConstants.EMPTY_ADDRESS_LIST) {
                true -> {
                    _isListEmptyLd.value = true
                    universalListUpdateEvent.value = SetItemDataUpdater(emptyList())
                }
                false -> {
                    _apiFailureLd.value = it
                }
            }
        } ?: run {
            _isListEmptyLd.value = true
            universalListUpdateEvent.value = SetItemDataUpdater(emptyList())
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
            private val params: HashMap<String, Any?>?
    ): ViewModelProvider.Factory {
        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            return LocationSearchVM(repo, params) as T
        }
    }

    override fun onLocationSelected(data: BLocationItemViewRendererData?, clickAction: ActionItemData?) {
            when (clickAction?.actionType){
                ACTION_ADDRESS_CLICK -> {
                    val add1 = (clickAction.actionData as? Address)
                    val address = UserAddress(
                        addressId = (add1?.id ?: -1).toString(),
                        label = add1?.label ?: "",
                        location = LocationDetails(add1?.lat ?: 0.0, add1?.lon ?: 0.0, displayLocation =  add1?.addressLineFirst + add1?.addressLineSecond),
                        addressLineFirst = add1?.addressLineFirst,
                        addressLineSecond = add1?.addressLineSecond
                    )
                    _addressSelectionEventLd.value = address
                }
                ACTION_SUGGESTION_CLICK -> {
                    val loc1 = (clickAction.actionData as? GooglePlacesLocationObject)
                    viewModelScope.launch(Dispatchers.IO + defaultExceptionHandler) {
                        val locationInfoResponse: ApiLocationInfoResponse =  repo.getLocationInfo(loc1?.placeId, null, null)
                        withContext(Dispatchers.Main) {
                            val location = LocationDetails(
                                latitude = locationInfoResponse.coordinate.lat,
                                longitude = locationInfoResponse.coordinate.lon,
                                displayLocation = locationInfoResponse.displayAddress.addressLine
                            )
                            _suggestionSelectionEventLd.value = location
                        }
                    }
                }
            }
    }
}

