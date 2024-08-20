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
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.models.address.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsKit.models.address.Coordinate
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.blinkit.blinkitCommonsKit.models.address.Polygon
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.MicData
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.QdSearchBar
import com.blinkit.blinkitCommonsKit.ui.snippets.searchBar.QdSearchBarData
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper.getDistanceFromLocationText
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.extensions.getSerializableObject
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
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
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.common.toLatLng
import com.grofers.customerapp.databinding.MapFragmentBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.saveaddress.SaveAddressFragment
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setTextData
import dagger.hilt.android.AndroidEntryPoint
import payments.zomato.paymentkit.ui.setVisibility
import javax.inject.Inject
import com.grofers.blinkitanalytics.events.models.EventConstants as EventConstant2

@AndroidEntryPoint
class MapFragment: BaseToolbarFragment<MapFragmentBinding>() {

	private val isInternationalFlowEnabled by lazy {
		UserDetailsHelper.isInternationalUserFlowEnabled()
	}

	enum class MapClickSource { USE_MY_LOCATION, CONFIRM_LOCATION, ENTER_ADDRESS_DETAILS, SEARCH_BAR, CHANGE_CTA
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
		private const val PIN_DISTANCE_VISIBILITY_THRESHOLD = 100
		private const val VALID = "VALID"
		private const val INVALID = "INVALID"
	}

	// _curAddress variable refers to current state of address when map is opened
	// this variable is very sensitive and should not be mutated irresponsibly
	private var _curAddress: Address? = null
	private var _isFirstPinDrop = false
	private var _markerHeight = 0
	private var _currentPolygon: Polygon? = null
	private var _googleMap: GoogleMap? = null
	private var _mapEntrySource: MapEntrySource? = null
	private var _initialPinDropLocation: LatLng? = null
	private var displayAddressModel = DisplayAddressModel("", "")
	private lateinit var decelerateInterpolator: DecelerateInterpolator
	private lateinit var poiMarker: BitmapDescriptor
	private lateinit var tooltipLayerView: FrameLayout
	private lateinit var _mapView: MapView
	private var pageSource: String? = null
	private var queryMeta: String? = null
	private var placeId: String? = null

	@Inject
	lateinit var mapUtil: MapUtil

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
		arg?.getSerializableObject<MapEntrySource>(CommonLib.BundleConstants.MAP_ENTRY_SOURCE)?.let {
			_mapEntrySource = it
		}
		// mutate _curAddress object with new location when we already have
		// user's address present i.e. edit address flow
		arg?.getSerializableObject<Address>(CommonLib.BundleConstants.ADDRESS)?.let { newAddress ->
			_curAddress = _curAddress?.apply {
				lat = newAddress.lat
				lon = newAddress.lon
				displayLineFirst = newAddress.displayLineFirst
				displayLineSecond = newAddress.displayLineSecond
				displayAddressLine = newAddress.displayAddressLine
			} ?: newAddress
		}
		arg?.getSerializableObject<String>(CommonLib.BundleConstants.SOURCE)?.let {
			pageSource = it
		}
		arg?.getSerializableObject<String>(CommonLib.BundleConstants.QUERY_META)?.let {
			queryMeta = it
		}
	}

	private fun setupMapView(bundle: Bundle?) {
		_isFirstPinDrop = true
		_mapView = MapView(requireContext())
		val layoutParams = FrameLayout.LayoutParams(
			FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
		)
		_mapView.layoutParams = layoutParams
		_mapView.onCreate(getGoogleMapBundle(bundle))
		_mapView.getMapAsync(getOnMapReadyCallback())
	}

	private fun getOnMapReadyCallback(): OnMapReadyCallback {
		return OnMapReadyCallback { googleMap ->
			if (isInCreatedState().not()) return@OnMapReadyCallback

			_googleMap = googleMap
			afterMapReady()
		}
	}

	private fun afterMapReady() {

		updatePoiMarker()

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
				val extraPaddingForLogo = ResourceUtils.getDimensionPixelSize(R.dimen.qd_padding_24)
				binding.pinMessageLayout.setPadding(0, 0, 0, (it.height + extraPaddingForLogo) / 2)
				map.setPadding(0, 0, 0, it.height + extraPaddingForLogo)
			}
			setMapStartingLocation(0)
		}
	}

	private fun updatePoiMarker() {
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

	private fun onDeviceLocationUpdated(location: Location) {
		AddressAndLocationHelper.currentDeviceLocation = location
		getDistanceFromPinText()?.let {
			binding.mapLocalityView.subtitle2.text = it
			binding.mapLocalityView.separator.visibility = View.VISIBLE
			binding.mapLocalityView.subtitle2.setVisibility(true)
		} ?: kotlin.run {
			binding.mapLocalityView.separator.visibility = View.INVISIBLE
			binding.mapLocalityView.subtitle2.setVisibility(false)
		}
	}

	private fun onMapLocationChange(newBundle: Bundle?) {
		unpackArguments(newBundle)
		setMapStartingLocation(0)
	}

	private fun getCameraPositionFromMap(recursionCount: Int): CameraPosition? {
		if (recursionCount >= RECURSION_MAX_COUNT) {
			showGrofersToast("unable to fetch device location")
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
			viewModel.getLocationInfo(currentLatLng,
				getAddressId(),
				_isFirstPinDrop.not(),
				pageSource = pageSource,
				queryMeta = queryMeta,
				placeId = placeId.takeIf { _isFirstPinDrop })
		}
	}

	private fun getLatLong(): LatLng? {
		return if (_isFirstPinDrop) {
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
			showGrofersToast("Something bad happened please retry")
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

	override fun setup(savedInstanceState: Bundle?) {
		initArgs()
		setToolbarTitle()
		binding.mapView.addView(_mapView)
		tooltipLayerView = binding.poiTitleContainer
		_initialPinDropLocation = _curAddress?.let { LatLng(it.lat, it.lon) }
		setObservers()
		setClickListeners()
		setupViews()
	}

	private fun initArgs() {
		placeId = arguments?.getString(CommonLib.BundleConstants.PLACE_ID)
	}

	private fun setToolbarTitle() {
		arguments?.getString(CommonLib.BundleConstants.MAP_TITLE)?.let { setScreenTitle(it) }
	}

	private fun setupViews() {
		setupSearchBar()
		setUpNonServiceableView()
		togglePromptVisibility(binding.promptShimmer.root)
		setupBackgroundViews()
		setupLocationPermissionPrompt()
		setupBottomCta()
	}

	private fun setUpNonServiceableView() {
		if (isInternationalFlowEnabled){
			binding.nsaLayout.setLocationManually.visibility = View.GONE
			binding.nsaLayout.useGps.text = binding.nsaLayout.setLocationManually.text
		}
	}

	private fun setupBottomCta() {
		when (_mapEntrySource) {
			MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.SELECT_ADDRESS_WITHOUT_REFRESH -> {
				binding.mapLocalityView.enterAddress.text = getString(R.string.confirm_location_and_proceed)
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

	private fun setupSearchBar() {
		val showFloatingSearchBar = LocationHelper.canFetchDeviceLocation()
		binding.searchBar.findViewById<ConstraintLayout>(R.id.container).apply {
			val padding = ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_12)
			background =
				if (showFloatingSearchBar) ResourceUtils.getDrawable(R.color.color_transparent) else ResourceUtils.getDrawable(
					R.color.white
				)
			setPadding(padding, if (showFloatingSearchBar) padding else 0, padding, padding)
		}
		binding.searchBar.setupLeftIcon(
			IconData(
				_code = ResourceUtils.getString(com.blinkit.blinkitCommonsKit.R.string.qd_icon_font_search),
				color = ColorData(ColorName.GREEN, VariationType.VARIATION_700),
				size = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_20),
				contentDescription = AccessibilityVoiceOverData(accessibilityTextToRead = ResourceUtils.getString(R.string.search))
			)
		)
		binding.searchBar.setHint(ResourceUtils.getString(R.string.search_new_area_locality))
		binding.searchBar.setElevation(strokeWidth = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_point_seven))
		if (!showFloatingSearchBar) {
			removeToolbarElevation()
		}
		binding.shadow.setVisibility(!showFloatingSearchBar)
		binding.searchBar.setInteraction(object: QdSearchBar.SearchBarInteraction {
			override fun onSearchBarClicked(item: QdSearchBarData?) {
				trackMapClick(MapClickSource.SEARCH_BAR)
				openSearchAddressActivity(ResourceUtils.getString(R.string.change_location))
			}

			override fun onSearchMicClicked(item: MicData?) {
			}
		})
	}

	private fun setupBackgroundViews() {
		val cornerRadius = ResourceUtils.getDimension(R.dimen.size_12)
		val cornerRadii = floatArrayOf(
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius,
			cornerRadius
		)
		binding.mapLocalityView.buttonBgView.apply {
			setPartiallyRoundedRectangleBackgroundDrawable(
				ResourceUtils.getColor(R.color.sushi_green_700), cornerRadii
			)
			setOnTouchListener { _, event ->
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
		binding.mapLocalityView.heuristicsBg.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
			ResourceUtils.getColor(R.color.sushi_teal_050),
			cornerRadii,
			ResourceUtils.getColor(R.color.sushi_grey_200),
			ResourceUtils.getDimensionAsInt(R.dimen.separator_height)
		)
		val radius = ResourceUtils.getDimension(R.dimen.size_6)
		binding.mapLocalityView.btnChange.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
			ResourceUtils.getColor(R.color.white),
			floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius),
			ResourceUtils.getColor(R.color.sushi_grey_300),
			ResourceUtils.getDimensionPixelSize(R.dimen.border_stroke_width)
		)
	}

	private fun setupLocationPermissionPrompt() {
		if (!LocationHelper.canFetchDeviceLocation() && isInternationalFlowEnabled.not()) {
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
				contentDescription =
					AccessibilityVoiceOverData(accessibilityTextToRead = ResourceUtils.getString(R.string.permission_off_cta_text))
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
		InteractionAnalytics.trackClickWithEntrySource(
			hashMapOf(
				AnalyticsConstants.EVENT_NAME to eventName,
				EventConstants.Key.EVENT_SOURCE_IDENTIFIER to clickSource.name,
			), hashMapOf(
				EventConstant2.Key.ENTRY_SOURCE_NAME to clickSource.name
			)
		)
	}

	private fun confirmLocationClicked() {
		trackMapClick(MapClickSource.CONFIRM_LOCATION)
		LocationHelper.onLocationChanged(_curAddress)
		onAddressSelectionCompleted()
	}

	private fun setClickListeners() {
		binding.mapLocalityView.buttonBgView.setOnClickListener {
			when (_mapEntrySource) {
				MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, MapEntrySource.SELECT_ADDRESS_WITHOUT_REFRESH -> {
					trackMapClick(MapClickSource.ENTER_ADDRESS_DETAILS)
					openAddEditAddressBottomSheet()
				}
				MapEntrySource.SEARCH_SUGGESTION, MapEntrySource.USE_CURRENT_LOCATION -> {
					ActionManager.performActions(context, viewModel.locationInfoLd.value?.uiData?.submitActions)
					confirmLocationClicked()
				}
				else -> {
					confirmLocationClicked()
				}
			}
		}

		binding.mapLocalityView.btnChange.setOnClickListener {
			trackMapClick(MapClickSource.CHANGE_CTA)
			openSearchAddressActivity(ResourceUtils.getString(R.string.change_location))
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

		val useGpsClickAction = if (isInternationalFlowEnabled) {
			{ openSearchAddressActivity() }
		} else {
			{ goToCurrentLocation() }
		}
		binding.nsaLayout.useGps.setOnClickListener {
			useGpsClickAction()
		}

		binding.nsaLayout.setLocationManually.setOnClickListener {
			openSearchAddressActivity()
		}
	}

	private fun trackWarningClicked(properties: HashMap<String, Any?>) {
		InteractionAnalytics.trackClick(properties)
	}

	private fun onAddressSelectionCompleted() {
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

	private fun togglePromptVisibility(visibleView: View) {
		when (visibleView) {
			binding.promptShimmer.root -> {
				binding.mapLocalityView.root.setVisibility(false)
				binding.nsaLayout.root.setVisibility(false)
				binding.promptShimmer.root.setVisibility(true)
				binding.pinMessageTextLayout.setVisibility(false)
				binding.triangleView.setVisibility(false)
			}
			binding.mapLocalityView.root -> {
				binding.promptShimmer.root.setVisibility(false)
				binding.nsaLayout.root.setVisibility(false)
				binding.mapLocalityView.root.setVisibility(true)
				binding.pinMessageTextLayout.setVisibility(true)
				binding.triangleView.setVisibility(true)
			}
			binding.nsaLayout.root -> {
				binding.promptShimmer.root.setVisibility(false)
				binding.mapLocalityView.root.setVisibility(false)
				binding.nsaLayout.nonServiceableView.setVisibility(true)
				binding.pinMessageTextLayout.setVisibility(true)
				binding.triangleView.setVisibility(true)
			}
		}
	}

	private fun openSearchAddressActivity(title: String = ResourceUtils.getString(R.string.change_location)) {
		activity?.let {
			AddressUtils.openSearchAddressScreenFromDeeplink(
				it,
				AddressSelectionType.SOURCE_MAP,
				SearchAddressScreenSource.BASE_APP_MAP_SCREEN,
				title,
				getAddressId()
			)
		}
	}

	private fun openAddEditAddressBottomSheet() {
		val dialogFragment = SaveAddressFragment()
		dialogFragment.arguments = AddressUtils.getAddressBundle(_curAddress, _mapEntrySource)
		dialogFragment.showSafely(childFragmentManager, "map")
	}

	private fun setObservers() {
		viewModel.locationInfoLd.observeNullable(viewLifecycleOwner) {
			updatePOIAndMapView(it)
		}

		viewModel.mapLocationChangeLd.observeNullable(viewLifecycleOwner) {
			onMapLocationChange(it)
		}

		viewModel.loadingErrorOverlayDataType.observeNullable(viewLifecycleOwner) {
			when (it.state) {
				LoadingErrorState.NONE -> {
					binding.useMyLocation.visibility = if (isInternationalFlowEnabled) View.GONE else View.VISIBLE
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
									getLatLong() ?: LocationHelper.defaultLocation,
									getAddressId(),
									pageSource = pageSource,
									queryMeta = queryMeta
								)
							}
							ncvData.screenType = it.screenType
						})
					}
				}
				else -> {}
			}
		}

		viewModel.changeButtonClickedLd.observeNullable(viewLifecycleOwner) { changeButtonClicked ->
			if (changeButtonClicked) {
				openSearchAddressActivity(ResourceUtils.getString(R.string.change_location))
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
			binding, _isFirstPinDrop, _mapEntrySource
		)
		when (data.isServiceable) {
			true -> {
				_currentPolygon = null
				togglePromptVisibility(binding.mapLocalityView.root)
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
					updateHeuristicsModel(data.displayAddress.title ?: "", data.displayAddress.description ?: "")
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
		displayAddressModel.title = mapUtil.getTitleBasedOnPriority(
			_mapEntrySource, title, _isFirstPinDrop, _curAddress?.label
		)
		displayAddressModel.description = mapUtil.getSubtitleBasedOnPriority(
			_mapEntrySource, subtitle, _isFirstPinDrop, _curAddress?.displayAddressLine
		)
	}

	/*
	Enable map gestures once the locality view
	is displayed else it will create anomalies
	 */
	private fun enableMapGestures() {
		if (_isFirstPinDrop) {
			_googleMap?.uiSettings?.apply {
				isScrollGesturesEnabled = true
				isZoomGesturesEnabled = true
			}
			_isFirstPinDrop = false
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
						displayAddressModel.title
					), textColorRes = R.color.sushi_black
				)
			)
		}
		binding.mapLocalityView.subtitle.apply {
			setTextData(
				ZTextData.create(
					ZTextViewType.REGULAR_300, TextData(
						displayAddressModel.description,
					), textColorRes = R.color.sushi_grey_800
				)
			)
		}
		getDistanceFromPinText()?.let {
			binding.mapLocalityView.subtitle2.text = it
			binding.mapLocalityView.separator.visibility = View.VISIBLE
			binding.mapLocalityView.subtitle2.setVisibility(true)
		} ?: kotlin.run {
			binding.mapLocalityView.separator.visibility = View.INVISIBLE
			binding.mapLocalityView.subtitle2.setVisibility(false)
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
			safeLet(AddressAndLocationHelper.currentDeviceLocation, getLatLong()) { startLocation, endLocation ->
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

	override fun getBaseViewModel() = null

	override fun getScreenVisitMode() = ScreenVisitTrackMode.AUTO

	override fun getScreenEventName(): String {
		return when (_mapEntrySource) {
			MapEntrySource.SEARCH_SUGGESTION, MapEntrySource.USE_CURRENT_LOCATION -> ScreenEventName.ConfirmLocation.event
			MapEntrySource.ADD_ADDRESS_WITH_REFRESH -> ScreenEventName.AddAddress.event
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> ScreenEventName.EditAddress.event
			else -> ScreenEventName.ConfirmLocation.event
		}
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?> {
		return hashMapOf(
			EventConstants.Key.ADDRESS_ID to (_curAddress?.id ?: AnalyticsDefaultValue.NUMBER.value),
			EventConstants.Key.STATE to getAddressState(_curAddress)
		)
	}

	private fun getAddressState(address: Address?): String? = address?.let {
		address.addressMeta?.let { if (AddressUtils.isInvalidAddress(address)) INVALID else VALID }
	}

	override fun getScreenType(): ScreenType {
		return when (_mapEntrySource) {
			MapEntrySource.SEARCH_SUGGESTION, MapEntrySource.USE_CURRENT_LOCATION -> ScreenType.ConfirmLocation
			MapEntrySource.ADD_ADDRESS_WITH_REFRESH -> ScreenType.AddAddress
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> ScreenType.EditAddress
			else -> ScreenType.ConfirmLocation
		}
	}
}
