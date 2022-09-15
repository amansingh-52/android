package com.grofers.customerapp.common.location.utils

import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.grofers.customerapp.common.location.models.SSIDLocation
import com.grofers.customerapp.utils.NetworkUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by Karan Gourisaria on 23/08/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
object SSIDLocationUtils {
    private const val SSID_LOCATION_PREF_NAME = "ssid_location"

    private suspend fun readSSIDLocationList(): List<SSIDLocation>? =
        QuickDeliveryLib.preferencesDBManager
            .getObject<List<SSIDLocation>>(SSID_LOCATION_PREF_NAME)

    private suspend fun readLocationFromPref(ssid: String): Location? {
        val ssidLocation = readSSIDLocationList()?.find { it.ssid == ssid }
        return ssidLocation?.let {
            Location(LocationManager.NETWORK_PROVIDER).apply {
                latitude = ssidLocation.latitude
                longitude = ssidLocation.longitude
            }
        }
    }

    private suspend fun getLocationIfPresent(context: Context): Location? {
        return withContext(Dispatchers.IO) {
            if (isUseWifiBasedLocationCaching(context)) {
                val wifiSSID = NetworkUtils.getSSID(context)
                if (wifiSSID != NetworkUtils.UNKNOWN_SSID) {
                    return@withContext readLocationFromPref(wifiSSID)
                }
            }
            null
        }
    }

    private fun isUseWifiBasedLocationCaching(context: Context): Boolean {
        return !NetworkUtils.isConnectionMetered(context)
    }

    suspend fun fetchCachedLocationIfPresent(
        context: Context,
        onComplete: (locationFromSSID: Location?) -> Unit
    ) {
        onComplete(getLocationIfPresent(context))
    }

    private suspend fun saveSSIDLocationToPref(
        ssid: String,
        latitude: Double,
        longitude: Double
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
            SSID_LOCATION_PREF_NAME,
            newSSIDLocationList
        )
    }

    fun addSSIDLocation(context: Context, latitude: Double, longitude: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            if (isUseWifiBasedLocationCaching(context)) {
                val wifiSSID = NetworkUtils.getSSID(context)
                if (wifiSSID != NetworkUtils.UNKNOWN_SSID) {
                    saveSSIDLocationToPref(wifiSSID, latitude, longitude)
                }
            }
        }
    }
}