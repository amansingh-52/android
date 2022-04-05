package com.grofers.customerapp.ui.screens.address.locationPicker

//import android.content.Context
//import android.text.TextUtils
//import androidx.annotation.StringRes
//import com.grofers.customerapp.R
//import com.grofers.customerapp.data.DBWrapper
//import com.grofers.customerapp.databaseManager.GrofersDatabaseManager
//import com.grofers.customerapp.events.FetchLocalityEvent
//import com.grofers.customerapp.interfaces.OnAddressResultCallback
//import com.grofers.customerapp.interfaces.RetroErrorListener
//import com.grofers.customerapp.log.Log
//import com.grofers.customerapp.models.GeoCodeJSON.GooglePlacesLocationObject
//import com.grofers.customerapp.models.address.Address
//import com.grofers.customerapp.networking.ApiManager
//import com.grofers.customerapp.singletons.DeviceLocation
//import com.grofers.customerapp.utils.AddressUtils
//import com.grofers.customerapp.utils.CommonLib
//import com.grofers.customerapp.utils.RemoteConfigUtils
//import de.greenrobot.event.EventBus
//import java.io.IOException
//
//class LocationPresenter(val remoteConfigUtils: RemoteConfigUtils, val apiManager: ApiManager, val deviceLocation: DeviceLocation) :
//    ILocationPresenter {
//
//    val LOG_TAG: String = LocationPresenter::class.java.simpleName
//
//    override fun makePlaceDetailsCall(placesLocationObject: GooglePlacesLocationObject, locationDetailApiListener: LocationDetailApiListener?) {
//        apiManager.makeLocationInfoCall(placesLocationObject.placeId, if (TextUtils.isEmpty(placesLocationObject.placeId))
//            placesLocationObject.lat.toDouble() else null, if (TextUtils.isEmpty(placesLocationObject.placeId))
//            placesLocationObject.lon.toDouble() else null, { response, _, _ ->
//
//            val addressObject = Address()
//            addressObject.apiLocationInfoResponse = response
//            addressObject.lat = response.coordinate.lat
//            addressObject.lon = response.coordinate.lon
//            addressObject.city = response.city
//            addressObject.locality = response.locality
//            locationDetailApiListener?.processResponse(addressObject, placesLocationObject)
//        }, object : RetroErrorListener<Any> {
//            override fun onErrorResponse(response: Any?, statusCode: Int, headers: MutableMap<String, String>?, apiUrl: String?) {
//                Log.e(LOG_TAG, statusCode.toString(), CommonLib.Priority.HIGH)
//                locationDetailApiListener?.showError(R.string.str_title_server_error)
//            }
//
//            override fun onErrorResponse(t: Throwable?) {
//                @StringRes val errorString: Int = if (t != null && t is IOException)
//                    R.string.no_internet_connection
//                else
//                    R.string.str_title_server_error
//
//                locationDetailApiListener?.showError(errorString)
//                Log.e(LOG_TAG, t, CommonLib.Priority.HIGH)
//            }
//        })
//    }
//
//    override fun fetchAddressFromLocation(latitude: Double, longitude: Double, onAddressResultCallback: OnAddressResultCallback) {
//        apiManager.makeLocationInfoCall(null, latitude, longitude, { response, _, _ ->
//            val addressObject = Address()
//            addressObject.lat = latitude
//            addressObject.lon = longitude
//            addressObject.city = response.city
//            addressObject.locality = response.locality
//            addressObject.apiLocationInfoResponse = response
//
//            addressObject.apiLocationInfoResponse.coordinate.lat = latitude
//            addressObject.apiLocationInfoResponse.coordinate.lon = longitude
//
//            val currentAddressString: String = response.displayAddress.description
//            val currentLocalityString: String = response.displayAddress.title
//
//            onAddressResultCallback.onAddressFetched(addressObject, currentLocalityString, currentAddressString)
//        }, object : RetroErrorListener<Any> {
//            override fun onErrorResponse(response: Any?, statusCode: Int, headers: MutableMap<String, String>?, apiUrl: String?) {
//                onAddressResultCallback.onAddressFetched(null, "", "")
//            }
//
//            override fun onErrorResponse(t: Throwable) {
//                onAddressResultCallback.onException(t)
//            }
//        })
//    }
//
//    override fun fetchLocality(context: Context, grofersDatabaseManager: GrofersDatabaseManager, addressObject: Address) {
//        apiManager.makeLocationInfoCall(null, addressObject.lat, addressObject.lon, { response, _, _ ->
//
//            val currentAddressString = response.displayAddress.addressLine
//            DBWrapper.getInstance()
//                    .save(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, currentAddressString)
//                    .save(CommonLib.SharedPrefsKeys.LOCALITY, response.locality)
//                    .save(CommonLib.SharedPrefsKeys.CITY, response.city)
//                    .save(CommonLib.SharedPrefsKeys.ADDRESS_LABEL, addressObject.label)
//                    .close()
//
//            EventBus.getDefault().post(FetchLocalityEvent(FetchLocalityEvent.SUCCESS))
//            AddressUtils.insertOrUpdateLastSearchResults(
//                    grofersDatabaseManager,
//                    currentAddressString,
//                    response.city,
//                    response.locality,
//                    addressObject.apiLocationInfoResponse.coordinate.lat.toString(),
//                    addressObject.apiLocationInfoResponse.coordinate.lon.toString(),
//                    System.currentTimeMillis())
//        }, object : RetroErrorListener<Any> {
//
//            override fun onErrorResponse(response: Any?, statusCode: Int, headers: MutableMap<String, String>?, apiUrl: String?) {
//                EventBus.getDefault().post(FetchLocalityEvent(FetchLocalityEvent.FAILURE))
//            }
//
//            override fun onErrorResponse(t: Throwable) {
//                EventBus.getDefault().post(FetchLocalityEvent(t, FetchLocalityEvent.FAILURE))
//                Log.e(LOG_TAG, t, CommonLib.Priority.LOW)
//            }
//        })
//    }
//}