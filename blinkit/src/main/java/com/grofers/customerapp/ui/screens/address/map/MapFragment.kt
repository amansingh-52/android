package com.grofers.customerapp.ui.screens.address.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.util.Supplier
import androidx.core.view.doOnLayout
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsCode.common.address.common.models.DisplayAddressModel
import com.blinkit.blinkitCommonsCode.common.address.map.models.Polygon
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.models.geocode.Coordinate
import com.blinkit.blinkitCommonsKit.base.gms.setHeight
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.MicData
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.QdSearchBar
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.QdSearchBarData
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper.getDistanceFromLocationInMetres
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper.getDistanceFromLocationText
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolygonOptions
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.helpers.LocationHelper.isAddressEquator
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.common.toLatLng
import com.grofers.customerapp.databinding.MapFragmentBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.models.DisplayHeuristicsModel
import com.grofers.customerapp.ui.screens.address.saveaddress.SaveAddressFragment
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setRoundedShape
import com.zomato.ui.atomiclib.utils.setTextData
import payments.zomato.setVisibility

class MapFragment: BaseToolbarFragment<MapFragmentBinding>() { enum class MapClickSource { USE_MY_LOCATION,
	CONFIRM_LOCATION,
	ENTER_ADDRESS_DETAILS,
	SEARCH_BAR
}

	companion object {

		private const val RECURSION_MAX_COUNT = 3
		private const val KEY_MAP_SAVED_STATE = "map_state"
		private const val RECURSION_RETRY_INTERVAL = 50
		private const val FINAL_ZOOM_LEVEL = 18
		private const val PIN_TRANSLATION_Y_AMOUNT = 20
		private const val MARKER_PADDING = 11F
		private const val POLYGON_FILL_COLOUR = 0x1A1991FF
		private const val POLYGON_STROKE_COLOUR = 0xFF1991FF
		private const val POLYGON_STROKE_WIDTH = 2F
		private const val EDIT_ADDRESS_WARNING_THRESHOLD = 100
		private const val PIN_DISTANCE_VISIBILITY_THRESHOLD = 20
		private const val VALID = "VALID"
		private const val INVALID = "INVALID"
	}

	// _curAddress variable refers to current state of address when map is opened
	// this variable is very sensitive and should not be mutated irresponsibly
	private var _curAddress: Address? = null
	private var _isFirstMapOpen = false
	private var _markerHeight = 0
	private var _currentPolygon: Polygon? = null
	private var _googleMap: GoogleMap? = null
	private var _mapEntrySource: MapEntrySource? = null
	private var _initialPinDropLocation: LatLng? = null
	private val mapUtil = MapUtil()
	private var displayHeuristicsModel = DisplayHeuristicsModel("", "")
	private var deviceLocation: Location? = null
	private lateinit var decelerateInterpolator: DecelerateInterpolator
	private lateinit var poiMarker: BitmapDescriptor
	private lateinit var tooltipLayerView: FrameLayout
	private lateinit var _mapView: MapView
	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> MapFragmentBinding
		get() = MapFragmentBinding::inflate

	private val viewModel: SaveAddressViewModel by lazy {
		val supplier: Supplier<SaveAddressViewModel> = Supplier<SaveAddressViewModel> {
			SaveAddressViewModel(repo = LocationRepo(), snippetInteractionProvider = BlinkitSnippetInteractionProvider(
				BlinkitInteractionSources.CONFIRM_LOCATION
			).apply {
				activity?.let { initActivity(it) }
			})
		}
		ViewModelProvider(
			requireActivity(), ViewModelProviderFactory(
				SaveAddressViewModel::class.java, supplier
			)
		)[SaveAddressViewModel::class.java]
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		unpackArguments(arguments)
		super.onCreate(savedInstanceState)
		setupMapView(savedInstanceState)
		decelerateInterpolator = DecelerateInterpolator(1.5f)
	}

	private fun unpackArguments(arg: Bundle?) {
		(arg?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE) as? MapEntrySource)?.let {
			_mapEntrySource = it
		}
		// mutate _curAddress object with new location when we already have
		// user's address present i.e. edit address flow
		(arg?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address)?.let { newAddress ->
			_curAddress = _curAddress?.apply {
				lat = newAddress.lat
				lon = newAddress.lon
				displayLineFirst = newAddress.displayLineFirst
				displayLineSecond = newAddress.displayLineSecond
				displayAddressLine = newAddress.displayAddressLine
			} ?: newAddress
		}
	}

	private fun setupMapView(bundle: Bundle?) {
		_isFirstMapOpen = true
		_mapView = MapView(requireContext())
		val layoutParams = FrameLayout.LayoutParams(
			FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
		)
		_mapView.layoutParams = layoutParams
		_mapView.onCreate(getGoogleMapBundle(bundle))
		_mapView.getMapAsync(getOnMapReadyCallback())
		context?.let {
			val vectorDrawable = ResourceUtils.getDrawable(R.drawable.poi_marker)
			_markerHeight = vectorDrawable.intrinsicHeight
			val bitmap = Bitmap.createBitmap(
				vectorDrawable.intrinsicWidth, vectorDrawable.intrinsicHeight, Bitmap.Config.ARGB_8888
			)
			val canvas = Canvas(bitmap)
			vectorDrawable.setBounds(0, 0, canvas.width, canvas.height)
			vectorDrawable.draw(canvas)
			poiMarker = BitmapDescriptorFactory.fromBitmap(bitmap)
		}
	}

	private fun getOnMapReadyCallback(): OnMapReadyCallback {
		return OnMapReadyCallback { googleMap ->
			_googleMap = googleMap
			afterMapReady()
		}
	}

	private fun afterMapReady() {
		_googleMap?.let { map ->
			map.uiSettings.isCompassEnabled = false
			map.uiSettings.isMyLocationButtonEnabled = false
			map.uiSettings.setAllGesturesEnabled(false)
			map.mapType = GoogleMap.MAP_TYPE_NORMAL
			map.setMapStyle(MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style))
			map.setOnCameraMoveStartedListener {
				setTooltipLayerVisibility(false)
				togglePromptVisibility(binding.promptShimmer.root)
			}
			map.isMyLocationEnabled = LocationHelper.canFetchDeviceLocation()
			map.setOnMyLocationChangeListener {
				onDeviceLocationUpdated(it)
			}
			map.setOnCameraIdleListener { onNewPinLocation() }
			binding.promptLayout.doOnLayout {
				map.setPadding(0, 0, 0, it.height)
				binding.pinMessageLayout.setPadding(0, 0, 0, it.height / 2)
			}
			setMapStartingLocation(0)
		}
	}

	private fun onDeviceLocationUpdated(location: Location) {
		deviceLocation = location
		getDistanceFromPinText()?.let {
			binding.mapLocalityView.subTitle2.text = it
			binding.mapLocalityView.subTitle2.setVisibility(true)
		} ?: kotlin.run {
			binding.mapLocalityView.subTitle2.setVisibility(false)
		}
		LocationHelper.currentDeviceLocation = location
		updatePageAttributes()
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
		if (_googleMap?.cameraPosition == null) {
			Handler().postDelayed({
				getCameraPositionFromMap(recursionCount + 1)
			}, RECURSION_RETRY_INTERVAL.toLong())
		}
		return _googleMap?.cameraPosition
	}

	private fun onNewPinLocation() {
		setTooltipLayerVisibility(true)
		animateMapPinDown()
		val currentLatLng = getLatLong()
		if (currentLatLng != null && !isAddressEquator(
				currentLatLng.latitude, currentLatLng.longitude
			)
		) {
			trackPinShift(currentLatLng)
			viewModel.getLocationInfo(currentLatLng, getAddressId())
		}
	}

	private fun getLatLong(): LatLng? {
		return if (_isFirstMapOpen) {
			getStartingLocation()
		} else {
			getCameraPositionFromMap(0)?.target
		}
	}

	private fun getAddressId(): Int? {
		return if (_curAddress?.id != -1) _curAddress?.id
		else null
	}

	private fun trackPinShift(currentLatLng: LatLng) {
		val properties = HashMap<String, Any?>()
		properties[Constants.EVENT_NAME] = EventConstants.Name.MAP_PAGE_PIN_SHIFTED
		properties[Constants.LATITUDE] = _initialPinDropLocation?.latitude.toString()
		properties[Constants.LONGITUDE] = _initialPinDropLocation?.longitude.toString()
		properties[EventConstants.Key.POST_CHANGE_LATITUDE] = currentLatLng.latitude.toString()
		properties[EventConstants.Key.POST_CHANGE_LONGITUDE] = currentLatLng.longitude.toString()
		InteractionAnalytics.trackAction(properties)
	}

	private fun setMapStartingLocation(recursionCount: Int) {
		if (recursionCount >= RECURSION_MAX_COUNT) {
			context?.showGrofersToast("Something bad happened please retry")
			return
		}
		try {
			moveMapCamera(getStartingLocation())
		} catch (e: Exception) {
			Handler().postDelayed(
				{ setMapStartingLocation(recursionCount + 1) }, RECURSION_RETRY_INTERVAL.toLong()
			)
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
		tooltipLayerView = binding.poiTitleContainer
		_initialPinDropLocation = _curAddress?.let { LatLng(it.lat, it.lon) }
		setObservers()
		setClickListeners()
		setupViews()
	}

	private fun setToolbarTitle() {
		arguments?.getString(CommonLib.BundleConstants.MAP_TITLE)?.let { setScreenTitle(it) }
	}

	private fun setupViews() {
		removeToolbarElevation()
		binding.searchBar.findViewById<ConstraintLayout>(R.id.container).apply {
			val padding = ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_12)
			background = ResourceUtils.getDrawable(R.color.white)
			setPadding(padding, 0, padding, padding)
		}
		binding.searchBar.setHint(ResourceUtils.getString(R.string.search_bar_hint))
		binding.mapLocalityView.image.setRoundedShape(
			ResourceUtils.getColor(R.color.sushi_grey_100),
			ResourceUtils.getDimensionPixelOffset(R.dimen.padding_8).toFloat(),
			ResourceUtils.getDimensionPixelOffset(R.dimen.padding_8).toFloat()
		)
		togglePromptVisibility(binding.promptShimmer.root)
		binding.searchBar.setInteraction(object: QdSearchBar.SearchBarInteraction {
			override fun onSearchBarClicked(item: QdSearchBarData?) {
				trackMapClick(MapClickSource.SEARCH_BAR)
				goToSearchActivity()
			}

			override fun onSearchMicClicked(item: MicData?) {
			}
		})
		setupLocalityBgView()
		setupLocationPermissionPrompt()
		when (_mapEntrySource) {
			MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH -> {
				binding.mapLocalityView.enterAddress.text = getString(R.string.enter_complete_address)
			}
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> {
				binding.mapLocalityView.enterAddress.text = getString(R.string.edit_address_details)
				updateLabelIcons()
			}
			else -> {
				binding.mapLocalityView.enterAddress.text = getString(R.string.confirm_location)
			}
		}
	}

	private fun setupLocalityBgView() {
		val cornerRadius = ResourceUtils.getDimension(R.dimen.size_8)
		binding.mapLocalityView.bgView.apply {
			setPartiallyRoundedRectangleBackgroundDrawable(
				ResourceUtils.getColor(R.color.sushi_green_700), floatArrayOf(
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius,
					cornerRadius
				)
			)
			setOnTouchListener { v, event ->
				when (event.action) {
					MotionEvent.ACTION_DOWN -> {
						alpha = 0.9f
					}
					MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
						alpha = 1f
					}
				}
				false
			}
		}
	}

	private fun setupLocationPermissionPrompt() {
		if (!LocationHelper.canFetchDeviceLocation()) {
			binding.locationOff.locationPermissionPrompt.apply {
				setVisibility(true)
				setBackgroundColor(ResourceUtils.getColor(R.color.sushi_red_050))
				setPadding(
					ResourceUtils.getDimensionAsInt(R.dimen.sushi_spacing_base),
					ResourceUtils.getDimensionAsInt(R.dimen.sushi_spacing_macro),
					ResourceUtils.getDimensionAsInt(R.dimen.sushi_spacing_base),
					ResourceUtils.getDimensionAsInt(R.dimen.sushi_spacing_macro)
				)
				isClickable = true
				isFocusable = true
			}
			binding.locationOff.buttonView.setButtonData(ButtonData().apply {
				text = ResourceUtils.getString(R.string.permission_off_cta_text)
				type = ButtonType.SOLID
				size = ButtonSize.SMALL
				bgColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
			})
			trackWarningShown(hashMapOf(Constants.EVENT_NAME to EventConstants.Name.LOCATION_DISABLED_WARNING_SHOWN))
		}
	}

	private fun updateLabelIcons() {
		val pinDrawable = ResourceUtils.getDrawable(AddressAndLocationHelper.getAddressLabelPin(_curAddress?.labelId))
		binding.pinMarker.setImageDrawable(pinDrawable)
		binding.mapLocalityView.image.setImageDrawable(pinDrawable)
	}

	private fun animateMapPinUp() {
		binding.pinMessageLayout
			.animate()
			.translationY(-CommonLib.convertDpToPixel(PIN_TRANSLATION_Y_AMOUNT.toFloat(), context))
			.setDuration(500)
			.setInterpolator(decelerateInterpolator)
			.start()
	}

	private fun animateMapPinDown() {
		binding.pinMessageLayout
			.animate()
			.translationY(0f)
			.setDuration(500)
			.setInterpolator(decelerateInterpolator)
			.start()
	}

	private fun trackMapClick(clickSource: MapClickSource) {
		val eventName = getScreenType().screenName + EventConstants.Name.CLICKED_SUFFIX
		InteractionAnalytics.trackClick(
			hashMapOf(
				Pair(AnalyticsConstants.EVENT_NAME, eventName), Pair(
					EventConstants.Key.EVENT_SOURCE_IDENTIFIER, clickSource
				)
			)
		)
	}

	private fun setClickListeners() {
		binding.mapLocalityView.bgView.setOnClickListener {
			when (_mapEntrySource) {
				MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> {
					trackMapClick(MapClickSource.ENTER_ADDRESS_DETAILS)
					openAddEditAddressBottomSheet()
				}
				else -> {
					trackMapClick(MapClickSource.CONFIRM_LOCATION)
					LocationHelper.onLocationChanged(_curAddress)
					onAddressSelectionCompleted()
				}
			}
		}

		binding.locationOff.buttonView.setOnClickListener {
			goToCurrentLocation()
			trackWarningClicked(
				hashMapOf(
					Constants.EVENT_NAME to EventConstants.Name.LOCATION_DISABLED_WARNING_CLICKED
				)
			)
		}

		binding.useMyLocation.setOnClickListener {
			trackMapClick(MapClickSource.USE_MY_LOCATION)
			goToCurrentLocation()
		}

		binding.nsaLayout.useGps.setOnClickListener {
			goToCurrentLocation()
		}

		binding.nsaLayout.setLocationManually.setOnClickListener {
			goToSearchActivity()
		}
	}

	private fun trackWarningClicked(properties: HashMap<String, Any?>) {
		InteractionAnalytics.trackClick(properties)
	}

	private fun onAddressSelectionCompleted() {
		if (_mapEntrySource == MapEntrySource.SEARCH_SUGGESTION) {
			viewModel.storeSuggestedAddress(_curAddress)
		}
		AddressUtils.updateAppLocation(
			address = _curAddress, source = _mapEntrySource, FetchConfigState.MANUAL_LOCATION_UPDATE
		)
		(activity as? AppCompatActivity)?.setResult(MapActivity.ADDRESS_CHANGED)
		(activity as? AppCompatActivity)?.finish()
	}

	private fun goToCurrentLocation() {
		(activity as? MapActivity)?.detectLocation(
			object: DeviceLocationResultCallback {
				override fun gotLocation(location: Location) {
					when {
						isInResumedState() -> {
							moveMapCamera(LatLng(location.latitude, location.longitude))
							binding.locationOff.locationPermissionPrompt.setVisibility(false)
							_googleMap?.isMyLocationEnabled = true
							onDeviceLocationUpdated(location)
						}
					}
				}

				override fun showLoader() {
					when {
						isInResumedState() -> {
							animateMapPinUp()
							togglePromptVisibility(binding.promptShimmer.root)
						}
					}
				}

				override fun hideLoader() {}

				override fun failed() {}
			}, LocationUpdateType.ONE_SHOT
		)
	}

	private fun togglePromptVisibility(visibleView: View, isWarningActive: Boolean = false) {
		val radius = ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_12).toFloat()
		when (visibleView) {
			binding.promptShimmer.root -> {
				binding.mapLocalityView.root.visibleIf(false)
				binding.nsaLayout.root.visibleIf(false)
				binding.pinMessageTextLayout.visibleIf(false)
				binding.triangleView.visibleIf(false)
				binding.promptShimmer.root.visibleIf(true)
				binding.promptShadow.visibleIf(true)
				binding.promptShimmer.root.background =
					ResourceUtils.getDrawable(R.drawable.all_rounded_white_shadow_16)
			}
			binding.mapLocalityView.root -> {
				binding.promptShimmer.root.visibleIf(false)
				binding.nsaLayout.root.visibleIf(false)
				if (isWarningActive) {
					binding.promptShadow.visibleIf(false)
					binding.mapLocalityView.apply {
						root.setPadding(0,0,0,0)
						warningInfo.setPadding(
							ResourceUtils.getDimensionPixelSize(R.dimen.padding_12),
							ResourceUtils.getDimensionPixelSize(R.dimen.padding_6),
							ResourceUtils.getDimensionPixelSize(R.dimen.padding_12),
							ResourceUtils.getDimensionPixelSize(R.dimen.padding_6),
						)
					}
					binding.mapLocalityView.root.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
						ResourceUtils.getColor(R.color.sushi_cider_100),
						floatArrayOf(radius, radius, radius, radius, 0f, 0f, 0f, 0f),
						ResourceUtils.getColor(R.color.sushi_cider_400),
						ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_point_five)
					)
					binding.mapLocalityView.background1.setHeight(ResourceUtils.getDimensionPixelSize(R.dimen.qd_padding_20))
					binding.mapLocalityView.warningInfo.visibleIf(true)
				} else {
					binding.mapLocalityView.root.setPadding(0,ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_base),0,0)
					binding.mapLocalityView.background1.setHeight(ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_base))
					binding.mapLocalityView.warningInfo.visibleIf(false)
					binding.promptShadow.visibleIf(true)
					binding.mapLocalityView.root.background =
						ResourceUtils.getDrawable(R.drawable.all_rounded_white_shadow_16)
				}
				binding.mapLocalityView.root.visibleIf(true)
				binding.pinMessageTextLayout.visibleIf(true)
				binding.triangleView.visibleIf(true)
			}
			binding.nsaLayout.root -> {
				binding.promptShimmer.root.visibleIf(false)
				binding.mapLocalityView.root.visibleIf(false)
				binding.promptShadow.visibleIf(true)
				binding.nsaLayout.nonServiceableView.visibleIf(true)
				binding.pinMessageTextLayout.visibleIf(true)
				binding.triangleView.visibleIf(true)
				binding.nsaLayout.root.background = ResourceUtils.getDrawable(R.drawable.all_rounded_white_shadow_16)
			}
		}
	}

	private fun goToSearchActivity() {
		activity?.let {
			AddressUtils.openSearchAddressScreenFromDeeplink(
				it, AddressSelectionType.SOURCE_MAP, SearchAddressScreenSource.BASE_APP_MAP_SCREEN
			)
		}
	}

	private fun openAddEditAddressBottomSheet() {
		val dialogFragment = SaveAddressFragment()
		dialogFragment.arguments = AddressUtils.getAddressBundle(_curAddress, _mapEntrySource, displayHeuristicsModel)
		dialogFragment.showSafely(childFragmentManager, "map")
	}

	private fun setObservers() {
		viewModel.locationInfoLd.observe(viewLifecycleOwner) {
			updatePOIAndMapView(it)
		}

		viewModel.mapLocationChangeLd.observe(viewLifecycleOwner) {
			onMapLocationChange(it)
		}

		viewModel.loadingErrorOverlayDataType.observe(viewLifecycleOwner) {
			when (it.state) {
				LoadingErrorState.NONE -> {
					binding.useMyLocation.visibility = View.VISIBLE
					binding.nitroOverlay.apply {
						visibility = View.GONE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NONE
							overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
						})
					}
				}
				LoadingErrorState.ERROR -> {
					binding.useMyLocation.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
							ncvType =
								if (NetworkUtils.isNetworkAvailable(context)) NoContentViewType.TYPE_SOMETHING_WRONG
								else NoContentViewType.TYPE_NO_INTERNET
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								viewModel.getLocationInfo(
									getLatLong() ?: LocationHelper.defaultLocation, getAddressId()
								)
							}
						})
					}
				}
				else -> {}
			}
		}
	}

	private fun updateCurrentAddress(
		apiLocationInfoResponse: ApiLocationInfoResponse, displayAddressModel: DisplayAddressModel
	) {
		_curAddress = _curAddress?.apply {
			lat = getLatLong()?.latitude ?: apiLocationInfoResponse.coordinate.lat
			lon = getLatLong()?.longitude ?: apiLocationInfoResponse.coordinate.lon
		} ?: Address(
			lat = getLatLong()?.latitude ?: apiLocationInfoResponse.coordinate.lat,
			lon = getLatLong()?.longitude ?: apiLocationInfoResponse.coordinate.lon
		)

		_curAddress?.apply {
			displayLineFirst = displayAddressModel.title
			displayLineSecond = displayAddressModel.description
			displayAddressLine = displayAddressModel.addressLine
			location_info = apiLocationInfoResponse.locationInfo
			city = apiLocationInfoResponse.city
			locality = apiLocationInfoResponse.locality
			landmark = null //this is done so that landmark key doesn't reach backend and read only from locality key
		}
	}

	private fun updatePOIAndMapView(data: ApiLocationInfoResponse) {
		clearOverlays()
		mapUtil.updateTooltipView(
			binding, _isFirstMapOpen, _mapEntrySource
		)
		when (data.isServiceable) {
			true -> {
				_currentPolygon = null
				safeLet(_initialPinDropLocation, getLatLong()) { start, end ->
					val distance = Location(null).apply {
						latitude = start.latitude
						longitude = start.longitude
					}.getDistanceFromLocationInMetres(end.latitude, end.longitude)
					if (distance > EDIT_ADDRESS_WARNING_THRESHOLD && (_mapEntrySource == MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH || _mapEntrySource == MapEntrySource.EDIT_ADDRESS_WITH_REFRESH)) {
						trackWarningShown(hashMapOf(Constants.EVENT_NAME to EventConstants.Name.MAP_WARNING_SHOWN))
						togglePromptVisibility(binding.mapLocalityView.root, true)
					} else {
						togglePromptVisibility(binding.mapLocalityView.root)
					}
				}
				data.poiData?.polygons?.forEach {
					when (it.isInside) {
						true -> {
							setUpPolygonOverlay(it)
							updateHeuristicsModel(it.name, it.heuristics)
							updateDisplayLocality()
							updateCurrentAddress(data, data.displayAddress.apply {
								title = it.name
								description = it.heuristics
								addressLine = "${it.name}, ${it.heuristics}"
							})
							_currentPolygon = it
						}
						false -> {
							setUpTooltipOverlay(it.centroid, getTooltipView(it.name))
							setUpMarkerOverlay(it.centroid)
						}
					}
				}
				if (_currentPolygon == null) {
					updateHeuristicsModel(data.displayAddress.title, data.displayAddress.description)
					updateDisplayLocality()
					updateCurrentAddress(
						data, data.displayAddress
					)
				}
			}
			false -> {
				togglePromptVisibility(binding.nsaLayout.root)
				trackNSAShown()
			}
		}
		enableMapGestures()
	}

	private fun trackWarningShown(properties: HashMap<String, Any?>) {
		ImpressionAnalytics.viewShown(properties)
	}

	private fun updateHeuristicsModel(title: String, subtitle: String) {
		displayHeuristicsModel.title = mapUtil.getTitleBasedOnPriority(
			_mapEntrySource, title, _isFirstMapOpen, _curAddress?.label
		)
		displayHeuristicsModel.subtitle = mapUtil.getSubtitleBasedOnPriority(
			_mapEntrySource, subtitle, _isFirstMapOpen, _curAddress?.displayAddressLine
		)
	}

	/*
	Enable map gestures once the locality view
	is displayed else it will create anomalies
	 */
	private fun enableMapGestures() {
		if (_isFirstMapOpen) {
			_googleMap?.uiSettings?.apply {
				isScrollGesturesEnabled = true
				isZoomGesturesEnabled = true
			}
			_isFirstMapOpen = false
		}
	}

	private fun trackNSAShown() {
		ImpressionAnalytics.viewShown(
			hashMapOf(
				Pair(
					Constants.EVENT_NAME, AnalyticsEvent.NonServiceableAreaShown.event
				), Pair(
					Constants.LATITUDE, getLatLong()?.latitude
				), Pair(
					Constants.LONGITUDE, getLatLong()?.longitude
				)
			)
		)
	}

	private fun setTooltipLayerVisibility(visible: Boolean) {
		if (visible) {
			tooltipLayerView.removeAllViews()
			tooltipLayerView.visibility = View.VISIBLE
		} else {
			tooltipLayerView.visibility = View.INVISIBLE
		}
	}

	private fun updateDisplayLocality() {
		binding.mapLocalityView.title.apply {
			setTextData(
				ZTextData.create(
					ZTextViewType.SEMIBOLD_400, TextData(
						displayHeuristicsModel.title
					), textColorRes = R.color.sushi_black
				)
			)
		}
		binding.mapLocalityView.subTitle.apply {
			setTextData(
				ZTextData.create(
					ZTextViewType.REGULAR_300, TextData(
						displayHeuristicsModel.subtitle,
					), textColorRes = R.color.sushi_grey_800
				)
			)
		}
		getDistanceFromPinText()?.let {
			binding.mapLocalityView.subTitle2.text = it
			binding.mapLocalityView.subTitle2.setVisibility(true)
		} ?: kotlin.run {
			binding.mapLocalityView.subTitle2.setVisibility(false)
		}
	}

	private fun getDistanceFromPinText(): String? {
		if (getAddressId() != null) {
			safeLet(_initialPinDropLocation, getLatLong()) { startLocation, endLocation ->
				Location(LocationManager.GPS_PROVIDER).apply {
					latitude = startLocation.latitude
					longitude = startLocation.longitude
				}.getDistanceFromLocationText(
					endLocation.latitude, endLocation.longitude, PIN_DISTANCE_VISIBILITY_THRESHOLD
				)?.let {
					return ResourceUtils.getStringArray(R.array.pin_distance_text)[0].format(it)
				}
			}
		} else {
			safeLet(deviceLocation, getLatLong()) { startLocation, endLocation ->
				startLocation.getDistanceFromLocationText(
					endLocation.latitude, endLocation.longitude, PIN_DISTANCE_VISIBILITY_THRESHOLD
				)?.let {
					return ResourceUtils.getStringArray(R.array.pin_distance_text)[1].format(it)
				}
			}
		}
		return null
	}

	private fun getGoogleMapBundle(bundle: Bundle?): Bundle? {
		return bundle?.getBundle(KEY_MAP_SAVED_STATE)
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

	private fun clearOverlays() {
		_googleMap?.clear()
	}

	private fun setUpPolygonOverlay(polygon: Polygon) {
		_googleMap?.addPolygon(
			PolygonOptions()
				.addAll(polygon.coordinates.map { coordinate -> coordinate.toLatLng() })
				.fillColor(POLYGON_FILL_COLOUR)
				.strokeColor(POLYGON_STROKE_COLOUR.toInt())
				.strokeWidth(POLYGON_STROKE_WIDTH)
		)
	}

	private fun getTooltipView(poiName: String): View {
		val view = layoutInflater.inflate(R.layout.poi_tooltip, null)
		view.findViewById<TextView>(R.id.other_marker_text).text = poiName
		return view
	}

	private fun setUpTooltipOverlay(coordinate: Coordinate, view: View) {
		_googleMap?.let { map ->
			val point = map.projection.toScreenLocation(
				LatLng(
					coordinate.latitude, coordinate.longitude
				)
			)
			view.measure(
				View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
				View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
			)
			view.x = point.x - CommonLib.convertDpToPixel(MARKER_PADDING, context)
			view.y = point.y - _markerHeight - view.measuredHeight.toFloat()
			tooltipLayerView.addView(view)
		}
	}

	private fun setUpMarkerOverlay(centroid: Coordinate) {
		_googleMap?.addMarker(
			MarkerOptions().position(LatLng(centroid.latitude, centroid.longitude)).icon(poiMarker)
		)
	}

	private fun moveMapCamera(latLng: LatLng?, zoomLevel: Float = FINAL_ZOOM_LEVEL.toFloat()) {
		latLng?.let {
			_googleMap?.animateCamera(
				CameraUpdateFactory.newCameraPosition(
					CameraPosition.Builder().target(
						LatLng(
							it.latitude, it.longitude
						)
					).bearing(0F).zoom(zoomLevel).build()
				), 500, null
			)
		}
	}

	override fun getInitialScreenTitle(): String = ""

	override fun getBaseViewModel(): BaseViewModel? {
		return null
	}

	override fun getScreenVisitMode(): ScreenVisitTrackMode {
		return ScreenVisitTrackMode.AUTO
	}

	override fun getScreenEventName(): String {
		return when (_mapEntrySource) {
			MapEntrySource.SEARCH_SUGGESTION, MapEntrySource.USE_CURRENT_LOCATION -> ScreenEventName.ConfirmLocation.event
			MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, MapEntrySource.ADD_ADDRESS_WITH_REFRESH -> ScreenEventName.AddAddress.event
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> ScreenEventName.EditAddress.event
			else -> ScreenEventName.ConfirmLocation.event
		}
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?> {
		return hashMapOf(
			EventConstants.Key.ADDRESS_ID to (_curAddress?.id ?: AnalyticsDefaultValue.NUMBER.value),
			EventConstants.Key.DEVICE_LAT to (deviceLocation?.latitude ?: 0.0),
			EventConstants.Key.DEVICE_LON to (deviceLocation?.longitude ?: 0.0),
			EventConstants.Key.STATE to getAddressState(_curAddress)
		)
	}

	private fun getAddressState(address: Address?): String? = address?.let {
		address.addressMeta?.let { if (AddressUtils.isInvalidAddress(address)) INVALID else VALID }
	}

	override fun getScreenType(): ScreenType {
		return when (_mapEntrySource) {
			MapEntrySource.SEARCH_SUGGESTION, MapEntrySource.USE_CURRENT_LOCATION -> ScreenType.ConfirmLocation
			MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, MapEntrySource.ADD_ADDRESS_WITH_REFRESH -> ScreenType.AddAddress
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> ScreenType.EditAddress
			else -> ScreenType.ConfirmLocation
		}
	}
}
