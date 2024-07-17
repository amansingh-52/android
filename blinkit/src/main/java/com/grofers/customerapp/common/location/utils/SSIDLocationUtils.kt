package com.grofers.customerapp.common.location.utils

import android.location.Location
import android.location.LocationManager
import com.blinkit.analytics.jumbo.tables.metrics.AppMetricEvent.EventName
import com.blinkit.analytics.jumbo.tables.metrics.constants.AppMetricEventConstants
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.devicedetails.DeviceDetails
import com.blinkit.performance.Performance
import com.grofers.customerapp.common.location.models.SSIDLocation
import com.grofers.quickdelivery.init.QuickDeliveryLib
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 23/08/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
object SSIDLocationUtils {

	private const val SSID_LOCATION_PREF_NAME = "ssid_location"

	private suspend fun readSSIDLocationList(): List<SSIDLocation>? =
		QuickDeliveryLib.preferencesDBManager.getObject<List<SSIDLocation>>(SSID_LOCATION_PREF_NAME)

	private suspend fun readLocationFromPref(ssid: String): Location? {
		val ssidLocation = readSSIDLocationList()?.find { it.ssid == ssid }
		return ssidLocation?.let {
			Location(LocationManager.NETWORK_PROVIDER).apply {
				latitude = ssidLocation.latitude
				longitude = ssidLocation.longitude
			}
		}
	}

	private suspend fun getLocationIfPresent(): Location? = withContext(Dispatchers.IO + CommonUtils.loggerExceptionHandler) {
		if (shouldUseWifiBasedLocationCaching()) {
			try {
				Performance.JUMBO.startSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.WIFI)
				DeviceDetails.getSSID()?.let { wifiSSID ->
					return@withContext readLocationFromPref(wifiSSID)
				}
			} catch (e: Exception) {
				Performance.JUMBO.cancelSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.WIFI)
				Timber.e("Error while getting location from pref : ${e.message}")
			}
		}
		null
	}

	private fun shouldUseWifiBasedLocationCaching(): Boolean = DeviceDetails.isConnectionMetered().not()

	suspend fun fetchCachedLocationIfPresent(onComplete: (locationFromSSID: Location?) -> Unit) {
		onComplete(getLocationIfPresent())
	}

	private suspend fun saveSSIDLocationToPref(
		ssid: String, latitude: Double, longitude: Double
	) {
		val ssidLocationList = readSSIDLocationList()

		val newSSIDLocationList = mutableListOf<SSIDLocation>()
		ssidLocationList?.forEach {
			if (it.ssid != ssid) {
				newSSIDLocationList.add(it)
			}
		}

		val ssidLocation = SSIDLocation(ssid, latitude, longitude)
		newSSIDLocationList.add(ssidLocation)

		QuickDeliveryLib.preferencesDBManager.saveObject(
			SSID_LOCATION_PREF_NAME, newSSIDLocationList
		)
	}

	fun addSSIDLocation(latitude: Double, longitude: Double) {
		CoroutineScope(Dispatchers.IO + CommonUtils.loggerExceptionHandler).launch {
			if (shouldUseWifiBasedLocationCaching()) {
				DeviceDetails.getSSID()?.let { saveSSIDLocationToPref(it, latitude, longitude) }
			}

		}
	}
}

