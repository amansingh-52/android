package com.grofers.customerapp.common.helpers

import android.location.LocationManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.common.helpers.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.common.models.LocationDetails
import com.blinkit.blinkitCommonsKit.common.models.UserAddress
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils

object LocationHelper {
    val defaultLocation = LatLng(0.0, 0.0)

    private const val LONGITUDE = "longitude"
    private const val LATITUDE = "latitude"
    private const val CURRENT_ADDRESS_ID = "current_address_id"
    private const val CURRENT_ADDRESS = "current_address"
    private const val ADDRESS_LABEL = "address_label"
    private const val RECIPIENTS_NAME = "recipients_name"

    fun onLocationChanged(address: Address?) {
        trackLocationChanged(address)
        saveAddress(address, true)
    }


    private fun trackLocationChanged(address: Address?) {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = EventConstants.Name.LOCATION_CHANGED
        properties["previous_address_id"] =
            PreferencesManager.getInt(CURRENT_ADDRESS_ID, -1)
        properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
        properties["old_latitude"] = PreferencesManager.get(
            LATITUDE,
            EventConstants.Value.DUMMY_STRING
        )
        properties["old_longitude"] = PreferencesManager.get(
            LONGITUDE,
            EventConstants.Value.DUMMY_STRING
        )
        properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
        properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
        InteractionAnalytics.trackAction(properties)
    }

    fun isPreviousLatLonPresent(): Boolean {
        if (getCurrentLat()
                .isEmpty() || getCurrentLong()
                .isEmpty()
        ) {
            return false
        }
        return true
    }

    fun isAddressEquator(latitude: Double, longitude: Double): Boolean {
        return Math.floor(latitude) == 0.0 && Math.floor(longitude) == 0.0
    }

    fun getPreviousLatLng(): LatLng {
        return LatLng(
            getCurrentLat().toDoubleOrNull() ?: 0.0,
            getCurrentLong().toDoubleOrNull() ?: 0.0
        )
    }

    fun saveAddress(address: Address?, triggerRefresh: Boolean = false) {
        if (address != null && address.id != -1) {
            PreferencesManager.putIntNow(
                CURRENT_ADDRESS_ID,
                address.id
            )
            PreferencesManager.putStringNow(
                ADDRESS_LABEL,
                address.label
            )
        } else {
            PreferencesManager.deleteStringNow(CURRENT_ADDRESS_ID)
            PreferencesManager.deleteStringNow(ADDRESS_LABEL)
        }
        PreferencesManager.putStringNow(
            CURRENT_ADDRESS,
            AddressUtils.getDisplayString(address)
        )
        PreferencesManager.putStringNow(RECIPIENTS_NAME, address?.name)
        PreferencesManager.putStringNow(LATITUDE, address?.lat.toString())
        PreferencesManager.putStringNow(LONGITUDE, address?.lon.toString())
        address?.let {
            AddressAndLocationHelper.updateUserAddress(
                UserAddress(
                    addressId = it.id ?: -1,
                    label = it.label,
                    addressLineSecond = it.displayLineSecond,
                    addressLineFirst = it.displayLineFirst,
                    location = LocationDetails(
                        it.lat, it.lon, AddressUtils.getDisplayString(it)
                    )
                ),
                triggerRefresh
            )
        }
    }

    fun saveLocationDetails(lat: String, lon: String, displayAddress: String? = null) {
        PreferencesManager.putStringNow(LATITUDE, lat)
        PreferencesManager.putStringNow(LONGITUDE, lon)
        displayAddress?.let {
            PreferencesManager.putStringNow(
                CURRENT_ADDRESS,
                displayAddress
            )
        }
        AddressAndLocationHelper.updateUserLocation(
            LocationDetails(
                lat.toDoubleOrNull() ?: 0.0,
                lon.toDoubleOrNull() ?: 0.0,
                displayAddress
            ), false
        )
    }

    fun isProviderEnabled(locationManager: LocationManager?): Boolean {
        locationManager?.let {
            return (isGPSEnabled(locationManager) || isNetworkEnabled(locationManager))
        } ?: run {
            return false
        }
    }

    private fun isGPSEnabled(locationManager: LocationManager?): Boolean {
        locationManager?.let {
            try {
                return when (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    true -> true
                    false -> false
                }
            } catch (exception: Exception) {
            }
        }
        return false
    }

    private fun isNetworkEnabled(locationManager: LocationManager?): Boolean {
        locationManager?.let {
            try {
                return when (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    true -> true
                    false -> false
                }
            } catch (exception: Exception) {
            }
        }
        return false
    }

    fun trackLocationSelected(address: Address?) {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = EventConstants.Name.LOCATION_SELECTED
        properties["previous_address_id"] =
            PreferencesManager.getInt(CURRENT_ADDRESS_ID, -1)
        properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
        properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
        properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
        InteractionAnalytics.trackAction(properties)
    }

    fun getCurrentLat(): String {
        return PreferencesManager.get(LATITUDE, "")
    }

    fun getCurrentLong(): String {
        return PreferencesManager.get(LONGITUDE, "")
    }

    fun getCurrentAddress(): String {
        return PreferencesManager.get(CURRENT_ADDRESS, "")
    }

    fun getCurrentAddressId(): Int {
        return PreferencesManager.getInt(CURRENT_ADDRESS_ID, -1)
    }

    fun getAddressLabel(): String {
        return PreferencesManager.get(ADDRESS_LABEL, "")
    }

    fun getRecipientsName(): String? {
        return PreferencesManager.get(RECIPIENTS_NAME, null)
    }
}