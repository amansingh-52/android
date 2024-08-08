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
import com.blinkit.analytics.jumbo.tables.error.helper.AppErrorEventHelper
import com.blinkit.analytics.jumbo.tables.metrics.AppMetricEvent.EventName
import com.blinkit.analytics.jumbo.tables.metrics.constants.AppMetricEventConstants
import com.grofers.quickdelivery.common.performance.constants.Traces.AppLaunch
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationFetchType
import com.blinkit.blinkitCommonsKit.common.models.LocationFetchType.GPS
import com.blinkit.blinkitCommonsKit.common.models.LocationFetchType.WIFI
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.camelToSnakeCase
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.performance.Performance
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.google.android.gms.location.Priority
import com.google.android.gms.location.SettingsClient
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.EventConstants.Key
import com.grofers.customerapp.common.location.models.LocationConfigs
import com.grofers.customerapp.common.location.utils.SSIDLocationUtils
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.common.performance.utils.PerformanceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import java.lang.ref.WeakReference

object DeviceLocation {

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
		isSkipCachedLocation: Boolean = true,
	) {
		if (UserDetailsHelper.isInternationalUserFlowEnabled())
			return

		this.context = WeakReference(context)
		this.locationResultCallback = locationResultCallback
		this.locationUpdateType = locationUpdateType
		locationConfigs?.let { this.locationConfigs = it }
		Performance.FIREBASE.startTrace(AppLaunch.DEVICE_LOCATION_START_TO_FETCH)
		Performance.JUMBO.startTrace(EventName.LOCATION_FETCH_METRICS)
		startLocationTracking(isSkipCachedLocation)
	}

	fun stopDeviceLocationUpdates() {
		if (UserDetailsHelper.isInternationalUserFlowEnabled())
			return

		locationResultCallback = null
		mLocationCallback?.let { mFusedLocationClient?.removeLocationUpdates(it) }
		// todo: pause location updates on pause and resume
		Performance.JUMBO.stopTrace(EventName.LOCATION_FETCH_METRICS)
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
		mLocationRequest =
			LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, locationConfigs.updateIntervalInMs).apply {
				setMinUpdateIntervalMillis(locationConfigs.fastestUpdateIntervalInMs)
			}.build()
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
		mLocationCallback?.let { mFusedLocationClient?.removeLocationUpdates(it) }
		mLocationCallback = object: LocationCallback() {
			override fun onLocationResult(locationResult: LocationResult) {
				locationFetchingFallbackJob?.cancel()
				super.onLocationResult(locationResult)
				locationResult.lastLocation?.let {
					when (locationUpdateType) {
						LocationUpdateType.ACCURATE_LOCATION -> {
							if (it.accuracy < locationConfigs.maxAccuracyInMeters || System.currentTimeMillis() > locationTimer.plus(
									locationConfigs.maxFetchTimeoutInMs
								)
							) {
								onLocationFetchSuccess(it)
								stopDeviceLocationUpdates()
								SSIDLocationUtils.addSSIDLocation(it.latitude, it.longitude)
							} else {
								locationResultCallback?.apply { showLoader() }
							}
						}
						LocationUpdateType.REGULAR -> {
							onLocationFetchSuccess(it)
						}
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
				locationResultCallback?.showLoader()
				(context as? LifecycleOwner)?.lifecycleScope?.launch(Dispatchers.IO + CommonUtils.loggerExceptionHandler) {
					SSIDLocationUtils.fetchCachedLocationIfPresent {
						it?.let { location ->
							locationFetchingFallbackJob?.cancel()
							CoroutineScope(Dispatchers.Main).launch {
								onLocationFetchSuccess(location, WIFI)
								isWifiLocationFetched = true
							}
						} ?: kotlin.run {
							Performance.JUMBO.cancelSubTrace(
								EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.WIFI
							)
						}
					}
				}
			}
			Performance.JUMBO.startSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.GPS)
			startFetchingLocationUpdatesFromGps(context)
		}
	}

	private fun startFetchingLocationUpdatesFromGps(context: Context) {
		mLocationSettingsRequest?.let { locationSettingsRequest ->
			mSettingsClient?.checkLocationSettings(locationSettingsRequest)?.addOnSuccessListener(context as Activity) {
				Timber.d("Reached on Success on Request location")
				requestForLocationIfEnabled()
			}?.addOnFailureListener(context) { e ->
				AppErrorEventHelper.trackDeviceLocationFetchedError(Utils.getCurrentPageName().camelToSnakeCase().takeIf { it.isNotBlank() } ?: context.javaClass.simpleName.camelToSnakeCase(), e, GPS.name)
				Performance.JUMBO.cancelSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.GPS)
				val statusCode = (e as ApiException).statusCode
				locationResultCallback?.hideLoader()
				when (statusCode) {
					LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> try {
						// Show the dialog by calling startResolutionForResult(), and check the
						// result in onActivityResult().
						locationSettingsResolutionRetryCount++
						if (locationSettingsResolutionRetryCount > locationConfigs.maxResolutionRetryCount) {
							locationSettingsResolutionRetryCount = 0
							locationResultCallback?.apply {
								failed()
							}
							return@addOnFailureListener
						}
						val rae = e as ResolvableApiException
						rae.startResolutionForResult(
							context, LOCATION_SETTINGS
						)
					} catch (ex: Exception) {
						locationResultCallback?.apply {
							failed()
							AppErrorEventHelper.trackDeviceLocationFetchedError(
								Utils.getCurrentPageName().camelToSnakeCase().takeIf { it.isNotBlank() } ?: context.javaClass.simpleName.camelToSnakeCase(), ex, GPS.name
							)
						}
					}
					LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
						locationResultCallback?.apply {
							failed()
						}
					}
				}
			}
		}
	}

	private fun requestForLocationIfEnabled() {
		locationResultCallback?.showLoader()
		mFusedLocationClient?.lastLocation?.apply {
			addOnSuccessListener {
				lastLocation = it
			}
			addOnFailureListener {
				Timber.e(it)
			}
		}
		context?.get()?.let { context ->
			if (ActivityCompat.checkSelfPermission(
					context, Manifest.permission.ACCESS_FINE_LOCATION
				) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
					context, Manifest.permission.ACCESS_COARSE_LOCATION
				) == PackageManager.PERMISSION_GRANTED
			) {
				locationTimer = System.currentTimeMillis()
				locationFetchingFallbackJob = (context as? LifecycleOwner)?.lifecycleScope?.launch {
					delay(locationConfigs.cancelLocationFetchTimeout)
					lastLocation?.let {
						locationResultCallback?.apply {
							onLocationFetchSuccess(it, LocationFetchType.DEVICE_LAST_LOCATION)
						}
					} ?: kotlin.run {
						locationResultCallback?.apply {
							hideLoader()
							failed()
							AppErrorEventHelper.trackDeviceLocationFetchedError(
								Utils.getCurrentPageName().camelToSnakeCase().takeIf { it.isNotBlank() } ?: context.javaClass.simpleName.camelToSnakeCase(), IllegalStateException("Fetching last location failed"), LocationFetchType.DEVICE_LAST_LOCATION.name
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
		safeLet(
			context?.get(), mLocationRequest, mLocationCallback, Looper.myLooper()
		) { ctx, locationRequest, locationCallback, locationLooper ->
			if (ActivityCompat.checkSelfPermission(
					ctx, Manifest.permission.ACCESS_FINE_LOCATION
				) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
					ctx, Manifest.permission.ACCESS_COARSE_LOCATION
				) == PackageManager.PERMISSION_GRANTED
			) {
				mFusedLocationClient?.requestLocationUpdates(
					locationRequest, locationCallback, locationLooper
				)
			}
		}
	}

	private fun trackDeviceLocationFetched(
		location: Location, locationFetchType: LocationFetchType
	) {
		val properties = hashMapOf<String, Any?>()
		properties[Key.POST_CHANGE_LATITUDE] = location.latitude.toString()
		properties[Key.POST_CHANGE_LONGITUDE] = location.longitude.toString()
		properties[Key.LOCATION_FETCH_ACCURACY] = location.accuracy.toString()
		properties[Key.LOCATION_FETCH_ALTITUDE] = location.altitude.toString()
		properties[Key.LOCATION_UPDATE_TYPE] = locationUpdateType.name
		properties[Key.TYPE] = locationFetchType
		properties["event_name"] = "Device Location Fetched"
		InteractionAnalytics.trackAction(properties)
	}

	private fun onLocationFetchSuccess(
		location: Location, locationFetchType: LocationFetchType = GPS
	) {
		trackDeviceLocationFetched(location, locationFetchType)
		AddressAndLocationHelper.currentDeviceLocation = location
		locationResultCallback?.apply {
			if (shouldReturnFetchedLocation()) {
				hideLoader()
				gotLocation(location)

				trackLocationFetch(location, locationFetchType)

				when (locationFetchType.name) {
					GPS.name -> {
						Performance.JUMBO.stopSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.GPS)
					}
					WIFI.name -> {
						Performance.JUMBO.stopSubTrace(EventName.LOCATION_FETCH_METRICS, AppMetricEventConstants.WIFI)
					}
				}

				Performance.FIREBASE.setAttribute(
					AppLaunch.DEVICE_LOCATION_START_TO_FETCH, AppLaunch.LOCATION_FETCH_TYPE, locationFetchType.name
				)
				PerformanceUtils.putAttributeInAppLaunchTraces(AppLaunch.LOCATION_FETCH_TYPE, locationFetchType.name)
				Performance.FIREBASE.stopTrace(AppLaunch.DEVICE_LOCATION_START_TO_FETCH)
			}
		}
	}

	private fun trackLocationFetch(
		location: Location, locationFetchType: LocationFetchType
	) {
		val attrs = hashMapOf<String, String>()
		attrs[AppMetricEventConstants.LATITUDE] = location.latitude.toString()
		attrs[AppMetricEventConstants.LONGITUDE] = location.longitude.toString()
		attrs[AppMetricEventConstants.ALTITUDE] = location.altitude.toString()
		attrs[AppMetricEventConstants.ACCURACY] = location.accuracy.toString()
		attrs[AppMetricEventConstants.LOCATION_FETCH_UPDATE_TYPE] = locationUpdateType.name
		attrs[AppMetricEventConstants.LOCATION_FETCH_SOURCE] = locationFetchType.name
		attrs.forEach { (key, value) ->
			Performance.JUMBO.setAttribute(EventName.LOCATION_FETCH_METRICS, key, value)
		}
	}

	private fun shouldReturnFetchedLocation(): Boolean {
		return !isWifiLocationFetched && !isFallbackLocationJobCompleted
	}
}
