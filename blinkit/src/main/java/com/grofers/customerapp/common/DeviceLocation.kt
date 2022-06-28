package com.grofers.customerapp.common

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.app.ActivityCompat
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationListener
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.google.android.gms.location.SettingsClient
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.zomato.commons.logging.ZLogger
import java.lang.ref.WeakReference

/**
 * Created by swaraj on 09/05/17.
 */
object DeviceLocation : LocationListener {
    private val LOCATION_SETTINGS = 111

    const val MAX_ACCURACY_VALUE = 10f

    /**
     * Provides status of fetching device location
     */
    enum class LocationFetchState {
        FAILED, STARTED, FETCHED
    }

    /**
     * Provides access to the Fused Location Provider API.
     */
    private var mFusedLocationClient: FusedLocationProviderClient? = null

    /**
     * Provides access to the Location Settings API.
     */
    private var mSettingsClient: SettingsClient? = null

    /**
     * Keeps a count of retries made by SettingsClient for
     * resolving the Location Settings of the user.
     */
    private var locationSettingsResolutionRetryCount = 0

    /**
     * Stores parameters for requests to the FusedLocationProviderApi.
     */
    private var mLocationRequest: LocationRequest? = null

    /**
     * Stores the types of location services the client is interested in using. Used for checking
     * settings to determine if the device has optimal location settings.
     */
    private var mLocationSettingsRequest: LocationSettingsRequest? = null

    /**
     * Callback for Location events.
     */
    private var mLocationCallback: LocationCallback? = null

    /**
     * Represents a geographical location.
     */
    var currentLocation: Location? = null
    private var context: WeakReference<Context?>? = null
    var locationResultCallback: DeviceLocationResultCallback? = null
    private var locationUpdateType: LocationUpdateType = LocationUpdateType.ONE_SHOT
    private var locationTimer: Long = 0L
    private var maxAccurateDistance: Float = MAX_ACCURACY_VALUE

    enum class LocationUpdateType {
        ONE_SHOT,

        /**
         * In this case requestor needs to call stopFetchingDeviceLocation
         */
        REGULAR,

        /**
         * In this case requestor needs to fetch accurate location upto x meters
         */
        ACCURATE_LOCATION
    }

    fun fetchDeviceLocation(
        context: Context?,
        locationResultCallback: DeviceLocationResultCallback?,
        locationUpdateType: LocationUpdateType,
        maxAccurateDistance: Float?,
    ) {
        this.context = WeakReference(context)
        this.locationResultCallback = locationResultCallback
        this.locationUpdateType = locationUpdateType
        if (maxAccurateDistance != null) {
            this.maxAccurateDistance = maxAccurateDistance
        }
        PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
        startLocationTracking()
    }

    fun stopDeviceLocationUpdates() {
        locationResultCallback = null
        mLocationCallback?.let { mFusedLocationClient?.removeLocationUpdates(it) }
        // todo: pause location updates on pause and resume
    }

    private fun startLocationTracking() {
        buildGoogleApiClient(context?.get())
        createLocationRequest()
        buildLocationSettingsRequest()
        createLocationCallback()
        startLocationUpdates()
    }

    @Synchronized
    private fun buildGoogleApiClient(context: Context?) {
        if (context != null) {
            if (mFusedLocationClient == null) {
                mFusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            }
            if (mSettingsClient == null) {
                mSettingsClient = LocationServices.getSettingsClient(context)
            }
        }
    }

    private fun createLocationRequest() {
        mLocationRequest = LocationRequest()
        mLocationRequest?.interval = UPDATE_INTERVAL_IN_MILLISECONDS
        mLocationRequest?.fastestInterval = FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS
        mLocationRequest?.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
    }

    private fun buildLocationSettingsRequest() {
        val builder = LocationSettingsRequest.Builder()
        mLocationRequest?.let { builder.addLocationRequest(it) }
        mLocationSettingsRequest = builder.build()
    }

    /**
     * Creates a callback for receiving location events.
     */
    private fun createLocationCallback() {
        mLocationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)
                locationResult.lastLocation?.let {
                        currentLocation = it
                        trackDeviceLocationFetched()
                    when (locationUpdateType) {
                        LocationUpdateType.ACCURATE_LOCATION -> {
                            Log.d("Check", "Check")
                            if (it.accuracy < maxAccurateDistance || System.currentTimeMillis() > locationTimer.plus(
                                    MAX_FETCH_TIME
                                )
                            ) {
                                locationResultCallback?.apply {
                                    hideLoader()
                                    gotLocation(currentLocation)
                                    PerformanceMonitoringManager.stopTrace(
                                        PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH
                                    )
                                }
                                stopDeviceLocationUpdates()
                            } else {
                                locationResultCallback?.apply {
                                    showLoader()
                                }
                            }
                        }
                        LocationUpdateType.REGULAR -> locationResultCallback?.apply {
                            hideLoader()
                            gotLocation(currentLocation)
                            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
                        }
                        LocationUpdateType.ONE_SHOT -> {
                            locationResultCallback?.apply {
                                hideLoader()
                                gotLocation(currentLocation)
                                PerformanceMonitoringManager.stopTrace(
                                        PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH
                                    )
                                }
                                stopDeviceLocationUpdates()
                            }
                        }
                }
            }
        }
    }

    /**
     * Requests location updates from the FusedLocationApi. Note: we don't call this unless location
     * runtime permission has been granted.
     */
    private fun startLocationUpdates() {
        context?.get()?.let {
            mLocationSettingsRequest?.let { locationSettingsRequest ->
                mSettingsClient?.checkLocationSettings(locationSettingsRequest)
                    ?.addOnSuccessListener(it as Activity) {
                        ZLogger.log(
                            "OnSuccess",
                            "Reached on Success on Request location"
                        )
                        requestForLocationIfEnabled()
                    }
                    ?.addOnFailureListener(it) { e ->
                        val statusCode = (e as ApiException).statusCode
                        locationResultCallback?.hideLoader()
                        when (statusCode) {
                            LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> try {
                                // Show the dialog by calling startResolutionForResult(), and check the
                                // result in onActivityResult().
                                locationSettingsResolutionRetryCount++
                                if (locationSettingsResolutionRetryCount > MAX_LOCATION_SETTINGS_RESOLUTION_COUNT) {
                                    Log.e(
                                        "LocationSettingsClient",
                                        IllegalStateException("LocationSettingsClient: Max Retries Reached").message,
                                        CommonLib.Priority.MEDIUM
                                    )
                                    locationSettingsResolutionRetryCount = 0
                                    locationResultCallback?.apply {
                                        failed()
                                    }
                                    return@addOnFailureListener
                                }
                                val rae = e as ResolvableApiException
                                rae.startResolutionForResult(
                                    it,
                                    LOCATION_SETTINGS
                                )
                            } catch (ex: Exception) {
                                Log.e("LocationSettingsClient", ex.message, CommonLib.Priority.MEDIUM)
                                locationResultCallback?.apply {
                                    failed()
                                }
                            }
                            LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                                locationResultCallback?.apply {
                                    failed()
                                }
                                Log.e(
                                    "LocationSettingsClient",
                                    IllegalStateException("LocationSettingsClient: Settings change unavailable").message,
                                    CommonLib.Priority.MEDIUM
                                )
                            }
                        }
                    }
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        location.let {
            currentLocation = location
            when (locationUpdateType) {
                LocationUpdateType.ACCURATE_LOCATION -> {
                    if (it.accuracy < maxAccurateDistance || System.currentTimeMillis() > locationTimer.plus(
                            MAX_FETCH_TIME
                        )
                    ) {
                        locationResultCallback?.apply {
                            hideLoader()
                            gotLocation(currentLocation)
                            PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
                        }
                        stopDeviceLocationUpdates()
                    } else {
                        locationResultCallback?.apply {
                            showLoader()
                        }
                    }
                }
                LocationUpdateType.REGULAR -> locationResultCallback?.apply {
                    hideLoader()
                    gotLocation(location)
                    PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
                }
                LocationUpdateType.ONE_SHOT -> {
                    locationResultCallback?.apply {
                        hideLoader()
                        gotLocation(location)
                        PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
                    }
                    stopDeviceLocationUpdates()
                }
            }
        }
    }

    private fun requestForLocationIfEnabled() {
        context?.get()?.let {
            if (ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                locationTimer = System.currentTimeMillis()
                requestLocationUpdates()
            }
        }
    }

    private fun requestLocationUpdates() {
        val looper = Looper.myLooper()
        if (mLocationRequest != null && mLocationCallback != null && looper != null) {
            mLocationRequest?.let { locationRequest ->
                mLocationCallback?.let { locationCallback ->
                    mFusedLocationClient?.requestLocationUpdates(
                        locationRequest,
                        locationCallback, looper
                    )
                }
            }
        }
    }

    private fun trackDeviceLocationFetched() {
        val properties = hashMapOf<String, Any?>()
        properties[EventConstants.Key.POST_CHANGE_LATITUDE] = currentLocation?.latitude.toString()
        properties[EventConstants.Key.POST_CHANGE_LONGITUDE] = currentLocation?.longitude.toString()
        properties[EventConstants.Key.LOCATION_FETCH_ACCURACY] =
            currentLocation?.accuracy.toString()
        properties[EventConstants.Key.LOCATION_FETCH_ALTITUDE] =
            currentLocation?.altitude.toString()
        properties[EventConstants.Key.LOCATION_UPDATE_TYPE] = locationUpdateType.name
        properties["event_name"] = "Device Location Fetched"
        InteractionAnalytics.trackAction(properties)
    }

    interface DeviceLocationResultCallback {
        fun gotLocation(location: Location?) {}
        fun showLoader() {}
        fun hideLoader() {}
        fun failed() {}
    }

    const val UPDATE_INTERVAL_IN_MILLISECONDS: Long = 30000
    const val FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS: Long = 5000
    const val MAX_LOCATION_SETTINGS_RESOLUTION_COUNT = 5
    const val MAX_FETCH_TIME: Long = 15000

}