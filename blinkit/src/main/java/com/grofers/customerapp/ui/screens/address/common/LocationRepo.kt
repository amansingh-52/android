package com.grofers.customerapp.ui.screens.address.common

import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.LocationInfoQuery
import com.grofers.customerapp.ui.screens.address.common.models.SaveAddressResponse
import com.grofers.customerapp.ui.screens.address.common.models.ShareAddressRequestBody
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class LocationRepo: BaseRepository<AddressList, LocalityApi>(LocalityApi::class.java) {

	private val locationService by lazy { GoogleMapsService() }
	private val recentSearchesDao: RecentLocationSearchesDao by lazy { DatabaseManager.database.recentSearchesDao() }

	override suspend fun fetchPageDataFromApi(apiParams: ApiParams?, forceRefresh: Boolean) = null

	suspend fun getShareAddressData(id: String) = service.getShareAddressData(ShareAddressRequestBody(addressId = id))

	suspend fun getLocationInfo(
		locationInfoQuery: LocationInfoQuery
	): ApiLocationInfoResponse {

		val receiverDetails = CartDataProvider.getOfseContactData(locationInfoQuery.addressId)

		val locationInfo = KeyValueCacheUtils.getLocationInfoMap()?.get(locationInfoQuery.placeId) ?: run {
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
		return locationInfo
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
				source = pageSource, queryMeta = queryMeta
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

	fun resetAutoCompleteSessionToken() {
		locationService.resetAutoCompleteSessionToken()
	}

	companion object {

		const val KEY_HEURISTICS = "heuristics"
	}
}
