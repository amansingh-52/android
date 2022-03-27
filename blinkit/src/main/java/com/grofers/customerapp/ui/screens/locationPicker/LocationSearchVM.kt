package com.grofers.customerapp.ui.screens.locationPicker

import android.location.Address
import android.location.Location
import android.view.Gravity
import androidx.lifecycle.*
import com.grofers.customerapp.R
import com.grofers.customerapp.baseclasses.baseapi.BaseRvVM
import com.grofers.customerapp.baseclasses.snippet.BLocationItemView
import com.grofers.customerapp.locationService.LocationRepo
import com.grofers.customerapp.models.GeoCodeJSON.GooglePlacesLocationObject
import com.grofers.customerapp.models.address.Address
import com.grofers.customerapp.models.address.AddressList
import com.grofers.customerapp.models.locationInfo.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.myAddresses.models.AddressList
import com.grofers.customerapp.utils.CommonLib
import com.grofers.datakit.baseinterface.headerfooter.HeaderTypeInterface
import com.grofers.datakit.data.snippet.BIconItemData
import com.grofers.datakit.data.snippet.blocationitemview.BLocationItemViewRendererData
import com.grofers.datakit.data.snippet.ztextview.ZTextItemData
import com.grofers.datakit.data.snippet.ztextview.ZTextViewItemRendererData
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
import java.io.IOException

class LocationSearchVM(
        private val repo: LocationRepo,
        private val params: HashMap<String, Any?>?
): BaseRvVM<AddressList>(), ILocationSearchViewModel, BLocationItemView.LocationItemClickListener{

    val addressSelectionEventLd: LiveData<Address>
        get() = _addressSelectionEventLd
    val suggestionSelectionEventLd: LiveData<Address>
        get() = _suggestionSelectionEventLd
    val deviceLocationInfoLd: LiveData<Address>
        get() = _deviceLocationInfoLd
    val progressViewLd: LiveData<Boolean>
        get() = repo.loaderViewLd
    val apiFailureLd: LiveData<Throwable>
        get() = _apiFailureLd

    private val _suggestionSelectionEventLd = MutableLiveData<Address>()
    private val _addressSelectionEventLd = MutableLiveData<Address>()
    private val _deviceLocationInfoLd = MutableLiveData<Address>()
    private val _apiFailureLd = MutableLiveData<Throwable>()
    private val searchSuggestionsObserver: Observer<List<GooglePlacesLocationObject>> = Observer<List<GooglePlacesLocationObject>> {
        updateSearchResultsData(it)
    }

    private var curatedAddressList: MutableList<UniversalRvData> = mutableListOf()

    private var searchSuggestionsLd: LiveData<ArrayList<GooglePlacesLocationObject>>? = null

    init{
        repo.searchResultsLd.observeForever(searchSuggestionsObserver)
    }

    override suspend fun getCuratedRvData(responseData: AddressList): List<UniversalRvData> {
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

    private fun updateAddressesData(responseData: AddressList, list: MutableList<UniversalRvData>) {
        responseData.addresses.forEach {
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

    private fun getIconBasedOnLabel(label: String) :String {
        val iconRes = when (label) {
            Address.LABEL_HOME -> R.string.icon_home_line
            Address.LABEL_OFFICE -> R.string.icon_office
            else -> R.string.icon_location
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
                                            text = getTitleText(it.name),
                                            textViewType = ZTextViewType.REGULAR_400,
                                            textColorRes = R.color.GRC1,
                                            maxLines = 1
                                    ),
                                    layoutConfigData = LayoutConfigData(marginTop = R.dimen.margin_4, marginBottom = R.dimen.margin_2),
                            ),
                            ZTextItemData(
                                    ZTextData.create(
                                            text = it.name,
                                            textViewType = ZTextViewType.REGULAR_200,
                                            textColorRes = R.color.GRC2,
                                            maxLines = 2
                                    ),
                                    layoutConfigData = LayoutConfigData(marginBottom = R.dimen.margin_4),
                            ),
                            BIconItemData(
                                    ZIconData.create(
                                            null,
                                            AtomicUiKit.getString(R.string.icon_search),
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
        curatedListRvLd.value = list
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
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            val locationInfoResponse: ApiLocationInfoResponse =  repo.getLocationInfo(null, location.latitude.toString(), location.longitude.toString())
            withContext(Dispatchers.Main) {
                doSuccess(locationInfoResponse)
            }
        }
    }

    override fun resetSearchResults() {
        curatedListRvLd.value = curatedAddressList
    }

    private fun doSuccess(locationInfoResponse: ApiLocationInfoResponse) {
        val address = Address()
        address.lat = locationInfoResponse.coordinate.lat
        address.lon = locationInfoResponse.coordinate.lon
        address.locationSource = Address.SOURCE_GPS
        address.apiLocationInfoResponse.displayAddress.addressLine = locationInfoResponse.displayAddress.addressLine
        _deviceLocationInfoLd.value = address
    }

    override fun doOnErrorMain(throwable: Throwable?) {
        if (throwable == null || throwable.message == LocationConstants.EMPTY_ADDRESS_LIST) {
            curatedListRvLd.value = emptyList()
        } else {
            _apiFailureLd.value = throwable
        }
    }

    override suspend fun fetchDataFromRepo(): AddressList? {
        return when (CommonLib.isUserLoggedIn()) {
            true -> repo.getUserAddresses()
            false -> null
        }
    }

    override fun getHeaderTypeInterface(): HeaderTypeInterface? {
        return null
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
                    val address = Address()
                    address.lat = (clickAction.actionData as? Address)?.lat ?: 0.0
                    address.lon = (clickAction.actionData as? Address)?.lon ?: 0.0
                    address.id = (clickAction.actionData as? Address)?.id
                    address.locationSource = (clickAction.actionData as Address).locationSource
                    address.label = (clickAction.actionData as Address).label
                    address.apiLocationInfoResponse.displayAddress.addressLine = (clickAction.actionData as Address).addressLineFirst + (clickAction.actionData as Address).addressLineSecond
                    _addressSelectionEventLd.value = address
                }
                ACTION_SUGGESTION_CLICK -> {
                    val address = Address()
                    address.lat = (clickAction.actionData as? GooglePlacesLocationObject)?.lat?.toDouble() ?: 0.0
                    address.lon = (clickAction.actionData as? GooglePlacesLocationObject)?.lon?.toDouble() ?: 0.0
                    address.locationSource = Address.SOURCE_KEYBOARD
                    address.apiLocationInfoResponse.displayAddress.addressLine = (clickAction.actionData as GooglePlacesLocationObject).name
                    _suggestionSelectionEventLd.value = address
                }
            }
    }
}

