package com.grofers.customerapp.service.location

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.location.Location
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.LocalityApi
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.map.MapActivity.Companion.TAG
import com.grofers.customerapp.ui.screens.address.map.MapsListener
import com.grofers.customerapp.ui.screens.address.map.models.Polygon
import com.grofers.quickdelivery.network.NetworkConstants
import com.zomato.commons.logging.ZLogger
import com.zomato.commons.network.retrofit.RetrofitHelper
import java.util.*


class GoogleMapsService(deviceLocation: DeviceLocation) : LocationService(deviceLocation) {

    private lateinit var mapView: MapView
    private val LOG_TAG = GoogleMapsService::class.java.simpleName

    private var ignoreLocationChange: Boolean = false
    private var markerHeight = 0F
    private var markerWidth = 0F

    lateinit var mapsListener: MapsListener
    lateinit var googleMap: GoogleMap
    lateinit var startingLocality: String
    lateinit var context: Context
    lateinit var autocompleteSessionToken: String
    lateinit var poiMarker: Bitmap
    private val service = RetrofitHelper.createNormalClientService(
        NetworkConstants.QUICK_DELIVERY_TAG,
        LocalityApi::class.java
    )

    init {
        initAutoCompleteSessionToken()
//        handlerReverseGeocoding = Handler()
//        runnableReverseGeocoding = Runnable {
//            mapsListener.enableRippleAnimation()
//            mapsListener.animateLocationIcon()
//
//            var currentLatLng: LatLng? = null
//            try {
//                currentLatLng = getCameraPositionFromMap(googleMap, 0)?.target
//            } catch (e: Exception) {
//                Log.e(LOG_TAG, e.message, CommonLib.Priority.HIGH)
//            }
//            if (!ignoreLocationChange && mapsListener.shouldFetchPolygons(currentLatLng))
//                currentLatLng?.let {
//                    mapsListener.updateLocationInfoContainer(it)
//                    mapsListener.getMapPolygons(currentLatLng)
//                }
//            else {
//                mapsListener.submitButtonEnable(true)
//                mapsListener.updateSubmitBehaviour(SubmitBehaviour.ENABLE)
//                ignoreLocationChange = false
//            }
//
//        }
    }

    override fun getMapView(context: Context): View {
        mapView = MapView(context)
        val layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        mapView.layoutParams = layoutParams
        return mapView
    }

    override fun clearOverlays() {
        googleMap.clear()
    }

    override fun setUpPolygonOverlay(polygon: Polygon) {
//        googleMap.addPolygon(
//                PolygonOptions()
//                        .addAll(polygon.coordinates)
//                        .fillColor(POLYGON_FILL_COLOUR)
//                        .strokeColor(POLYGON_STROKE_COLOUR.toInt())
//                        .strokeWidth(POLYGON_STROKE_WIDTH)
//        )
    }

    override fun setUpTooltipOverlay(polygon: Polygon, view: View, surfaceView: FrameLayout) {
//        val point = googleMap.projection.toScreenLocation(polygon.centroid)
//        view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
//                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
//        view.x = point.x - CommonLib.convertDpToPixel(MARKER_PADDING, context)
//        view.y = point.y - markerHeight - view.measuredHeight.toFloat()
//        surfaceView.addView(view)
    }

    override fun setUpMarkerOverlay(polygon: Polygon) {
//        googleMap.addMarker(
//                MarkerOptions()
//                        .position(polygon.centroid)
//                        .icon(BitmapDescriptorFactory.fromBitmap(poiMarker))
//        )
    }

    override suspend fun getSuggestionsForString(
        searchQuery: String,
        latitude: String,
        longitude: String,
        placesClient: PlacesClient?
    ): List<GooglePlacesLocationObject> {

        val token = AutocompleteSessionToken.newInstance()
        // Create a RectangularBounds object.
        val bounds = RectangularBounds.newInstance(
            LatLng(-33.880490, 151.184363),
            LatLng(-33.858754, 151.229596)
        )
        // Use the builder to create a FindAutocompletePredictionsRequest.
        val request =
            FindAutocompletePredictionsRequest.builder()
                // Call either setLocationBias() OR setLocationRestriction().
                //.setLocationRestriction(bounds)
                .setCountries("IN")
                .setSessionToken(token)
                .setQuery(searchQuery)
                .build()
        placesClient?.run {
            findAutocompletePredictions(request)
                .addOnSuccessListener { response: FindAutocompletePredictionsResponse ->
                    for (prediction in response.autocompletePredictions) {

                    }
                }.addOnFailureListener { exception: Exception? ->
                    if (exception is ApiException) {
                        ZLogger.eLog(TAG, "Place not found: " + exception.statusCode)
                    }
                }
        }
        if (TextUtils.isEmpty(autocompleteSessionToken)) {
            initAutoCompleteSessionToken()
        }
        val placesAutoCompleteResponse = service.loadPlacesAutoComplete(
            searchQuery,
            CommonLib.API_KEY,
            "$latitude,$longitude",
            autocompleteSessionToken
        )

        if (placesAutoCompleteResponse.predictions.isNullOrEmpty() && placesAutoCompleteResponse.errorMessage?.isNotEmpty() == true) {
            Log.e(
                TAG,
                "${placesAutoCompleteResponse.status} ${placesAutoCompleteResponse.errorMessage}",
                CommonLib.Priority.HIGH
            )
        }

        return placesAutoCompleteResponse.predictions
    }

    private fun initAutoCompleteSessionToken() {
        autocompleteSessionToken = UUID.randomUUID().toString()
    }

    override fun resetAutoCompleteSessionToken() {
        autocompleteSessionToken = ""
    }

    override fun initializeMap(
        mapState: Bundle?,
        address: Address,
        mapsListener: MapsListener,
        startingLocality: String,
        isFromEditAddress: Boolean,
        context: Context
    ) {
        mapView.onCreate(mapState)
        this.mapsListener = mapsListener
        this.startingLocality = startingLocality
        this.context = context
        mapView.getMapAsync(getOnMapReadyCallback(address))
        markerHeight = CommonLib.convertDpToPixel(MARKER_HEIGHT, context)
        markerWidth = CommonLib.convertDpToPixel(MARKER_WIDTH, context)
//        val bitmapDrawable: BitmapDrawable = UIUtils.getDrawable(context, R.drawable.poi) as BitmapDrawable
//        poiMarker = Bitmap.createScaledBitmap(bitmapDrawable.bitmap, markerWidth.toInt(), markerHeight.toInt(), false)
    }

    override fun clearSuggestionResultCallback() {

    }

    private fun getOnMapReadyCallback(address: Address): OnMapReadyCallback {
        return OnMapReadyCallback { googleMap ->
            this.googleMap = googleMap
            afterMapReady(address)
        }
    }

    @SuppressLint("MissingPermission")
    private fun afterMapReady(address: Address) {
//        if (isAddressEquator(location.latitude, location.longitude)) {
//            location.apply {
//                latitude = PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toString().toDouble();
//                lon = PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toString().toDouble();
//            }
//        }
        mapsListener.afterMapReady()
        setMapStartingLocation(0, address)

        if (mapsListener.hasLocationPermission() && mapsListener.isProviderEnabled()) {
            googleMap.isMyLocationEnabled = true
            googleMap.uiSettings.isMyLocationButtonEnabled = false
            googleMap.uiSettings.isRotateGesturesEnabled = false
        }

//        googleMap.setOnCameraMoveStartedListener {
//            mapsListener.disableRippleAnimation()
//            mapsListener.submitButtonEnable(false)
//            mapsListener.updateSubmitBehaviour(SubmitBehaviour.DISABLE)
//            mapsListener.updatePinMarker(PinDrawableType.PIN, null)
//            mapsListener.setTooltipVisibility(false)
//        }

        googleMap.setOnCameraIdleListener { onNewPinLocation() }
    }

    private fun setMapStartingLocation(recursionCount: Int, address: Address) {
//        if (recursionCount >= RECURSION_MAX_COUNT) {
//            mapsListener.showToast(R.string.unable_to_fetch_location)
//            return
//        }
//        if (!isAddressEquator(address.lat, address.lon)) {
//            try {
//                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(address.lat, address.lon), DEFAULT_ZOOM_LEVEL.toFloat()))
//                //Update address object with Latlng from map for correct comparison later
//                val latLng = getCameraPositionFromMap(googleMap, 0)?.target
//                if (latLng != null) {
//                    address.lat = latLng.latitude
//                    address.lon = latLng.longitude
//                }
//            } catch (e: Exception) {
//                Log.e(LOG_TAG, e.message, CommonLib.Priority.HIGH)
//                Handler().postDelayed({ setMapStartingLocation(recursionCount + 1, address) }, RECURSION_RETRY_INTERVAL.toLong())
//            }
//        }
    }

    override fun updateMyLocationOverlayVisibility(visible: Boolean) {}

    @SuppressLint("MissingPermission")
    override fun showCurrentLocationIcon() {
        if (mapsListener.hasLocationPermission() && mapsListener.isProviderEnabled()) {
            googleMap.isMyLocationEnabled = true
        }
    }

    private fun getCameraPositionFromMap(
        googleMap: GoogleMap,
        recursionCount: Int
    ): CameraPosition? {
//        if (recursionCount >= RECURSION_MAX_COUNT) {
//            mapsListener.showToast(R.string.unable_to_fetch_location)
//            return null
//        }
//        if (googleMap.cameraPosition == null) {
//            Handler().postDelayed({
//                Log.e(LOG_TAG, "CameraPosition is null. Recursively calling self", CommonLib.Priority.HIGH)
//                getCameraPositionFromMap(googleMap, recursionCount + 1)
//            }, RECURSION_RETRY_INTERVAL.toLong())
//        }
//        return googleMap.cameraPosition
        return null
    }

    private fun onNewPinLocation() {
        mapsListener.setTooltipVisibility(true)
        var currentLatLng: LatLng? = getCameraPositionFromMap(googleMap, 0)?.target
        if (currentLatLng != null && !isAddressEquator(
                currentLatLng.latitude,
                currentLatLng.longitude
            )
        ) {
            handlerReverseGeocoding.removeCallbacks(runnableReverseGeocoding)
            handlerReverseGeocoding.postDelayed(runnableReverseGeocoding, NEW_LOCATION_FETCH_DELAY)
        }
//        BrowsingFlowAnalytics.trackPinShift(currentLatLng?.latitude, currentLatLng?.longitude)
    }

    override fun goToGpsLocation(currentLocation: Location) {
        goToGpsLocation(currentLocation.latitude, currentLocation.longitude)
    }

    override fun goToGpsLocation(latitude: Double, longitude: Double) {
        mapsListener.gpsLocationAnimation()
        if (::googleMap.isInitialized) {
            googleMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(latitude, longitude),
                    DEFAULT_ZOOM_LEVEL.toFloat()
                )
            )
        }
    }

    override fun onStart() {
        mapView.onStart()
    }

    override fun onStop() {
        mapView.onStop()
    }

    override fun onResume() {
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        poiMarker.recycle()
        mapView.onDestroy()
    }

    override fun onLowMemory() {
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(mapState: Bundle?) {
        mapView.onSaveInstanceState(mapState)
    }

    override fun getLatLng(): LatLng? {
        return getCameraPositionFromMap(googleMap, 0)?.target
    }

}