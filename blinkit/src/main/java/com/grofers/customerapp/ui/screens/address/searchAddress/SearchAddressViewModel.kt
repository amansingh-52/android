package com.grofers.customerapp.ui.screens.address.searchAddress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.interfaces.IScreenTypeProvider
import com.blinkit.blinkitCommonsKit.models.FetchApiResponseModel
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.R
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.common.models.HeaderData
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.isValidList
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.preferences.models.AddressIdState
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class SearchAddressViewModel(
	private val apiRepo: LocationRepo, private val placesClient: PlacesClient
): BaseViewModel(), IScreenTypeProvider {

	val curatedAddressMapLiveData: MutableLiveData<HashMap<Int, ArrayList<RecyclerViewDataInterface>>> =
		MutableLiveData()
	val loaderVisibilityLd = MutableLiveData<Boolean>()
	val importHeaderData = MutableLiveData<HeaderData?>()
	val shareAddressResponseLd: LiveData<Pair<Int, FetchApiResponseModel?>>
		get() = _shareAddressResponseLd
	val locationInfoLiveData: LiveData<Pair<String, ApiLocationInfoResponse>>
		get() = _locationInfoLiveData

	private val _locationInfoLiveData: MutableLiveData<Pair<String, ApiLocationInfoResponse>> = MutableLiveData()
	private val _shareAddressResponseLd = MutableLiveData<Pair<Int, FetchApiResponseModel?>>()

	private var searchSuggestionJob: Job? = null
	private var showAllSavedAddress = false
	private var starterConfig: SearchActivityStarterConfig? = null
	private var queryMeta: String? = null

	fun setShowAllAddresses(value: Boolean) {
		showAllSavedAddress = value
	}

	fun setStarterConfig(starterConfig: SearchActivityStarterConfig?) {
		this.starterConfig = starterConfig
	}

	fun setAddressQueryMetaParam(meta: String?) {
		this.queryMeta = meta
	}

	fun fetchUserAddressesWithRecentSearches(onInfoUpdate: Boolean = false) {
		viewModelScope.launch(apiCoroutineContext) {
			if (onInfoUpdate.not()) {
				_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.LOADING(getScreenType()))
			}

			val addressHashMap = hashMapOf<Int, ArrayList<RecyclerViewDataInterface>>()
			var noDataFound = true

			if (starterConfig?.sectionsConfig?.showSavedAddress == true && LoginSignUpUtils.isUserLoggedIn()) {
				val userAddresses = apiRepo.fetchUserAddressList(starterConfig?.pageSource, queryMeta)
				userAddresses.addresses?.forEachIndexed { index, address ->
					address.showBackground = false
					address.addressType = AddressViewHolderType.SAVED_LOCATION_ITEM
					address.uiData?.showBorderAnimation =
						(starterConfig?.highlightedAddressIds?.contains(address.id.toLong()) == true)
					address.uiData?.tooltipType = AddressUtils.getTooltipType(address, index)
				}
				userAddresses.importAddressData?.bannerData?.let {
					addressHashMap[AddressViewHolderType.IMPORT_ADDRESS_BANNER] =
						arrayListOf(AddressUtils.getImportAddressBanner(it))
				}
				importHeaderData.postValue(userAddresses.importAddressData?.headerData)
				if (starterConfig?.areZAddressesImported == true) {
					AddressUtils.trackZAddressesAdded(userAddresses, starterConfig?.highlightedAddressIds)
				}
				AddressUtils.reorderAddresses(
					userAddresses,
					starterConfig?.highlightedAddressIds ?: listOf(LocationHelper.getCurrentAddressId().toLong())
				)
				addressHashMap[AddressViewHolderType.SAVED_LOCATION_ITEM] =
					ArrayList(userAddresses.addresses ?: listOf())
				_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
				curatedAddressMapLiveData.postValue(addressHashMap)
				noDataFound = false
			}

			if (starterConfig?.sectionsConfig?.showRecentSearches == true) {
				val recentSearches: ArrayList<Address> = arrayListOf()
				apiRepo.fetchRecentSearches().collect { list ->
					if (list.isValidList()) {
						list.map { it.addressType = AddressViewHolderType.RECENT_LOCATION_ITEM }
						recentSearches.clear()
						recentSearches.addAll(list)
						addressHashMap[AddressViewHolderType.RECENT_LOCATION_ITEM] = ArrayList(recentSearches)
						_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.NONE(getScreenType()))
						curatedAddressMapLiveData.postValue(addressHashMap)
					} else if (noDataFound) {
						_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.EMPTY(getScreenType()))
						curatedAddressMapLiveData.postValue(hashMapOf())
					}
				}
			} else if (noDataFound) {
				_loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.EMPTY(getScreenType()))
				curatedAddressMapLiveData.postValue(hashMapOf())
			}
		}
	}

	fun deleteUserAddress(addressData: Address?) {
		viewModelScope.launch(apiCoroutineContext) {
			addressData?.id?.let { id ->
				val deleteAddressResponse = apiRepo.deleteUserAddress(id.toString())
				if (deleteAddressResponse.isSuccessful) {
					curatedAddressMapLiveData.postValue(curatedAddressMapLiveData.value.apply {
						this?.get(AddressViewHolderType.SAVED_LOCATION_ITEM)?.remove(addressData)
					})
				}
			}
		}
	}

	fun storeSuggestedAddress(address: Address?) {
		address ?: return
		viewModelScope.launch(apiCoroutineContext) {
			val locationExists = apiRepo.checkIfLocationExistsInDB(address)
			if (locationExists.not()) {
				address.let { apiRepo.storeRecentLocationSearch(it) }
			}
		}
	}

	fun onSearchQueryChanged(query: String) {
		val lenQuery = query.length
		when {
			lenQuery > 2 -> {
				fetchLocationSuggestions(query)
			}
			else -> {
				onClearSearchResults()
			}
		}
	}

	private fun searchSavedUserAddress(query: String) {
		curatedAddressMapLiveData.postValue(curatedAddressMapLiveData.value?.apply {
			remove(AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH)
		})
		val queryWords = CommonUtils.processForSearch(query).split(" ")
		val savedUserAddresses = curatedAddressMapLiveData.value?.get(AddressViewHolderType.SAVED_LOCATION_ITEM)
		val resultList = savedUserAddresses?.filterIsInstance<Address>()?.filter { address ->
			queryWords.any { queryWord ->
				queryWord.length > 2 && queryWord in (AddressUtils
					.getDisplayString(address)
					.lowercase() + address.label?.lowercase())
			}
		}
		InteractionAnalytics.trackAction(
			hashMapOf(
				AnalyticsConstants.EVENT_NAME to EventConstants.Name.SAVED_ADDRESS_IN_LOCATION_SEARCH,
				Constants.SEARCH_QUERY to query,
				Constants.SEARCH_RESULT_COUNT to (resultList?.size ?: 0)
			)
		)
		if (resultList != null) {
			curatedAddressMapLiveData.postValue(curatedAddressMapLiveData.value?.apply {
				put(AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH, ArrayList(resultList))
			})
		}
	}

	fun onClearSearchResults() {
		curatedAddressMapLiveData.postValue(curatedAddressMapLiveData.value?.apply {
			remove(AddressViewHolderType.SUGGESTION_ITEM)
			remove(AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH)
		})
	}

	fun fetchLocationInfo(googlePlaces: GooglePlacesLocationObject) {
		viewModelScope.launch(apiCoroutineContext) {
			showLoader(true)
			val displayAddress = AddressUtils.getDisplayAddressModelFromDescription(googlePlaces.description)
			val itemLocationInfo = apiRepo.getLocationInfo(
				LocationInfoQuery(
					placeId = googlePlaces.placeId,
					lat = null,
					lon = null,
					poi = true,
					title = displayAddress?.title,
					description = displayAddress?.description,
					isPinMoved = starterConfig?.source == SearchAddressScreenSource.BASE_APP_MAP_SCREEN,
					addressId = starterConfig?.addressId,
					source = starterConfig?.pageSource,
					queryMeta = queryMeta
				)
			)
			googlePlaces.placeId?.takeUnless {
				it.isEmpty() || LocationHelper.isAddressEquator(
					itemLocationInfo.coordinate.lat, itemLocationInfo.coordinate.lon
				)
			}?.let { placeId ->
				(KeyValueCacheUtils.getLocationInfoMap() ?: hashMapOf()).apply { put(placeId, itemLocationInfo) }.also {
					KeyValueCacheUtils.setLocationInfoMap(it)
				}
				apiRepo.resetAutoCompleteSessionToken()
				_locationInfoLiveData.postValue(Pair(placeId, itemLocationInfo))
			} ?: run {
				showLoader(false)
				withContext(Dispatchers.Main) {
					showToast(ResourceUtils.getString(R.string.something_went_wrong_please_try_again))
				}
			}
		}
	}

	private fun fetchLocationSuggestions(query: String) {
		searchSuggestionJob?.cancel()
		searchSuggestionJob = viewModelScope.launch(apiCoroutineContext) {
			launch(exceptionHandlerForLogger + Dispatchers.Default) {
				if (savedAddressInSearchEnabled()) {
					searchSavedUserAddress(query)
				}
			}
			fetchLocationSuggestionsFromApi(query)
		}
	}

	private fun savedAddressInSearchEnabled(): Boolean {
		return QuickDeliveryLib.quickDeliverySDKCallback
			.getRemoteConfigJsonString(RemoteConfigUtils.IS_SAVED_ADDRESS_IN_LOCATION_SEARCH_ENABLED)
			?.toBooleanStrictOrNull() ?: true
	}

	private suspend fun fetchLocationSuggestionsFromApi(
		query: String
	) {
		withContext(Dispatchers.IO) {
			apiRepo.getSearchSuggestions(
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
				if (predictionList.isValidList()) {
					curatedAddressMapLiveData.postValue(curatedAddressMapLiveData.value?.apply {
						put(AddressViewHolderType.SUGGESTION_ITEM, ArrayList(predictionList))
					})
				}
			}
		}
	}

	fun showLoader(show: Boolean) {
		loaderVisibilityLd.postValue(show)
	}

	fun getCuratedItems(
		addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>
	): List<RecyclerViewDataInterface> {
		val searchAddressItems: ArrayList<RecyclerViewDataInterface> = arrayListOf()

		getCuratedSavedAddress(
			addressMap[AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH],
		)?.let {
			searchAddressItems.addAll(it)
			if (!addressMap.containsKey(AddressViewHolderType.SUGGESTION_ITEM)) {
				return searchAddressItems
			}
		}
		//Suggestions from Google
		if (addressMap.containsKey(AddressViewHolderType.SUGGESTION_ITEM) && addressMap[AddressViewHolderType.SUGGESTION_ITEM].isValidList()) {
			searchAddressItems.addAll(addressMap[AddressViewHolderType.SUGGESTION_ITEM] ?: listOf())
			return searchAddressItems
		}

		if (starterConfig?.sectionsConfig?.showCurrentLocation == true) {
			searchAddressItems.add(AddressUtils.currentLocationItem)
		}
		if (starterConfig?.sectionsConfig?.showAddNewAddress == true && LoginSignUpUtils.isUserLoggedIn()) {
			searchAddressItems.add(AddressUtils.addNewAddressItem)
		}

		addressMap[AddressViewHolderType.IMPORT_ADDRESS_BANNER]?.let { searchAddressItems.addAll(it) }

		if (addressMap.containsKey(AddressViewHolderType.LOADER) && addressMap[AddressViewHolderType.LOADER].isValidList()) {
			searchAddressItems.addAll(addressMap[AddressViewHolderType.LOADER] ?: listOf())
			return searchAddressItems
		}


		if (addressMap.containsKey(AddressViewHolderType.SAVED_LOCATION_ITEM) && addressMap[AddressViewHolderType.SAVED_LOCATION_ITEM].isValidList()) {
			searchAddressItems.add(AddressUtils.savedAddressHeader)
			val savedAddresses = addressMap[AddressViewHolderType.SAVED_LOCATION_ITEM] ?: listOf()
			savedAddresses.forEach {
				(it as? Address)?.showBackground = false
			}
			searchAddressItems.addAll(savedAddresses)
		}

		if (addressMap.containsKey(AddressViewHolderType.RECENT_LOCATION_ITEM) && addressMap[AddressViewHolderType.RECENT_LOCATION_ITEM].isValidList()) {
			searchAddressItems.add(AddressUtils.recentSearchesHeader)
			searchAddressItems.addAll(addressMap[AddressViewHolderType.RECENT_LOCATION_ITEM] ?: listOf())
		}

		return searchAddressItems
	}

	private fun getCuratedSavedAddress(
		savedAddressItemList: ArrayList<RecyclerViewDataInterface>?
	): List<Address>? {
		return savedAddressItemList?.filterIsInstance<Address>()?.mapNotNull { address ->
			val clonedAddressObject = CommonUtils.clone(address, Address::class.java)
			clonedAddressObject?.apply {
				uiData?.tooltipType = null
				showBackground = false
				uiData?.hideAllIcons = true
				addressType = AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH
			}
		}
	}

	override fun onErrorMain(requestType: ApiRequestType, throwable: Throwable?) {
		super.onErrorMain(requestType, throwable)
		_loadingErrorOverlayDataType.value = LoadingErrorOverlayDataType.ERROR(getScreenType().curate(throwable), null)
	}

	fun fetchOfseDetailPrefData(callback: (HashMap<Int, AddressIdState>?) -> Unit) {
		viewModelScope.launch(Dispatchers.IO + exceptionHandlerForLogger) {
			val data =
				QuickDeliveryLib.preferencesDBManager.getObject<HashMap<Int, AddressIdState>>(SharedPrefsKeys.OFSE_DETAIL_PAGE_DISMISSED_PREF_NAME)
			callback.invoke(data)
		}
	}

	override fun getScreenType() = ScreenType.SearchAddress

	fun fetchShareAddressData(id: Int) {
		viewModelScope.launch(Dispatchers.IO + getShareAddressExceptionHandler(id)) {
			_shareAddressResponseLd.postValue(Pair(id, apiRepo.getShareAddressData(id.toString())))
		}
	}

	private fun getShareAddressExceptionHandler(id: Int): CoroutineExceptionHandler {
		return CoroutineExceptionHandler { _, throwable ->
			viewModelScope.launch(Dispatchers.Main) {
				showToast(ResourceUtils.getString(R.string.something_went_wrong_please_try_again))
				Timber.e(throwable)
			}
			_shareAddressResponseLd.postValue(Pair(id, null))
		}
	}

	fun reset() {
		_shareAddressResponseLd.value = Pair(-1, null)
	}
}
