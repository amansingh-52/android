package com.grofers.customerapp.common.helpers

import android.location.LocationManager
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils

object LocationHelper {
    val defaultLocation = LatLng(0.0,0.0)
    fun onLocationChanged(address: Address?) {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = EventConstants.Name.LOCATION_CHANGED
        InteractionAnalytics.trackAction(properties)
        if (address != null && address.id != -1) {
            PreferencesManager.putIntNow(
                CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID,
                address.id
            )
            PreferencesManager.putStringNow(
                CommonLib.SharedPrefsKeys.ADDRESS_LABEL,
                address.label
            )
        } else {
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID)
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.ADDRESS_LABEL)
        }
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LATITUDE, address?.lat.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LONGITUDE, address?.lon.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, AddressUtils.getDisplayString(address))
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
 }