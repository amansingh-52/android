package com.grofers.customerapp.common.helpers

import android.location.LocationManager
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.common.helpers.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.common.models.LocationDetails
import com.blinkit.blinkitCommonsKit.common.models.UserAddress
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils

object LocationHelper {
    val defaultLocation = LatLng(0.0,0.0)
    fun onLocationChanged(address: Address?) {
        trackLocationChanged(address)
        if (address != null && address.id != -1) {
            AddressAndLocationHelper.updateUserAddress(
                UserAddress(
                    addressId = address.id,
                    label = address.label,
                    addressLineSecond = address.displayLineSecond,
                    addressLineFirst = address.displayLineFirst,
                    location = LocationDetails(address.lat, address.lon, address.label)
                )
            )
            PreferencesManager.putIntNow(
                CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID,
                address.id
            )
            PreferencesManager.putStringNow(
                CommonLib.SharedPrefsKeys.ADDRESS_LABEL,
                address.label
            )
        } else {
            address?.let {
                AddressAndLocationHelper.updateUserLocation(
                    LocationDetails(
                        it.lat,
                        it.lon,
                        it.label
                    )
                )
            }
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID)
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.ADDRESS_LABEL)
        }
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LATITUDE, address?.lat.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LONGITUDE, address?.lon.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, AddressUtils.getDisplayString(address))
    }



    private fun trackLocationChanged(address: Address?) {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = EventConstants.Name.LOCATION_CHANGED
        properties["previous_address_id"] = PreferencesManager.getInt(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID, -1)
        properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
        properties["old_latitude"] = PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, EventConstants.Value.DUMMY_STRING)
        properties["old_longitude"] = PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, EventConstants.Value.DUMMY_STRING)
        properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
        properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
        InteractionAnalytics.trackAction(properties)
    }

    fun isPreviousLatLonPresent(): Boolean {
        if (PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "").isEmpty() || PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "").isEmpty()) {
            return false
        }
        return true
    }

    fun isAddressEquator(latitude: Double, longitude: Double): Boolean {
        return Math.floor(latitude) == 0.0 && Math.floor(longitude) == 0.0
    }

    fun getPreviousLatLng(): LatLng {
        return LatLng(
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble()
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
            }
            catch (exception: Exception) {}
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
            }
            catch (exception: Exception) {}
        }
        return false
    }

    fun trackLocationSelected(address: Address?) {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = EventConstants.Name.LOCATION_SELECTED
        properties["previous_address_id"] =
            PreferencesManager.getInt(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID, -1)
        properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
        properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
        properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
        InteractionAnalytics.trackAction(properties)
    }
}