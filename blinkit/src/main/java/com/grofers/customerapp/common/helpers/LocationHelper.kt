package com.grofers.customerapp.common.helpers

import android.location.LocationManager
import androidx.core.content.ContextCompat.getSystemService
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.models.LocationDetails
import com.blinkit.blinkitCommonsKit.models.UserAddress
import com.blinkit.devicedetails.DeviceDetails
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.init.QuickDeliveryLib
import kotlin.math.floor

object LocationHelper {

	val defaultLocation = LatLng(0.0, 0.0)

	private const val LONGITUDE = "longitude"
	private const val LATITUDE = "latitude"
	const val CURRENT_ADDRESS_ID = "current_address_id"
	private const val CURRENT_ADDRESS = "current_address"
	private const val ADDRESS_LABEL = "address_label"
	private const val RECIPIENTS_NAME = "recipients_name"

	fun onLocationChanged(address: Address?) {
		trackLocationChanged(address)
		saveAddress(address)
	}

	private fun sendAddressToQd(address: Address?) {
		address?.let {
			QuickDeliveryLib.setNewAddress(
				UserAddress(
					addressId = it.id,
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
		properties["previous_address_id"] = PreferencesManager.getInt(CURRENT_ADDRESS_ID, -1)
		properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
		properties["old_latitude"] = PreferencesManager.get(
			LATITUDE, EventConstants.Value.DUMMY_STRING
		)
		properties["old_longitude"] = PreferencesManager.get(
			LONGITUDE, EventConstants.Value.DUMMY_STRING
		)
		properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
		properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
		DeviceDetails.getSSID(BlinkitApplication.getApplicationContext())?.let { ssid ->
			properties[AnalyticsConstants.SSID] = ssid
		}
		InteractionAnalytics.trackAction(properties)
	}

	fun isPreviousLatLonPresent(): Boolean {
		if (getPreviousLatLng() != defaultLocation) return true
		return false
	}

	fun isAddressEquator(latitude: Double, longitude: Double): Boolean {
		return floor(latitude) == 0.0 && floor(longitude) == 0.0
	}

	fun getPreviousLatLng(): LatLng {
		return LatLng(
			getCurrentLat().toDoubleOrNull() ?: 0.0, getCurrentLong().toDoubleOrNull() ?: 0.0
		)
	}

	fun saveAddress(address: Address?) {
		if (address != null && address.id != -1) {
			PreferencesManager.putIntNow(
				CURRENT_ADDRESS_ID, address.id
			)
			PreferencesManager.putStringNow(
				ADDRESS_LABEL, address.label
			)
		} else {
			PreferencesManager.deleteStringNow(CURRENT_ADDRESS_ID)
			PreferencesManager.deleteStringNow(ADDRESS_LABEL)
		}
		PreferencesManager.putStringNow(
			CURRENT_ADDRESS, AddressUtils.getDisplayString(address)
		)
		address?.name?.let {
			PreferencesManager.putStringNow(RECIPIENTS_NAME, it)
		}
		PreferencesManager.putStringNow(LATITUDE, address?.lat.toString())
		PreferencesManager.putStringNow(LONGITUDE, address?.lon.toString())
		sendAddressToQd(address)
	}

	fun canFetchDeviceLocation() = UserDetailsHelper.isInternationalUserFlowEnabled().not() && PermissionUtils.hasPermission(
		PermissionUtils.REQUEST_LOCATION, BlinkitApplication.getApplicationContext()
	) && isLocationProviderEnabled()

	fun isLocationProviderEnabled(): Boolean {
		BlinkitApplication
			.getApplicationContext()
			.let { getSystemService(it, LocationManager::class.java) }
			?.let { locationManager ->
				try {
					return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
						LocationManager.NETWORK_PROVIDER
					)
				} catch (e: Exception) {
					return false
				}
			} ?: return false
	}

	fun trackLocationSelected(address: Address?) {
		val properties = hashMapOf<String, Any?>()
		properties["event_name"] = EventConstants.Name.LOCATION_SELECTED
		properties["previous_address_id"] = PreferencesManager.getInt(CURRENT_ADDRESS_ID, -1)
		properties["new_address_id"] = address?.id ?: EventConstants.Value.DUMMY_INT
		properties["new_latitude"] = address?.lat ?: EventConstants.Value.DUMMY_INT
		properties["new_longitude"] = address?.lon ?: EventConstants.Value.DUMMY_INT
		DeviceDetails.getSSID(BlinkitApplication.getApplicationContext())?.let { ssid ->
			properties[AnalyticsConstants.SSID] = ssid
		}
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

	fun getRecipientsName(): String {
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

	fun clearLocationAndAddress() {
		PreferencesManager.deleteStringNow(LATITUDE)
		PreferencesManager.deleteStringNow(LONGITUDE)


		PreferencesManager.deleteStringNow(CURRENT_ADDRESS_ID)
		PreferencesManager.deleteStringNow(RECIPIENTS_NAME)
		PreferencesManager.deleteStringNow(ADDRESS_LABEL)
		PreferencesManager.deleteStringNow(CURRENT_ADDRESS)
	}
}
