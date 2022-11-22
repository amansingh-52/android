package com.grofers.customerapp.common.helpers

import android.location.LocationManager
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.models.LocationDetails
import com.blinkit.blinkitCommonsKit.models.UserAddress
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.QuickDeliveryLibCommunicatorImpl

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
        saveAddress(address)
    }

    private fun sendAddressToQd(address: Address?) {
        address?.let {
            QuickDeliveryLibCommunicatorImpl.setNewAddress(
                UserAddress(
                    addressId = it.id ?: -1,
                    label = it.label,
                    addressLineSecond = it.displayLineSecond,
                    addressLineFirst = it.displayLineFirst,
                    location = LocationDetails(
                        it.lat, it.lon, AddressUtils.getDisplayString(it)
                    ),
                    recepientName = getRecipientsName()
                ),
            )
        }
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
        if (getPreviousLatLng() != defaultLocation) return true
        return false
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

    fun saveAddress(address: Address?) {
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
        address?.name?.let {
            PreferencesManager.putStringNow(RECIPIENTS_NAME, it)
        }
        PreferencesManager.putStringNow(LATITUDE, address?.lat.toString())
        PreferencesManager.putStringNow(LONGITUDE, address?.lon.toString())
        sendAddressToQd(address)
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
        return PreferencesManager.get(LATITUDE, "0.0")
    }

    fun getCurrentLong(): String {
        return PreferencesManager.get(LONGITUDE, "0.0")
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

    fun getSelectedAddress(): Address {
        return Address(
            id = getCurrentAddressId(),
            lat = getCurrentLat().toDouble(),
            lon = getCurrentLong().toDouble(),
            name = getRecipientsName(),
            label = getAddressLabel(),
            displayLineFirst = getCurrentAddress(),
        ).apply {
            addressLineFirst = getCurrentAddress()
        }
    }
}