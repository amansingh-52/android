package com.grofers.customerapp.service.location

import android.content.Context
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.common.location.DeviceLocation
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.map.MapsListener
import com.blinkit.blinkitCommonsCode.common.address.map.models.Polygon

abstract class LocationService(val deviceLocation: DeviceLocation) {

    protected val RECURSION_RETRY_INTERVAL = 50
    protected val RECURSION_MAX_COUNT = 3
    protected val NEW_LOCATION_FETCH_DELAY: Long = 600
    protected val NEW_POLYGON_FETCH_DELAY: Long = 600
    protected val NEW_AUTO_SUGGESTION_FETCH_DELAY: Long = 600
    protected val DEFAULT_ZOOM_LEVEL = 18
    protected val POLYGON_FILL_COLOUR = 0x1A1991FF
    protected val POLYGON_STROKE_COLOUR = 0xFF1991FF
    protected val POLYGON_STROKE_WIDTH = 2F
    protected val MARKER_HEIGHT = 12F
    protected val MARKER_WIDTH = 12F
    protected val MARKER_PADDING = 11F


    protected var handlerReverseGeocoding: Handler = Handler()
    protected lateinit var runnableReverseGeocoding: Runnable
    protected var handlerSearchSuggestion: Handler = Handler()
    protected var runnableSearchSuggestion: Runnable? = null

    abstract fun initializeMap(mapState: Bundle?,
                               address: Address,
                               mapsListener: MapsListener,
                               startingLocality: String,
                               isFromEditAddress: Boolean = false,
                               context: Context
    )

    abstract fun clearSuggestionResultCallback()

    abstract suspend fun getSuggestionsForString(
        searchQuery: String,
        latitude: String,
        longitude: String,
        placesClient: PlacesClient? = null,
        onSuccessListener: OnSuccessListener<FindAutocompletePredictionsResponse>
    )

    abstract fun getLatLng(): LatLng?

    abstract fun getMapView(context: Context): View

    abstract fun goToGpsLocation(currentLocation: Location)

    abstract fun goToGpsLocation(latitude: Double, longitude: Double)

    abstract fun updateMyLocationOverlayVisibility(visible: Boolean)

    abstract fun showCurrentLocationIcon()

    abstract fun setUpPolygonOverlay(polygon: Polygon)

    abstract fun setUpMarkerOverlay(polygon: Polygon)

    abstract fun setUpTooltipOverlay(polygon: Polygon, view: View, surfaceView: FrameLayout)

    abstract fun clearOverlays()

    abstract fun onStart()

    abstract fun onStop()

    abstract fun onResume()

    abstract fun onPause()

    open fun onDestroy() {
        deviceLocation.stopDeviceLocationUpdates()
    }

    abstract fun onLowMemory()

    abstract fun onSaveInstanceState(mapState: Bundle?)

    enum class SubmitBehaviour {
        ENABLE,
        SHOW_WARNING,
        DISABLE
    }

    protected fun isAddressEquator(latitude: Double, longitude: Double): Boolean {
        return Math.floor(latitude) == 0.0 && Math.floor(longitude) == 0.0
    }

    open fun resetAutoCompleteSessionToken() {}
}
