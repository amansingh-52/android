package com.grofers.customerapp.service.location

import android.content.Context
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.map.MapsListener
import com.grofers.customerapp.ui.screens.address.map.models.Polygon

class MapMyIndiaService(
    deviceLocation: DeviceLocation
) : LocationService(deviceLocation) {

//    private val LOG_TAG = MapmyIndiaService::class.java.simpleName
    private var ignoreLocationChange: Boolean = false
        set(value) {
            field = value
        }
    private var currentLatLng: LatLng? = null
    private var currentDeviceLocation: Location? = null

    lateinit var mapsListener: MapsListener
    lateinit var startingLocality: String
    private var isFromEditAddress: Boolean = false
//    lateinit var mapmyIndiaMapView: MapmyIndiaMapView
//    private lateinit var mLocationOverlay: UserLocationOverlay


    init {
        initialiseMaps()
//        runnableReverseGeocoding = Runnable {
//            try {
//                getCameraPositionFromMap(AsyncTaskCallback { resultObject ->
//                    val cameraPosition = resultObject as? CameraPosition
//                    if (cameraPosition != null) {
//                        if (ignoreLocationChange) {
//                            ignoreLocationChange = false
//                        } else {
//                            mapsListener.updateLocationInfoContainer(cameraPosition.target)
//                        }
//                    }
//                })
//            } catch (e: Exception) {
//                logException(e, "MapmyIndiaMapView.MapScrollListener failure")
//            }
//        }
    }

    private fun initialiseMaps() {
//        val accountManager: MapmyIndiaAccountManager = MapmyIndiaAccountManager.getInstance()
//        accountManager.restAPIKey = BuildConfig.MMI_REST_API_KEY
//        accountManager.mapSDKKey = BuildConfig.MMI_MAPS_SDK_KEY
//        accountManager.atlasGrantType = "client_credentials"
//        accountManager.atlasClientId = BuildConfig.MMI_CLIENT_ID
//        accountManager.atlasClientSecret = BuildConfig.MMI_CLIENT_SECRET
    }

    override fun initializeMap(
        mapState: Bundle?,
        address: Address,
        mapsListener: MapsListener,
        startingLocality: String,
        isFromEditAddress: Boolean,
        context: Context
    ) {

        this.mapsListener = mapsListener
        this.startingLocality = startingLocality
        this.isFromEditAddress = isFromEditAddress
        this.currentDeviceLocation = null
//        mLocationOverlay =
//            UserLocationOverlay(MMIGpsLocationProvider(context), mapmyIndiaMapView.mapView)
//        setInitialLocationOnMap(address, context);
    }

    override fun clearSuggestionResultCallback() {
        runnableSearchSuggestion?.let { handlerSearchSuggestion.removeCallbacks(it) }
    }

    private fun setInitialLocationOnMap(address: Address, context: Context) {
//        this.mapsListener.afterMapReady()
//        mLocationOverlay.enableMyLocation()
//        mapmyIndiaMapView.mapView.overlays.add(mLocationOverlay)
//        mapmyIndiaMapView.mapView.isTilesScaledToDpi = true
//        mapmyIndiaMapView.mapView.invalidate()
//
//        if (isAddressEquator(address.lat, address.lon)) {
//            address.apply {
//                lat = PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toString().toDouble()
//                lon = PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toString().toDouble()
//            }
//        }
//        mapmyIndiaMapView.post(Runnable {
//            setMapStartingLocation(0, address, context)
//        })
    }

    override fun setUpPolygonOverlay(polygon: Polygon) {
        // not implemented
    }

    override fun setUpMarkerOverlay(polygon: Polygon) {
        // not implemented
    }

    override fun clearOverlays() {
        // not implemented
    }

    override fun setUpTooltipOverlay(polygon: Polygon, view: View, surfaceView: FrameLayout) {
        // not implemented
    }

    override fun getMapView(context: Context): View {
//        mapmyIndiaMapView = MapmyIndiaMapView(context)
//
//        val layoutParams = FrameLayout.LayoutParams(
//            FrameLayout.LayoutParams.MATCH_PARENT,
//            FrameLayout.LayoutParams.MATCH_PARENT
//        )
//
//        mapmyIndiaMapView.layoutParams = layoutParams
//        return mapmyIndiaMapView
        return View(context)
    }

    override suspend fun getSuggestionsForString(
        searchQuery: String,
        latitude: String,
        longitude: String,
        placesClient: PlacesClient?
    ): List<GooglePlacesLocationObject> {
//        runnableSearchSuggestion?.let { handlerSearchSuggestion.removeCallbacks(it) }
//
//        val autoSuggestApi = "MapmyIndiaAutoSuggest"
//        val textSearchApi = "MapmyIndiaTextSearch"
//        val searchQueryLength = searchQuery.length
//        val autoSearchLimit = 45
//
//        fun throwException(t: Throwable?, apiName: String) {
////            logException(t, "$apiName failure")
//        }
//
//        fun apiResponse(response: Response<AutoSuggestAtlasResponse>?) {
//            response?.body()?.suggestedLocations?.let {
//                val locationObjects = ArrayList<GooglePlacesLocationObject>(it.size)
//                val types = java.util.ArrayList<String>()
//                for (eLocation in it) {
//                    types.add(eLocation.type)
//                }
//                for (eLocation in it) {
//                    val location = GooglePlacesLocationObject(
//                        types = types
//                    )
//                    location.locationType = eLocation.type
//                    location.searchQuery = searchQuery
//                    location.name = eLocation.placeName + ", " + eLocation.placeAddress
//                    location.lat = eLocation.latitude
//                    location.lon = eLocation.longitude
//                    location.matchedStringIndex = location.name?.toLowerCase()?.indexOf(searchQuery.toLowerCase())
//                    location.matchedStringLength = searchQuery.length
//                    locationObjects.add(location)
//                }
//            }
//        }
//
//        runnableSearchSuggestion = Runnable {
//            /*The maximum length of valid input query in AutoSuggest API is 45*/
//
//            if (searchQueryLength <= autoSearchLimit) {
//                MapmyIndiaAutoSuggest.builder()
//                    .setLocation(latitude.toDouble(), longitude.toDouble())
//                    .query(searchQuery)
//                    .build()
//                    .enqueueCall(object : Callback<AutoSuggestAtlasResponse> {
//                        override fun onFailure(
//                            call: Call<AutoSuggestAtlasResponse>?,
//                            t: Throwable?
//                        ) {
//                            throwException(t, autoSuggestApi)
//                        }
//
//                        override fun onResponse(
//                            call: Call<AutoSuggestAtlasResponse>?,
//                            response: Response<AutoSuggestAtlasResponse>?
//                        ) {
//                            apiResponse(response)
//                        }
//                    })
//            } else {
//                MapmyIndiaTextSearch.builder()
//                    .setLocation(latitude.toDouble(), longitude.toDouble())
//                    .query(searchQuery)
//                    .build()
//                    .enqueueCall(object : Callback<AutoSuggestAtlasResponse> {
//                        override fun onFailure(
//                            call: Call<AutoSuggestAtlasResponse>?,
//                            t: Throwable?
//                        ) {
//                            throwException(t, textSearchApi)
//                        }
//
//                        override fun onResponse(
//                            call: Call<AutoSuggestAtlasResponse>?,
//                            response: Response<AutoSuggestAtlasResponse>?
//                        ) {
//                            apiResponse(response)
//                        }
//                    })
//            }
//        }.apply {
//            handlerSearchSuggestion.postDelayed(this, NEW_AUTO_SUGGESTION_FETCH_DELAY)
//        }
        return emptyList()
    }

    override fun goToGpsLocation(currentLocation: Location) {
        goToGpsLocation(currentLocation.latitude, currentLocation.longitude)
    }

    override fun goToGpsLocation(latitude: Double, longitude: Double) {
        mapsListener.gpsLocationAnimation()
        moveToLocation(latitude, longitude, true)
    }

    override fun updateMyLocationOverlayVisibility(visible: Boolean) {
//        if (visible && !mLocationOverlay.isMyLocationEnabled) {
//            mLocationOverlay.enableMyLocation()
//        } else if (!visible && mLocationOverlay.isMyLocationEnabled) {
//            mLocationOverlay.disableMyLocation()
//        }
    }

    override fun showCurrentLocationIcon() {
//        mLocationOverlay.enableMyLocation()
    }

    private fun moveToLocation(lat: Double, lon: Double, animateChange: Boolean) {
//        mapmyIndiaMapView.mapView?.let {
//            it.setZoom(DEFAULT_ZOOM_LEVEL)
//            if (animateChange) {
//                it.animateTo(GeoPoint(lat, lon))
//            } else {
//                it.setCenter(GeoPoint(lat, lon))
//            }
//        }
    }

//    private fun getCameraPositionFromMap(asyncTaskCallback: AsyncTaskCallback) {
//        val callbackWeakReference = WeakReference(asyncTaskCallback)
//        getCameraPositionFromMap(callbackWeakReference, 0)
//    }
//
//    private fun getCameraPositionFromMap(
//        callbackWeakReference: WeakReference<AsyncTaskCallback>,
//        recursionCount: Int
//    ) {
//        if (recursionCount >= RECURSION_MAX_COUNT) {
//            mapsListener.showToast(R.string.unable_to_fetch_location)
//            if (CommonLib.isReferenceLive(callbackWeakReference))
//                callbackWeakReference.get()?.onTaskCompleted(null)
//        }
//
//        mapmyIndiaMapView.mapView?.let {
//            if (it.mapCenter == null) {
//                Handler().postDelayed({
//                    getCameraPositionFromMap(callbackWeakReference, recursionCount + 1)
//                }, RECURSION_RETRY_INTERVAL.toLong())
//            } else {
//                val latLng = LatLng(it.mapCenter.latitude, it.mapCenter.longitude)
//                currentLatLng = latLng
//                val cameraPosition = CameraPosition(latLng, 0f, 0f, 0f)
//                callbackWeakReference.get()?.onTaskCompleted(cameraPosition)
//            }
//        }
//    }

//    private fun setMapStartingLocation(recursionCount: Int, address: Address, context: Context) {
//        if (recursionCount >= RECURSION_MAX_COUNT) {
//            mapsListener.showToast(R.string.unable_to_fetch_location)
//            return
//        }
//
//        if (!isAddressEquator(address.lat, address.lon)) {
//            try {
//                updateCameraOnMapForInit(address.lat, address.lon, address)
//            } catch (e: Exception) {
//                Log.e(LOG_TAG, e.message, CommonLib.Priority.HIGH)
//                Handler().postDelayed({
//                    setMapStartingLocation(
//                        recursionCount + 1,
//                        address,
//                        context
//                    )
//                }, RECURSION_RETRY_INTERVAL.toLong())
//            }
//        }
//    }

//    private fun updateCameraOnMapForInit(
//            latitude: Double,
//            longitude: Double,
//            address: Address
//    ) {
//        address.lat = latitude
//        address.lon = longitude
//        moveToLocation(address.lat, address.lon, false)
//        getCameraPositionFromMap(AsyncTaskCallback { resultObject ->
//            val cameraPosition = resultObject as? CameraPosition
//            cameraPosition?.let {
//                mapsListener.updateLocationInfoContainer(cameraPosition.target)
//            }
//        })
//        addPositionChangeListener()
//    }

//    private fun addPositionChangeListener() {
//        mapmyIndiaMapView.setMapScrollListener(object : MapmyIndiaMapView.MapScrollListener {
//
//            override fun onScrollEnd() {
//                getCameraPositionFromMap(AsyncTaskCallback { resultObject ->
//                    val cameraPosition = resultObject as? CameraPosition
//                    cameraPosition?.let {
//                        val latitude = it.target.latitude
//                        val longitude = it.target.longitude
//                        if (currentLatLng != null && !isAddressEquator(latitude, longitude)) {
//                            mapsListener.onNewPinLocation(
//                                latitude,
//                                longitude,
//                                currentDeviceLocation?.latitude,
//                                currentDeviceLocation?.longitude
//                            )
//                            handlerReverseGeocoding.removeCallbacks(runnableReverseGeocoding)
//                            handlerReverseGeocoding.postDelayed(
//                                runnableReverseGeocoding,
//                                NEW_LOCATION_FETCH_DELAY
//                            )
//                        }
//                    }
//                })
//            }
//
//            override fun onScrollStart() {
//                mapsListener.onScrollStart()
//            }
//        })
//    }

    private fun logException(t: Throwable?, exceptionName: String) {
//        if (t != null)
//            Log.e(LOG_TAG, "$exceptionName ${t.message}", CommonLib.Priority.HIGH)
//        else
//            Log.e(LOG_TAG, "$exceptionName Throwable is null", CommonLib.Priority.HIGH)
    }

    override fun getLatLng(): LatLng? {
        return currentLatLng
    }

    override fun onStart() {
    }

    override fun onStop() {
    }

    override fun onResume() {
    }

    override fun onPause() {
    }

    override fun onLowMemory() {
    }

    override fun onSaveInstanceState(mapState: Bundle?) {
    }

}