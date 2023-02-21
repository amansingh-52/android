package com.grofers.customerapp.common.location

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTraceAttributes
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationFetchType
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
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
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.location.models.LocationConfigs
import com.grofers.customerapp.common.location.utils.SSIDLocationUtils
import com.grofers.customerapp.core.logger.Log
import com.zomato.commons.logging.ZLogger
import java.lang.ref.WeakReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object DeviceLocation : LocationListener {
    private const val LOCATION_SETTINGS = 111

    private var context: WeakReference<Context?>? = null

    private var mFusedLocationClient: FusedLocationProviderClient? = null
    private var mSettingsClient: SettingsClient? = null

    private var mLocationRequest: LocationRequest? = null
    private var mLocationSettingsRequest: LocationSettingsRequest? = null

    private var mLocationCallback: LocationCallback? = null
    var locationResultCallback: DeviceLocationResultCallback? = null

    private var locationUpdateType: LocationUpdateType = LocationUpdateType.ONE_SHOT
    private var locationTimer: Long = 0L
    private var locationSettingsResolutionRetryCount = 0

    private var isWifiLocationFetched = false
    private var isFallbackLocationJobCompleted = false
    private var lastLocation: Location? = null
    private var locationFetchingFallbackJob: Job? = null

    private var locationConfigs = LocationConfigs()

    fun fetchDeviceLocation(
        context: Context?,
        locationResultCallback: DeviceLocationResultCallback?,
        locationUpdateType: LocationUpdateType,
        locationConfigs: LocationConfigs? = null,
        isSkipCachedLocation: Boolean = true
    ) {
        this.context = WeakReference(context)
        this.locationResultCallback = locationResultCallback
        this.locationUpdateType = locationUpdateType
        locationConfigs?.let { this.locationConfigs = it }
        PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH)
        startLocationTracking(isSkipCachedLocation)
    }

    fun stopDeviceLocationUpdates() {
        locationResultCallback = null
        mLocationCallback?.let { mFusedLocationClient?.removeLocationUpdates(it) }
        // todo: pause location updates on pause and resume
    }

    private fun startLocationTracking(isSkipCachedLocation: Boolean) {
        buildGoogleApiClient(context?.get())
        createLocationRequest()
        buildLocationSettingsRequest()
        createLocationCallback()
        startLocationUpdates(isSkipCachedLocation)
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
        mLocationRequest = LocationRequest.create().apply {
            interval = locationConfigs.updateIntervalInMs
            fastestInterval = locationConfigs.fastestUpdateIntervalInMs
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }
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
                locationFetchingFallbackJob?.cancel()
                super.onLocationResult(locationResult)
                locationResult.lastLocation.let {
                    when (locationUpdateType) {
                        LocationUpdateType.ACCURATE_LOCATION -> {
                            if (it.accuracy < locationConfigs.maxAccuracyInMeters ||
                                System.currentTimeMillis() > locationTimer.plus(locationConfigs.maxFetchTimeoutInMs)
                            ) {
                                onLocationFetchSuccess(it)
                                stopDeviceLocationUpdates()
                                context?.get()?.let { ctx ->
                                    SSIDLocationUtils.addSSIDLocation(
                                        ctx,
                                        it.latitude,
                                        it.longitude
                                    )
                                }
                            } else {
                                locationResultCallback?.apply { showLoader() }
                            }
                        }
                        LocationUpdateType.REGULAR -> onLocationFetchSuccess(it)
                        LocationUpdateType.ONE_SHOT -> {
                            onLocationFetchSuccess(it)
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
    private fun startLocationUpdates(isSkipCachedLocation: Boolean) {
        isWifiLocationFetched = false
        isFallbackLocationJobCompleted = false
        context?.get()?.let { context ->
            if (locationConfigs.useLocationFromCache && !isSkipCachedLocation) {
                CoroutineScope(Dispatchers.IO).launch {
                    SSIDLocationUtils.fetchCachedLocationIfPresent(context) {
                        it?.let { location ->
                            CoroutineScope(Dispatchers.Main).launch {
                                onLocationFetchSuccess(location, LocationFetchType.WIFI)
                                isWifiLocationFetched = true
                            }
                        }
                    }
                }
            }
            startFetchingLocationUpdatesFromGps(context)
        }
    }

    private fun startFetchingLocationUpdatesFromGps(context: Context) {
        mLocationSettingsRequest?.let { locationSettingsRequest ->
            mSettingsClient?.checkLocationSettings(locationSettingsRequest)
                ?.addOnSuccessListener(context as Activity) {
                    ZLogger.log(
                        "OnSuccess",
                        "Reached on Success on Request location"
                    )
                    requestForLocationIfEnabled()
                }
                ?.addOnFailureListener(context) { e ->
                    val statusCode = (e as ApiException).statusCode
                    locationResultCallback?.hideLoader()
                    when (statusCode) {
                        LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> try {
                            // Show the dialog by calling startResolutionForResult(), and check the
                            // result in onActivityResult().
                            locationSettingsResolutionRetryCount++
                            if (locationSettingsResolutionRetryCount > locationConfigs.maxResolutionRetryCount) {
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
                                context,
                                LOCATION_SETTINGS
                            )
                        } catch (ex: Exception) {
                            Log.e(
                                "LocationSettingsClient",
                                ex.message,
                                CommonLib.Priority.MEDIUM
                            )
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

    //    Not used anymore
    override fun onLocationChanged(location: Location) {
        when (locationUpdateType) {
            LocationUpdateType.ACCURATE_LOCATION -> {
                if (location.accuracy < locationConfigs.maxAccuracyInMeters ||
                    System.currentTimeMillis() > locationTimer.plus(locationConfigs.maxFetchTimeoutInMs)
                ) {
                    onLocationFetchSuccess(location)
                    stopDeviceLocationUpdates()
                } else {
                    locationResultCallback?.apply { showLoader() }
                }
            }
            LocationUpdateType.REGULAR -> onLocationFetchSuccess(location)
            LocationUpdateType.ONE_SHOT -> {
                onLocationFetchSuccess(location)
                stopDeviceLocationUpdates()
            }
        }
    }

    private fun requestForLocationIfEnabled() {
        mFusedLocationClient?.lastLocation?.apply {
            addOnSuccessListener {
                lastLocation = it
            }
            addOnFailureListener {
                Log.e(
                    "LastLocationFetchingFailure",
                    it.message,
                    CommonLib.Priority.HIGH
                )
            }
        }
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
                locationFetchingFallbackJob = (it as? LifecycleOwner)?.lifecycleScope?.launch {
                    delay(locationConfigs.cancelLocationFetchTimeout)
                    lastLocation?.let {
                        locationResultCallback?.apply {
                            onLocationFetchSuccess(it, LocationFetchType.DEVICE_LAST_LOCATION)
                        }
                    } ?: kotlin.run {
                        locationResultCallback?.apply {
                            hideLoader()
                            failed()
                            Log.e(
                                "LastLocationJobFailure",
                                IllegalStateException("Fetching last location failed").message,
                                CommonLib.Priority.HIGH
                            )
                        }
                    }
                    isFallbackLocationJobCompleted = true
                }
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

    private fun trackDeviceLocationFetched(
        location: Location,
        locationFetchType: LocationFetchType
    ) {
        val properties = hashMapOf<String, Any?>()
        properties[EventConstants.Key.POST_CHANGE_LATITUDE] = location.latitude.toString()
        properties[EventConstants.Key.POST_CHANGE_LONGITUDE] = location.longitude.toString()
        properties[EventConstants.Key.LOCATION_FETCH_ACCURACY] =
            location.accuracy.toString()
        properties[EventConstants.Key.LOCATION_FETCH_ALTITUDE] =
            location.altitude.toString()
        properties[EventConstants.Key.LOCATION_UPDATE_TYPE] = locationUpdateType.name
        properties[EventConstants.Key.TYPE] = locationFetchType
        properties["event_name"] = "Device Location Fetched"
        InteractionAnalytics.trackAction(properties)
    }

    private fun onLocationFetchSuccess(
        location: Location,
        locationFetchType: LocationFetchType = LocationFetchType.GPS
    ) {
        trackDeviceLocationFetched(location, locationFetchType)
        locationResultCallback?.apply {
            if (shouldReturnFetchedLocation()) {
                hideLoader()
                gotLocation(location)
            }

            PerformanceMonitoringManager.putAttribute(
                PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH,
                PerformanceTraceAttributes.LOCATION_FETCH_TYPE,
                locationFetchType.name
            )

            PerformanceMonitoringManager.stopTrace(
                PerformanceTracesConstants.DEVICE_LOCATION_START_TO_FETCH
            )
        }
    }

    private fun shouldReturnFetchedLocation(): Boolean {
        return !isWifiLocationFetched && !isFallbackLocationJobCompleted
    }
}