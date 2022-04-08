package com.grofers.customerapp.ui.screens.address.map

import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.helpers.LocationHelper.isAddressEquator
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.MapFragmentBinding
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.toLocationDetailsModel
import com.grofers.customerapp.utils.toUserAddressModel
import com.grofers.quickdelivery.base.init.AddressSelectionType
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.mindorks.framework.mvvm.ViewModelProviderFactory

class MapFragment: BaseToolbarFragment<MapFragmentBinding>() {
    private var _mapEntrySource: MapEntrySource? = null
    private val RECURSION_MAX_COUNT = 3
    private val KEY_MAP_SAVED_STATE = "map_state"
    private val RECURSION_RETRY_INTERVAL = 50
    private val DEFAULT_ZOOM_LEVEL = 18
    private val PIN_TRANSLATION_Y_AMOUNT = 20
    private var _mapVM : MapVM? = null
    private var _curAddress: Address? = null
    private var _isFirstMapOpen = false
    private lateinit var _mapView: MapView
    private lateinit var _googleMap: GoogleMap
    private lateinit var decelerateInterpolator: DecelerateInterpolator
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> MapFragmentBinding
        get() = MapFragmentBinding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupViewModel()
        unpackArguments(arguments)
        setupMapView(savedInstanceState)
        decelerateInterpolator = DecelerateInterpolator(1.5f)
    }

    private fun unpackArguments(arg: Bundle?) {
        _mapEntrySource = arg?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE) as? MapEntrySource
        _curAddress = arg?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address
    }

    private fun setupMapView(bundle: Bundle?) {
        _mapView = MapView(context)
        val layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT)
        _mapView.layoutParams = layoutParams
        _mapView.onCreate(getGoogleMapBundle(bundle))
        _mapView.getMapAsync(getOnMapReadyCallback())
    }

    private fun getOnMapReadyCallback(): OnMapReadyCallback {
        return OnMapReadyCallback { googleMap ->
            _googleMap = googleMap
            afterMapReady()
        }
    }

    private fun afterMapReady() {
        setMapStartingLocation(0)
        _googleMap.uiSettings.isRotateGesturesEnabled = false
        _googleMap.uiSettings.isMyLocationButtonEnabled = false
        _googleMap.mapType = GoogleMap.MAP_TYPE_NORMAL
        _googleMap.setOnCameraMoveStartedListener {
            binding.promptShimmer.visibleGoneIf(true)
            binding.serviceableView.visibleGoneIf(false)
            binding.nsaLayout.nonServiceableView.visibleGoneIf(false)
        }
        _googleMap.setOnCameraIdleListener { onNewPinLocation() }
    }

    private fun onMapLocationChange(newBundle: Bundle?) {
        unpackArguments(newBundle)
        setMapStartingLocation(0)
    }

    private fun getCameraPositionFromMap(recursionCount: Int): CameraPosition? {
        if (recursionCount >= RECURSION_MAX_COUNT) {
            context?.showGrofersToast("unable to fetch device location")
            return null
        }
        if (_googleMap.cameraPosition == null) {
            Handler().postDelayed({
                getCameraPositionFromMap(recursionCount + 1)
            }, RECURSION_RETRY_INTERVAL.toLong())
        }
        return _googleMap.cameraPosition
    }

    private fun onNewPinLocation() {
//      todo: launch this to remove api call on map open
//       when (_isFirstMapOpen) {
//           true -> {
//               animateMapPinDown()
//               val currentLatLng: LatLng? = getCameraPositionFromMap(0)?.target
//               if (currentLatLng != null && !isAddressEquator(currentLatLng.latitude, currentLatLng.longitude)) {
//                   _mapVM?.getLocationInfo(currentLatLng)
//               }
//           }
//           false -> {
//               updateLocalityView("Vipul Tech Square", PreferencesManager.get(CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST, ""))
//               _isFirstMapOpen = true
//           }
//       }
        animateMapPinDown()
        val currentLatLng: LatLng? = getCameraPositionFromMap(0)?.target
        if (currentLatLng != null && !isAddressEquator(currentLatLng.latitude, currentLatLng.longitude)) {
            _mapVM?.getLocationInfo(currentLatLng)
        }
    }

    private fun setMapStartingLocation(recursionCount: Int) {
        val startingLocation = getStartingLocation()
        if (recursionCount >= RECURSION_MAX_COUNT) {
            context?.showGrofersToast("Something bad happened please retry")
            return
        }
        try {
            _googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startingLocation, DEFAULT_ZOOM_LEVEL.toFloat()))
        } catch (e: Exception) {
            Handler().postDelayed({ setMapStartingLocation(recursionCount + 1) }, RECURSION_RETRY_INTERVAL.toLong())
        }
    }

    private fun getStartingLocation(): LatLng {
       return _curAddress?.let {
           LatLng(it.lat, it.lon)
       } ?: LocationHelper.defaultLocation
    }

    override fun setup() {
        setToolbarTitle()
        binding.mapView.addView(_mapView)
        setObservers()
        setClickListeners()
        setupViews()
    }

    private fun setToolbarTitle() {
        arguments?.getString(CommonLib.BundleConstants.MAP_TITLE)?.let { setScreenTitle(it) }
    }

    private fun setupViews() {
        when (_mapEntrySource) {
            MapEntrySource.ADD_ADDRESS, MapEntrySource.EDIT_ADDRESS -> {
                binding.enterAddress.text = "Enter Address Details"
            } else -> {
                binding.enterAddress.text = "Confirm Location"
            }
        }
    }

    private fun animateMapPinUp() {
        binding.pinMessageLayout.animate().translationY(-CommonLib.convertDpToPixel(PIN_TRANSLATION_Y_AMOUNT.toFloat(), context)).setDuration(500).setInterpolator(decelerateInterpolator).start()
    }

    private fun animateMapPinDown() {
        binding.pinMessageLayout.animate().translationY(0f).setDuration(500).setInterpolator(decelerateInterpolator).start()
    }

    private fun setClickListeners() {
        binding.enterAddress.setOnClickListener {
            when (_mapEntrySource) {
                MapEntrySource.ADD_ADDRESS, MapEntrySource.EDIT_ADDRESS -> {
                    openAddEditAddressBottomSheet()
                }
                else -> {
                    AddressUtils.sendAddressToQuickGrocery(_curAddress)
                    _curAddress?.let {
                        LocationHelper.onLocationChanged(
                            LocationAndAddress(
                                location = it.toLocationDetailsModel(),
                                address = it.toUserAddressModel()
                            )
                        )
                    }
                    onAddressSelectionCompleted()
                }
            }
        }
        binding.useMyLocation.setOnClickListener {
            goToCurrentLocation()
        }

        binding.mapLocalityView.changeCta.setOnClickListener {
            goToSearchActivity()
        }

        binding.nsaLayout.useGps.setOnClickListener {
            goToCurrentLocation()
        }

        binding.nsaLayout.setLocationManually.setOnClickListener {
            goToSearchActivity()
        }
    }

    private fun onAddressSelectionCompleted() {
        (activity as? AppCompatActivity)?.setResult(SearchAddressActivity.FINISH)
        (activity as? AppCompatActivity)?.finish()
    }

    private fun goToCurrentLocation() {
        animateMapPinUp()
        (activity as? MapActivity)?.detectLocation(
            object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    location?.let {
                        animateMapPinUp()
                        if (::_googleMap.isInitialized) {
                            _googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), DEFAULT_ZOOM_LEVEL.toFloat()))
                        }
                    }
                }
                override fun showLoader() {
                    binding.promptShimmer.visibleGoneIf(true)
                    binding.serviceableView.visibleGoneIf(false)
                    binding.nsaLayout.nonServiceableView.visibleGoneIf(false)
                }
                override fun hideLoader() {
                    binding.promptShimmer.visibleGoneIf(false)
                }
                override fun failed() {}
            },
            DeviceLocation.LocationUpdateType.ONE_SHOT
        )
    }

    private fun goToSearchActivity() {
        activity?.let {
            SearchAddressActivity.startActivity(
                it,
                AddressUtils.getSearchActivityConfig(
                    AddressSelectionType.SOURCE_MAP,
                    SearchAddressScreenSource.BASE_APP_MAP
                )
            )
        }
    }

    private fun openAddEditAddressBottomSheet() {
        val dialogFragment = AddEditAddressBottomSheet()
        val bundle = Bundle()
        bundle.putSerializable(CommonLib.BundleConstants.ADDRESS, _curAddress)
        bundle.putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, _mapEntrySource)
        dialogFragment.arguments = bundle
        dialogFragment.show(childFragmentManager,"map")
    }

    private fun setObservers() {
        _mapVM?.locationInfoLd?.observe(viewLifecycleOwner){
            updateLocalityView(it.displayAddress.title, it.displayAddress.description, it.isServiceable)
            updateCurrentAddress(it)
        }

        _mapVM?.mapLocationChange?.observe(viewLifecycleOwner) {
            onMapLocationChange(it)
        }
    }

    private fun updateCurrentAddress(locationInfo: ApiLocationInfoResponse) {
        _curAddress?.apply {
            lat = locationInfo.coordinate.lat
            lon = locationInfo.coordinate.lon
            city = locationInfo.displayAddress.title
            landmark = locationInfo.displayAddress.addressLine
        } ?: run {
            _curAddress = Address(
                lat = locationInfo.coordinate.lat,
                lon = locationInfo.coordinate.lon,
                city = locationInfo.displayAddress.title,
                landmark = locationInfo.displayAddress.addressLine
            )
        }

        if(_mapEntrySource == MapEntrySource.SEARCH_SUGGESTION) {
            _mapVM?.storeSuggestedAddress(_curAddress)
        }
    }

    private fun updateLocalityView(title: String, subTitle: String, isServiceable: Boolean) {
        binding.promptShimmer.visibleGoneIf(false)
        when (isServiceable) {
            true -> binding.serviceableView.visibleGoneIf(true)
            false -> binding.nsaLayout.nonServiceableView.visibleGoneIf(true)
        }
        binding.mapLocalityView.title.text = title
        binding.mapLocalityView.subTitle.text = subTitle
    }

    private fun getGoogleMapBundle(bundle: Bundle?): Bundle? {
        return bundle?.getBundle(KEY_MAP_SAVED_STATE)
    }

    private fun setupViewModel() {
        activity?.let {
            _mapVM = ViewModelProvider(it, ViewModelProviderFactory(MapVM::class.java) {
                MapVM(LocationRepo())
            }).get(MapVM::class.java)
        }
    }

    override fun onStart() {
        super.onStart()
        _mapView.onStart()
    }

    override fun onStop() {
        super.onStop()
        _mapView.onStop()
    }

    override fun onResume() {
        super.onResume()
        _mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        _mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        _mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        _mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val mapState = Bundle()
        outState.putBundle(KEY_MAP_SAVED_STATE, mapState)
        _mapView.onSaveInstanceState(outState)
    }

    override fun getInitialScreenTitle(): String = ""
}