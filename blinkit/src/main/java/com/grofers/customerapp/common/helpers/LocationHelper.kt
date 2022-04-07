package com.grofers.customerapp.common.helpers

import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.grofers.quickdelivery.ui.screens.cart.utils.CartConstants

object LocationHelper {
    val defaultLocation = LatLng(0.0,0.0)
    fun onLocationChanged(locationAndAddress: LocationAndAddress?) {
        if (locationAndAddress?.address?.addressId?.equals(CartConstants.NO_ADDRESS_ID) == false) {
            PreferencesManager.putStringNow(
                CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID,
                locationAndAddress.address?.addressId.toString()
            )
            PreferencesManager.putStringNow(
                CommonLib.SharedPrefsKeys.ADDRESS_LABEL,
                locationAndAddress.address?.label
            )
            PreferencesManager.putStringNow(
                CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST,
                locationAndAddress.location.displayLocation
            )
        } else {
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID)
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.ADDRESS_LABEL)
            PreferencesManager.deleteStringNow(CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST)
        }
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LATITUDE, locationAndAddress?.location?.latitude.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LONGITUDE, locationAndAddress?.location?.longitude.toString())
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, locationAndAddress?.location?.displayLocation)
    }

    fun isLatLonPresent(): Boolean {
        if (PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "").isEmpty() || PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "").isEmpty()) {
            return false
        }
        return true
    }

    fun isAddressEquator(latitude: Double, longitude: Double): Boolean {
        return Math.floor(latitude) == 0.0 && Math.floor(longitude) == 0.0
    }

    fun getCurrentLatLng(): LatLng {
        return LatLng(
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble()
        )
    }
 }