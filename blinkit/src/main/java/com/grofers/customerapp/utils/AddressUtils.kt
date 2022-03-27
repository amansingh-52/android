package com.grofers.customerapp.utils

//import android.app.Activity
//import android.content.Context
//import android.content.Intent
//import android.location.LocationManager
//import android.os.Bundle
//import android.text.TextUtils
//import androidx.fragment.app.DialogFragment
//import com.google.android.gms.maps.model.LatLng
//import com.grofers.customerapp.R
//import com.grofers.customerapp.activities.BaseActivity
//import com.grofers.customerapp.address.ActivityMap
//import com.grofers.customerapp.address.LocationSelectionType
//import com.grofers.customerapp.analyticsv2.ClickAnalytics
//import com.grofers.customerapp.analyticsv2.ClickAnalytics.Companion.trackClick
//import com.grofers.customerapp.analyticsv2.events.core.TrackPayload
//import com.grofers.customerapp.analyticsv2.events.models.ClickSourceData
//import com.grofers.customerapp.analyticsv2.events.models.EventConstants
//import com.grofers.customerapp.base.BaseActivity
//import com.grofers.customerapp.customdialogs.CustomDialogBox
//import com.grofers.customerapp.data.DBWrapper
//import com.grofers.customerapp.databaseManager.GrofersDatabaseManager
//import com.grofers.customerapp.interfaces.ActionCallback
//import com.grofers.customerapp.interfaces.NoticeDialogListener
//import com.grofers.customerapp.models.GeoCodeJSON.AddressComponent
//import com.grofers.customerapp.models.GeoCodeJSON.GooglePlacesLocationObject
//import com.grofers.customerapp.models.address.Address
//import com.grofers.customerapp.utils.analytics.AnalyticsManager
//import java.lang.Double.NEGATIVE_INFINITY
//import java.lang.Double.POSITIVE_INFINITY
//import java.util.*
//import kotlin.collections.HashMap

enum class AddressSelectionType {
    PICK_ADDRESS, ADD_ADDRESS, EDIT_ADDRESS
}

/**
 * Created by shwetatrivedi1 on 6/22/16.
 */
object AddressUtils {

//    @JvmStatic
//    fun getCurrentAddString(address: Address?): String {
//        return address?.apiLocationInfoResponse?.displayAddress?.addressLine ?: ""
//    }
//
//    fun getLocalityString(address: Address?): String {
//        return address?.apiLocationInfoResponse?.displayAddress?.title ?: ""
//    }
//
//    @JvmStatic
//    fun getDisplayStringForSavedAdd(address: Address): String {
//        return if (!TextUtils.isEmpty(address.addressLineFirst)) address.addressLineFirst + ", " + address.addressLineSecond else address.addressLineSecond
//    }
//
//    @JvmStatic
//    fun insertOrUpdateLastSearchResults(
//        grofersDatabaseManager: GrofersDatabaseManager,
//        localityName: String?,
//        city: String?,
//        locality: String?,
//        latitude: String?,
//        longitude: String?,
//        timeStamp: Long
//    ) {
//        if (TextUtils.isEmpty(localityName) || TextUtils.isEmpty(city) || TextUtils.isEmpty(locality) || TextUtils.isEmpty(
//                latitude
//            ) || TextUtils.isEmpty(longitude)
//        ) return
//        grofersDatabaseManager.insertOrUpdateLastSearchResults(
//            localityName,
//            city,
//            locality,
//            latitude,
//            longitude,
//            timeStamp
//        )
//    }
//
//    @JvmStatic
//    fun isSuggestionToBeDisplayed(types: List<String?>): Boolean {
//        return !(types.contains(AddressComponent.ADMINISTRATIVE_AREA_1) ||
//                types.contains(AddressComponent.COUNTRY))
//    }
//
//    /**
//     * Function to calculate the location_source on editing or adding an address
//     *
//     * @param address       Address to be updated
//     * @param currentLatLng Current LatLng on the map. Pass null when map is disabled
//     */
//    // fixme: why location source is calculated based on address fields, it should be set based on how user added address
//    fun calculateAddressLocationSource(address: Address, currentLatLng: LatLng?): Address {
//        if (currentLatLng != null && (address.lat != currentLatLng.latitude || address.lon != currentLatLng.longitude)) {
//            // Used maps and changed pin
//            address.locationSource = Address.SOURCE_MAP
//            address.lat = currentLatLng.latitude
//            address.lon = currentLatLng.longitude
//        } else if (currentLatLng != null && TextUtils.isEmpty(address.locationSource)) {
//            // Used maps, didn't change pin and location_source is empty
//            address.locationSource = DBWrapper.get(
//                CommonLib.SharedPrefsKeys.LOCATION_SOURCE,
//                Address.SOURCE_KEYBOARD
//            )
//        } else if (DBWrapper.get(
//                CommonLib.SharedPrefsKeys.LOCALITY,
//                ""
//            ) == address.locality && DBWrapper.get(
//                CommonLib.SharedPrefsKeys.CITY,
//                ""
//            ) == address.city && DBWrapper.get(
//                CommonLib.SharedPrefsKeys.LOCATION_SOURCE,
//                Address.SOURCE_KEYBOARD
//            ) == Address.SOURCE_GPS
//        ) {
//            // Didn't use maps, and clicked on "Use my location"
//            address.locationSource = Address.SOURCE_GPS
//            address.lat = DBWrapper.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble()
//            address.lon = DBWrapper.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble()
//        } else {
//            // Didn't use maps or click "Use my location:
//            address.locationSource = Address.SOURCE_KEYBOARD
//        }
//        return address
//    }
//
//    // fixme: don't know why this method is in utils, seems like a callback
//    @JvmStatic
//    fun onLocationFetched(data: Intent, grofersDatabaseManager: GrofersDatabaseManager?) {
//        var currentAddressString: String? = null
//        val address: Address? = data.getParcelableExtra(CommonLib.BundleConstants.ADDRESS)
//        val locationSource = data.getStringExtra(CommonLib.BundleConstants.LOCATION_SOURCE)
//        val latitude: String?
//        val longitude: String?
//        if (address == null) {
//            latitude = data.getStringExtra(CommonLib.BundleConstants.LATITUDE)
//            longitude = data.getStringExtra(CommonLib.BundleConstants.LONGITUDE)
//            val city = data.getStringExtra(CommonLib.BundleConstants.CITY)
//            val locality = data.getStringExtra(CommonLib.BundleConstants.LOCALITY)
//            if (!TextUtils.isEmpty(city) && !TextUtils.isEmpty(locality)) {
//                DBWrapper.getInstance()
//                    .save(CommonLib.SharedPrefsKeys.CITY, city)
//                    .save(CommonLib.SharedPrefsKeys.LOCALITY, locality)
//                currentAddressString = String.format(Locale.ENGLISH, "%s, %s", locality, city)
//            }
//        } else {
//            latitude = address.lat.toString()
//            longitude = address.lon.toString()
//            if (!TextUtils.isEmpty(address.city) && !TextUtils.isEmpty(address.locality)) {
//                DBWrapper.getInstance()
//                    .save(CommonLib.SharedPrefsKeys.CITY, address.city)
//                    .save(CommonLib.SharedPrefsKeys.LOCALITY, address.locality)
//                currentAddressString = getCurrentAddString(address)
//            }
//        }
//        DBWrapper.getInstance().close()
//        CommonLib.onLocationChanged(
//            grofersDatabaseManager,
//            latitude,
//            longitude,
//            currentAddressString,
//            locationSource
//        )
//    }
//
//    @JvmStatic
//    fun openLaunchLocationSettingsDialog(activity: BaseActivity, actionCallback: ActionCallback?) {
//        val dialogBox = CustomDialogBox()
//        val bundle = Bundle()
//        bundle.putString(
//            CustomDialogBox.TITLE,
//            StringUtils.getString(activity, R.string.location_permission_title)
//        )
//        bundle.putString(
//            CustomDialogBox.MESSAGE,
//            StringUtils.getString(activity, R.string.location_perm_post_never_ask_msg)
//        )
//        bundle.putString(
//            CustomDialogBox.BUTTON_POSITIVE,
//            StringUtils.getString(activity, R.string.go_to_settings)
//        )
//        bundle.putString(
//            CustomDialogBox.BUTTON_NEGATIVE,
//            StringUtils.getString(activity, R.string.cancel)
//        )
//        bundle.putInt(CustomDialogBox.ID, CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN)
//        dialogBox.arguments = bundle
//        dialogBox.isCancelable = false
//        dialogBox.setNoticeDialogListener(object : NoticeDialogListener {
//            override fun onDialogPositiveClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
//                if (id == CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN) {
//                    BaseActivity.launchSystemSettings(
//                        StringUtils.getString(
//                            activity,
//                            R.string.location_permission_toast
//                        ), activity
//                    )
//                }
//                actionCallback?.positiveAction()
//            }
//
//            override fun onDialogNegativeClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
//                val settingsDialog =
//                    activity.supportFragmentManager.findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as? CustomDialogBox
//                settingsDialog?.dismiss()
//                actionCallback?.negativeAction()
//            }
//
//            override fun onDialogNeutralClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {}
//            override fun onDialogDismiss(dialog: DialogFragment, bundle: Bundle?, id: Int) {}
//        })
//        dialogBox.show(
//            activity.supportFragmentManager,
//            CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS
//        )
//    }
//
//    @JvmStatic
//    fun isLocationEnabled(context: Context): Boolean {
//        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
//        if (locationManager != null) {
//            val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
//            val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
//            return gpsEnabled || networkEnabled
//        }
//        return false
//    }
//
//    @JvmStatic
//    val currentCoordinates: Map<String, String>
//        get() {
//            val coordinates: MutableMap<String, String> = HashMap()
//            coordinates[CommonLib.Headers.LATITUDE] =
//                DBWrapper.get(CommonLib.SharedPrefsKeys.LATITUDE, null)
//            coordinates[CommonLib.Headers.LONGITUDE] =
//                DBWrapper.get(CommonLib.SharedPrefsKeys.LONGITUDE, null)
//            return coordinates
//        }
//
//    private fun getActivityAddNewAddressBundle(address: Address?, merchantIds: List<String?>?, addressSelectionType: AddressSelectionType): Bundle {
//        val bundle = Bundle()
//        bundle.putParcelable(CommonLib.BundleConstants.ADDRESS, address)
//        bundle.putStringArrayList(
//            CommonLib.BundleConstants.MERCHANT_IDS,
//            merchantIds as ArrayList<String?>?
//        )
//        bundle.putBoolean(CommonLib.BundleConstants.IS_EDIT_ADDRESS, addressSelectionType == AddressSelectionType.EDIT_ADDRESS)
//        bundle.putSerializable(CommonLib.BundleConstants.ADDRESS_SELECTION_TYPE, addressSelectionType)
//        return bundle
//    }
//
//    @JvmStatic
//    fun openActivityAddNewAddressIntent(
//        activity: Activity,
//        requestTag: Int,
//        address: Address?,
//        merchantIds: List<String?>?,
//        addressSelectionType: AddressSelectionType
//    ) {
//        val intent = Intent(activity, ActivityMap::class.java)
//        intent.putExtras(getActivityAddNewAddressBundle(address, merchantIds, addressSelectionType))
//        activity.startActivityForResult(intent, requestTag)
//        activity.overridePendingTransition(R.anim.slide_in_from_right, R.anim.slide_out_to_left)
//    }
//
//    /**
//     * Ray intersection algorithm
//     */
//    @JvmStatic
//    fun isPointInsidePolygon(point: LatLng, polygonPoints: List<LatLng>): Boolean {
//        var maxLat: Double = NEGATIVE_INFINITY
//        var maxLon: Double = NEGATIVE_INFINITY
//        var minLat: Double = POSITIVE_INFINITY
//        var minLon: Double = POSITIVE_INFINITY
//        for (polygonPoint in polygonPoints) {
//            maxLat = maxLat.coerceAtLeast(polygonPoint.latitude)
//            minLat = minLat.coerceAtMost(polygonPoint.latitude)
//            maxLon = maxLon.coerceAtLeast(polygonPoint.longitude)
//            minLon = minLon.coerceAtMost(polygonPoint.longitude)
//        }
//        if (point.latitude > maxLat || point.latitude < minLat || point.longitude > maxLon || point.longitude < minLon) {
//            return false
//        }
//        val outsidePoint = LatLng(point.latitude, maxLon + 0.0001)
//        var intersectionCount = 0
//        for (index in 0 until polygonPoints.size - 1) {
//            val current = polygonPoints[index]
//            val next = polygonPoints[index + 1]
//            if (doRayIntersect(current, next, point, outsidePoint)) {
//                intersectionCount += 1
//            }
//        }
//        return intersectionCount % 2 != 0
//    }
//
//    private fun doRayIntersect(current: LatLng, next: LatLng, point: LatLng, outsidePoint: LatLng): Boolean {
//        // Equation of form Ax + By + C = 0
//        val A1: Double = next.latitude - current.latitude
//        val B1: Double = current.longitude - next.longitude
//        val C1: Double = next.longitude * current.latitude - current.longitude * next.latitude
//        var D1: Double = A1 * point.longitude + B1 * point.latitude + C1
//        var D2: Double = A1 * outsidePoint.longitude + B1 * outsidePoint.latitude + C1
//        if (D1 > 0 && D2 > 0 || D1 < 0 && D2 < 0) {
//            return false
//        }
//        val A2: Double = outsidePoint.latitude - point.latitude
//        val B2: Double = point.longitude - outsidePoint.longitude
//        val C2: Double = outsidePoint.longitude * point.latitude - point.longitude * outsidePoint.latitude
//        D1 = A2 * current.longitude + B2 * current.latitude + C2
//        D2 = A2 * next.longitude + B2 * next.latitude + C2
//        return !(D1 > 0 && D2 > 0 || D1 < 0 && D2 < 0)
//    }
//
//
//    @JvmStatic
//    fun updateDBWhenAddressChanged(
//        id: String?
//    ) {
//        DBWrapper.getInstance()
//            .save(CommonLib.SharedPrefsKeys.DIALOG_PRIORITY_LAST_SEEN, 0L)
//        if (TextUtils.isEmpty(id)) {
//            DBWrapper.getInstance().delete(CommonLib.SharedPrefsKeys.PREFERRED_ADD_ID_FOR_CHECKOUT)
//        }
//        DBWrapper.getInstance().close()
//    }
//
//    @JvmStatic
//    fun isValidLocality(addressObject: Address): Boolean {
//        return (!TextUtils.isEmpty(addressObject.city)
//                && !TextUtils.isEmpty(addressObject.locality))
//    }
//
//    @JvmOverloads
//    @JvmStatic
//    fun sendEventsForClick(
//        eventName: String?,
//        addressId: String?,
//        searchString: String? = CommonLib.DEFAULT,
//        pos: String? = CommonLib.DEFAULT,
//        selectionType: String? = CommonLib.DEFAULT,
//        placeId: String? = CommonLib.DEFAULT
//    ) {
//        val properties: MutableMap<String, String?> = HashMap()
//        properties[EventConstants.Key.EVENT_SOURCE_IDENTIFIER] = eventName
//        properties[EventConstants.Key.SEARCH_STRING] = searchString
//        properties[EventConstants.Key.SEARCH_INDEX] = pos
//        properties[EventConstants.Key.SEARCH_RESULT_SELECTED] = placeId
//        properties[EventConstants.Key.SEARCH_SELECTION_LOC_TYPE] = selectionType
//        properties[EventConstants.Key.ADDRESS_ID] = addressId
//        trackClick(TrackPayload(EventConstants.Name.PICK_LOCALITY_CLICKED, properties, null), null)
//    }
//
//    @JvmStatic
//    fun updateAddressWithGoogleInfo(address: Address?, locationObject: GooglePlacesLocationObject?) : Address {
//        return (address ?: Address()).apply {
//            if(locality.isNullOrEmpty()) {
//                locality = locationObject?.locality ?: ""
//            }
//            if(city.isNullOrEmpty()) {
//                city = locationObject?.city ?: ""
//            }
//            if(name.isNullOrEmpty()) {
//                name = locationObject?.name ?: ""
//            }
//            if(placeId.isNullOrEmpty()) {
//                placeId = locationObject?.placeId ?: ""
//            }
//            locationType = when {
//                locationObject?.types?.size ?: 0 > 0 -> locationObject?.types?.get(addressType)
//                else -> locationType ?: ""
//            }
//            apiLocationInfoResponse.displayAddress.title = locality
//            apiLocationInfoResponse.displayAddress.description = city
//        }
//    }
//
//    @JvmStatic
//    fun trackLocationChanged(address: Address?) {
//        val identifier = if (address?.id != null)  LocationSelectionType.ADDRESS.toString() else LocationSelectionType.SUGGESTION.toString()
//        val properties = HashMap<String, Any?>()
//        properties[EventConstants.Key.POST_CHANGE_LATITUDE] = address?.lat
//        properties[EventConstants.Key.POST_CHANGE_LONGITUDE] = address?.lon
//        properties[EventConstants.Key.ADDRESS_ID] = address?.id
//        ClickAnalytics.trackClickWithSource( TrackPayload(EventConstants.Name.LOCATION_CHANGED, properties, null) , ClickSourceData(uniqueIdentifierOfView = identifier))
//    }
}