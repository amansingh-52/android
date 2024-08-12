package com.grofers.customerapp.utils

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.data.AddressTooltipType
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.globalStore.subscribers.actions.SubscriberAction.Upsert
import com.blinkit.blinkitCommonsKit.base.globalStore.subscribers.constants.SubscriberType
import com.blinkit.blinkitCommonsKit.base.globalStore.subscribers.state.SubscriberState.SubscriberData
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.tracking.helpers.AnalyticsHelper
import com.blinkit.blinkitCommonsKit.models.WidgetMeta
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource.DEFAULT_SCREEN
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource.SELECT_ADDRESS_SCREEN
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.interaction.models.SelectAddressData
import com.blinkit.blinkitCommonsKit.ui.spacing.SnippetLayoutConfig
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType.SOURCE_FAR_AWAY_ADDRESS_PROMPT
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.OpenCwBottomSheetDataV2
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.CwBottomSheetConfig
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.CwBottomSheetConfig.PageType
import com.blinkit.commonWidgetizedUiKit.models.actions.bottomsheet.config.base.BaseBottomSheetConfig.HeightConfig
import com.blinkit.commonWidgetizedUiKit.ui.repository.helper.tracking.TrackingRepoHelper
import com.google.android.gms.maps.model.LatLng
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.customerapp.R
import com.grofers.customerapp.R.string
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.common.views.clickhandler.NoticeDialogListener
import com.grofers.customerapp.ui.screens.address.AddressCWPageFetcher
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.BannerData
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressBannerData
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.grofers.customerapp.ui.screens.address.common.models.SectionHeaderData
import com.grofers.customerapp.ui.screens.address.invalidaddress.InvalidAddressBottomSheet
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.BaseAddressSectionConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.LocationWarningType
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.common.preferences.models.AddressIdState
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.lang.Double.NEGATIVE_INFINITY
import java.lang.Double.POSITIVE_INFINITY

/**
 * Created by Himanshu Yadav
 */

data class AddressRefreshPayload(
	val address: Address?,
	val source: MapEntrySource?,
	val fetchConfigState: FetchConfigState,
	val selectedAddress: Address? = null,
	val pageId: Int? = null,
	val shouldFetchNearestAddress: Boolean? = null
)

object AddressUtils {

	private val appAddressRefreshFlow = MutableSharedFlow<AddressRefreshPayload>()
	private val autoSelectNearestAddressFlow = MutableSharedFlow<FetchConfigState>()

	private const val INVALID_KEY = "is_invalid"

	fun getAppAddressRefreshFlow(): SharedFlow<AddressRefreshPayload> {
		return appAddressRefreshFlow
	}

	fun getAutoSelectNearestAddressFlow(): SharedFlow<FetchConfigState> {
		return autoSelectNearestAddressFlow
	}

	fun getDisplayString(address: Address?): String {
		val displayString = arrayListOf<String>()
		if (address != null && address.id != -1) {
			address.displayAddressLine.getNotEmpty()?.let {
				displayString.add(it)
			} ?: kotlin.run {
				address.addressLineFirst?.let {
					displayString.add(it)
				}
				address.addressLineSecond?.let {
					displayString.add(it)
				}
			}
		} else {
			address?.displayAddressLine?.getNotEmpty()?.let {
				displayString.add(it)
			} ?: kotlin.run {
				address?.displayLineFirst?.let {
					displayString.add(it)
				}
				address?.displayLineSecond?.let {
					displayString.add(it)
				}
			}
		}
		return displayString.joinToString(separator = ", ")
	}

	fun getAddressBundle(
		address: Address?, entrySource: MapEntrySource?
	): Bundle? {
		address?.let {
			val bundle = Bundle()
			bundle.putSerializable(CommonLib.BundleConstants.ADDRESS, address)
			bundle.putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, entrySource)
			return bundle
		} ?: run {
			return null
		}
	}

	fun openMapActivity(
		context: Context?,
		address: Address?,
		entrySource: MapEntrySource?,
		screenTitle: String,
		placeId: String? = null,
		searchAddressScreenSource: SearchAddressScreenSource? = null,
		pageSource: String? = null,
		queryMeta: String? = null
	) {
		val updatedEntrySource: MapEntrySource? = when (searchAddressScreenSource) {
			SearchAddressScreenSource.BASE_APP_MAP_SCREEN -> null
			SELECT_ADDRESS_SCREEN -> MapEntrySource.SELECT_ADDRESS_WITHOUT_REFRESH
			else -> entrySource
		}

		(context as? FragmentActivity)?.let {
			MapActivity.startActivity(it, Bundle().apply {
				updatedEntrySource?.let { source ->
					putSerializable(
						CommonLib.BundleConstants.MAP_ENTRY_SOURCE, source
					)
				}
				putSerializable(CommonLib.BundleConstants.MAP_TITLE, screenTitle)
				putSerializable(CommonLib.BundleConstants.ADDRESS, address)
				putSerializable(CommonLib.BundleConstants.SOURCE, pageSource)
				putSerializable(CommonLib.BundleConstants.QUERY_META, queryMeta)
				putSerializable(CommonLib.BundleConstants.PLACE_ID, placeId)
			})
		}
	}

	fun getEditAddressEntrySource(addressId: Int): MapEntrySource {
		return when (LocationHelper.getCurrentAddressId() == addressId) {
			true -> MapEntrySource.EDIT_ADDRESS_WITH_REFRESH
			false -> MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH
		}
	}

	fun getSearchActivityConfig(
		addressSelectionType: AddressSelectionType? = null,
		source: SearchAddressScreenSource = DEFAULT_SCREEN,
		title: String = ResourceUtils.getString(R.string.select_a_location),
		addressId: String? = null
	): SearchActivityStarterConfig {
		val isLocalUser = UserDetailsHelper.isInternationalUserFlowEnabled().not()

		return when (addressSelectionType) {
			AddressSelectionType.SOURCE_FEED -> {
				SearchActivityStarterConfig(
					source = source, pageSource = addressSelectionType.name, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = true,
						showAddressSuggestions = true,
						showRecentSearches = true,
						showAddNewAddress = UserDetailsHelper.isInternationalUserFlowEnabled(),
						warningType = getWarningType()
					)
				)
			}
			AddressSelectionType.SOURCE_LOCATION_DENIED -> {
				SearchActivityStarterConfig(
					source = source, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = true,
						showAddressSuggestions = true,
						showRecentSearches = true,
						showAddNewAddress = false,
						warningType = LocationWarningType.DISABLED,
						isDismissible = false,
						heightFactor = 0.8f
					)
				)
			}
			AddressSelectionType.SOURCE_MAP -> {
				SearchActivityStarterConfig(
					source = source, pageSource = addressSelectionType.name, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = false,
						showAddressSuggestions = true,
						showRecentSearches = true,
						showAddNewAddress = false,
						focusKeyboardOnLaunch = true,
						title = title
					), addressId = addressId?.toIntOrNull()
				)
			}
			AddressSelectionType.SOURCE_LOCATION_FETCHING_FAILURE -> {
				SearchActivityStarterConfig(
					source = source, pageSource = addressSelectionType.name, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = true,
						showAddressSuggestions = true,
						showRecentSearches = true,
						showAddNewAddress = false,
						focusKeyboardOnLaunch = false,
						warningType = LocationWarningType.FETCHING_FAILED,
						heightFactor = 0.75f
					)
				)
			}
			AddressSelectionType.SOURCE_INVALID_ADDRESS -> {
				SearchActivityStarterConfig(
					source = source, pageSource = addressSelectionType.name, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = true,
						showAddressSuggestions = true,
						showRecentSearches = true,
						showAddNewAddress = true,
						focusKeyboardOnLaunch = false,
						isDismissible = false,
						heightFactor = 0.75f
					)
				)
			}
			SOURCE_FAR_AWAY_ADDRESS_PROMPT -> {
				SearchActivityStarterConfig(
					source = source, pageSource = addressSelectionType.name, sectionsConfig = BaseAddressSectionConfig(
						showCurrentLocation =  isLocalUser,
						showSavedAddress = false,
						showAddressSuggestions = true,
						showRecentSearches = false,
						showAddNewAddress = false,
						focusKeyboardOnLaunch = true,
						isDismissible = true,
						heightFactor = 1f,
						isFullScreenBottomSheet = true,
						title = ResourceUtils.getString(string.search_city_and_locality),
						headerLayoutConfig = SnippetLayoutConfig(
							padding = "16,20,16,20", bgColorHex = ResourceUtils.getString(R.color.white)
						),
						searchLayoutConfigData = SnippetLayoutConfig(
							padding = "0,12,0,0"
						)
					)
				)
			}
			else -> {
				SearchActivityStarterConfig(
					source = source,
					sectionsConfig = getDefaultSectionConfig(),
					pageSource = addressSelectionType?.name,
				)
			}
		}
	}

	fun getDefaultSectionConfig() = BaseAddressSectionConfig(
		showRecentSearches = false,
		showAddNewAddress = true,
		showSavedAddress = true,
		showAddressSuggestions = false,
		showCurrentLocation = false,
		warningType = getWarningType()
	)

	private fun getWarningType() = if (!LocationHelper.canFetchDeviceLocation()) LocationWarningType.DISABLED else null

	fun openAddAddressScreen(context: Context, source: SearchAddressScreenSource? = DEFAULT_SCREEN) {
		val location = LocationHelper.getPreviousLatLng()
		openMapActivity(
			context,
			Address(
				lat = location.latitude, lon = location.longitude
			),
			MapEntrySource.ADD_ADDRESS_WITH_REFRESH,
			ResourceUtils.getString(com.grofers.customerapp.R.string.add_address),
			searchAddressScreenSource = source
		)
	}

	fun getDisplayAddressModelFromDescription(description: String?): DisplayAddressModel? {
		val title = description?.replaceAfter(",", "")?.replace(",", "")?.getNotEmpty() ?: description
		val subtitle = description?.substringAfter(", ")
		return DisplayAddressModel(
			title = title ?: "", description = subtitle ?: ""
		)
	}

	fun openSearchAddressScreenFromDeeplink(
		context: Context,
		addressSelectionType: AddressSelectionType? = null,
		source: SearchAddressScreenSource = DEFAULT_SCREEN,
		title: String = ResourceUtils.getString(R.string.select_a_location),
		addressId: Int? = null,
		queryMeta: String? = null
	) {
		val queryParamMap = hashMapOf<String, String>()
		queryParamMap[CommonLib.BundleConstants.ADDRESS_SELECTION_TYPE] = (addressSelectionType?.toString() ?: "")
		queryParamMap[CommonLib.BundleConstants.SOURCE] = source.toString()
		queryParamMap[CommonLib.BundleConstants.TITLE] = title
		queryParamMap[CommonLib.BundleConstants.ADDRESS_ID] = addressId.toString()
		queryMeta?.let {
			queryParamMap[CommonLib.BundleConstants.QUERY_META] = it
		}
		DeeplinkHelper.handleDeeplinkActionData(
			context, BlinkitPageConstant.SEARCH_ADDRESS.toDeeplink(queryParamMap)
		)
	}

	val currentLocationItem: RecyclerViewDataInterface = LocationTextIconData(
		title = ZTextData.create(
			textData = TextData(
				text = ResourceUtils.getString(R.string.use_current_location), font = TextSizeData(
					weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
				)
			), textColorRes = R.color.sushi_green_700, textViewType = ZTextViewType.SEMIBOLD_400
		), leftIcon = ZIconData.create(
			icon = ResourceUtils.getString(R.string.icon_font_current_location),
			colorRes = R.color.sushi_green_700,
			size = ResourceUtils.getDimension(R.dimen.dimen_18).toInt()
		), itemType = AddressViewHolderType.CURRENT_LOCATION
	)

	val savedAddressHeader: RecyclerViewDataInterface = SectionHeaderData(
		title = ZTextData.create(
			textData = TextData(
				text = ResourceUtils.getString(R.string.your_saved_addresses), font = TextSizeData(
					weight = FontName.MEDIUM, size = VariationType.VARIATION_300
				), color = ColorData(type = ColorName.GREY, tint = VariationType.VARIATION_600)
			), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.BOLD_500
		)
	)

	val recentSearchesHeader: RecyclerViewDataInterface = SectionHeaderData(
		title = ZTextData.create(
			textData = TextData(
				text = ResourceUtils.getString(R.string.recent_locations), font = TextSizeData(
					weight = FontName.MEDIUM, size = VariationType.VARIATION_300
				), color = ColorData(type = ColorName.GREY, tint = VariationType.VARIATION_600)
			), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.BOLD_500
		)
	)

	val addNewAddressItem: RecyclerViewDataInterface = LocationTextIconData(
		title = ZTextData.create(
			textData = TextData(
				text = ResourceUtils.getString(R.string.add_new_address), font = TextSizeData(
					weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
				)
			), textColorRes = R.color.sushi_green_700, textViewType = ZTextViewType.REGULAR_400
		), leftIcon = ZIconData.create(
			iconData = IconData(
				_code = ResourceUtils.getString(R.string.ic_code_plus_1),
				color = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
			)
		), itemType = AddressViewHolderType.ADD_ADDRESS, rightIcon = ZIconData.create(
			iconData = IconData(
				_code = ResourceUtils.getString(R.string.ic_code_chevron_right_large),
				color = ColorData(type = ColorName.BLACK, tint = VariationType.VARIATION_900)
			)
		)
	)

	fun getImportAddressBanner(
		bannerData: BannerData, bgColorRes: Int = R.color.sushi_color_white
	): ImportAddressBannerData {
		return ImportAddressBannerData(
			title = TextData(
				text = bannerData.title,
				color = ColorData(type = ColorName.BLACK, tint = VariationType.VARIATION_900),
				font = TextSizeData(weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_300)
			), subtitle = TextData(
				text = bannerData.subtitle,
				color = ColorData(type = ColorName.GREY, tint = VariationType.VARIATION_600),
				font = TextSizeData(weight = FontName.REGULAR, size = VariationType.VARIATION_100)
			), button = bannerData.rightButtonText?.let {
				ButtonData().apply {
					text = bannerData.rightButtonText
					type = ButtonType.TEXT
					size = ButtonSize.MEDIUM
					bgColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
				}
			}, image = ImageData(
				url = bannerData.imageUrl ?: "",
			), bgColorRes = bgColorRes
		).apply {
			trackingDataList = TrackingRepoHelper.getTrackingDataList(
				BaseTrackingData(
					impressionMap = hashMapOf(AnalyticsConstants.EVENT_NAME to AnalyticsEvent.BannerWidgetShown.event),
					clickMap = hashMapOf(AnalyticsConstants.EVENT_NAME to AnalyticsEvent.BannerWidgetClicked.event),
					widgetMeta = AnalyticsHelper.getWidgetTrackingMap(WidgetMeta(id = ScreenType.ImportAddress.type)),
					entrySourceMap = AnalyticsHelper.getEntrySourceMap(WidgetMeta(id = ScreenType.ImportAddress.type))
				)
			)
		}
	}

	fun openLaunchLocationSettingsDialog(
		activity: FragmentActivity, noticeDialogListener: NoticeDialogListener
	) {
		val dialogBox = CustomDialogBox()
		val bundle = Bundle()
		bundle.putString(
			CustomDialogBox.TITLE, ResourceUtils.getString(com.grofers.customerapp.R.string.location_permission_denied)
		)
		bundle.putString(
			CustomDialogBox.MESSAGE,
			ResourceUtils.getString(com.grofers.customerapp.R.string.location_perm_post_never_ask_msg)
		)
		bundle.putString(
			CustomDialogBox.BUTTON_POSITIVE, ResourceUtils.getString(com.grofers.customerapp.R.string.go_to_settings)
		)
		bundle.putString(
			CustomDialogBox.BUTTON_NEGATIVE, ResourceUtils.getString(com.grofers.customerapp.R.string.cancel)
		)
		bundle.putInt(CustomDialogBox.ID, CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN)
		dialogBox.arguments = bundle
		dialogBox.isCancelable = false
		dialogBox.setNoticeDialogListener(noticeDialogListener)
		dialogBox.showSafely(
			activity.supportFragmentManager, CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS
		)
	}

	/**
	 * Ray intersection algorithm
	 */
	fun isPointInsidePolygon(point: LatLng, polygonPoints: List<LatLng>): Boolean {
		var maxLat: Double = NEGATIVE_INFINITY
		var maxLon: Double = NEGATIVE_INFINITY
		var minLat: Double = POSITIVE_INFINITY
		var minLon: Double = POSITIVE_INFINITY
		for (polygonPoint in polygonPoints) {
			maxLat = maxLat.coerceAtLeast(polygonPoint.latitude)
			minLat = minLat.coerceAtMost(polygonPoint.latitude)
			maxLon = maxLon.coerceAtLeast(polygonPoint.longitude)
			minLon = minLon.coerceAtMost(polygonPoint.longitude)
		}
		if (point.latitude > maxLat || point.latitude < minLat || point.longitude > maxLon || point.longitude < minLon) {
			return false
		}
		val outsidePoint = LatLng(point.latitude, maxLon + 0.0001)
		var intersectionCount = 0
		for (index in 0 until polygonPoints.size - 1) {
			val current = polygonPoints[index]
			val next = polygonPoints[index + 1]
			if (doRayIntersect(current, next, point, outsidePoint)) {
				intersectionCount += 1
			}
		}
		return intersectionCount % 2 != 0
	}

	private fun doRayIntersect(current: LatLng, next: LatLng, point: LatLng, outsidePoint: LatLng): Boolean {
		// Equation of form Ax + By + C = 0
		val A1: Double = next.latitude - current.latitude
		val B1: Double = current.longitude - next.longitude
		val C1: Double = next.longitude * current.latitude - current.longitude * next.latitude
		var D1: Double = A1 * point.longitude + B1 * point.latitude + C1
		var D2: Double = A1 * outsidePoint.longitude + B1 * outsidePoint.latitude + C1
		if (D1 > 0 && D2 > 0 || D1 < 0 && D2 < 0) {
			return false
		}
		val A2: Double = outsidePoint.latitude - point.latitude
		val B2: Double = point.longitude - outsidePoint.longitude
		val C2: Double = outsidePoint.longitude * point.latitude - point.longitude * outsidePoint.latitude
		D1 = A2 * current.longitude + B2 * current.latitude + C2
		D2 = A2 * next.longitude + B2 * next.latitude + C2
		return !(D1 > 0 && D2 > 0 || D1 < 0 && D2 < 0)
	}

	fun updateAppLocation(
		address: Address?,
		source: MapEntrySource? = null,
		fetchConfigState: FetchConfigState,
		selectedAddress: Address? = null,
		pageId: Int? = null
	) {
		when (source) {
			MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {}
			MapEntrySource.SELECT_ADDRESS_WITHOUT_REFRESH -> {
				saveAddressWithoutRefresh(address)
			}
			else -> {
				LocationHelper.onLocationChanged(address)
				address?.let {
					ProcessLifecycleOwner.get().lifecycleScope.launch {
						appAddressRefreshFlow.emit(
							AddressRefreshPayload(
								address = address,
								source = source,
								fetchConfigState = fetchConfigState,
								selectedAddress = selectedAddress,
								pageId = pageId
							)
						)
					}
				}
			}
		}
	}

	fun autoSelectNearestAddress(fetchConfigState: FetchConfigState) {
		ProcessLifecycleOwner.get().lifecycleScope.launch {
			autoSelectNearestAddressFlow.emit(fetchConfigState)
		}
	}

	fun getMandatoryPhoneFieldValidity(text: String?): Boolean {
		return text?.length !in 0 until CommonUtils.REQUIRED_PHONE_LENGTH
	}

	fun getOptionalPhoneFieldValidity(text: String?): Boolean {
		return text?.length !in 1 until CommonUtils.REQUIRED_PHONE_LENGTH
	}

	private fun saveAddressWithoutRefresh(address: Address?) {
		GlobalAppStore.getStore().dispatch(
			Upsert(
				type = SubscriberType.SELECT_ADDRESS.toString(), data = SubscriberData(
					updaterData = address
				), isForced = false
			)
		)
	}

	fun reorderAddresses(response: AddressList, highlightedAddresses: List<Long>) {
		val highlightedAddressList = mutableListOf<Address>()
		val actualAddressList = mutableListOf<Address>()
		val reorderedArray = mutableListOf<Address>()
		response.addresses?.forEach { address ->
			if (highlightedAddresses.find { it == address.id.toLong() } != null) {
				highlightedAddressList.add(address)
			} else {
				actualAddressList.add(address)
			}
		}
		reorderedArray.addAll(highlightedAddressList)
		reorderedArray.addAll(actualAddressList)
		response.addresses = reorderedArray
	}

	fun trackZAddressesAdded(response: AddressList, importedAddressIds: List<Long>?) {
		response.addresses?.filter { importedAddressIds?.contains(it.id.toLong()) == true }?.forEach {
			InteractionAnalytics.trackAction(
				hashMapOf(
					Constants.EVENT_NAME to AnalyticsEvent.DeliveryAddressAdded.event,
					Constants.LATITUDE to it.lat,
					Constants.LONGITUDE to it.lon,
					Constants.LABEL to it.labelId,
					EventConstants.Key.ADDRESS_ID to it.id,
					EventConstants.Key.SOURCE to com.grofers.blinkitanalytics.events.models.EventConstants.Key.Login.ZOMATO,
					EventConstants.Key.DEVICE_LAT to (AddressAndLocationHelper.currentDeviceLocation?.latitude ?: 0.0),
					EventConstants.Key.DEVICE_LON to (AddressAndLocationHelper.currentDeviceLocation?.longitude ?: 0.0),
				)
			)
		}
	}

	fun performOfseActions(
		context: Context?,
		actions: List<ActionItemData>?,
		ofseBottomSheetData: HashMap<Int, AddressIdState>?,
		addressId: Int
	) {
		if (ofseBottomSheetData == null || ofseBottomSheetData[addressId]?.isOfseBottomSheetShown != true) {
			ActionManager.performActions(context, actions)
		}
	}

	fun checkAndShowInvalidAddressPopup(fragmentManager: FragmentManager, addresses: List<Address>?) {
		addresses?.firstOrNull { isInvalidAddress(it) }?.let {
			InvalidAddressBottomSheet
				.newInstance(it)
				.showSafely(fragmentManager, InvalidAddressBottomSheet::class.simpleName)
		}
	}

	fun isInvalidAddress(address: Address): Boolean {
		return address.addressMeta?.get(INVALID_KEY) == true
	}

	fun getTooltipType(address: Address, index: Int): AddressTooltipType? {
		return if (isInvalidAddress(address)) {
			AddressTooltipType.INVALID
		} else if (index == 0 && PreferencesManager.getBoolean(
				SharedPrefsKeys.IS_ADDRESS_TOOLTIP_SHOWN, false
			).not() && address.uiData?.isShareAddressEnabled == true
		) AddressTooltipType.SHARE else null
	}

	fun getFarAwayAddressPromptAction(source: SearchAddressScreenSource? = null) = ActionItemData(
		actionType = QdActionItemsConstant.OPEN_BOTTOM_SHEET_V2, actionData = OpenCwBottomSheetDataV2(
			data = AddressCWPageFetcher.getPage(PageConstant.FAR_AWAY_ADDRESS_PROMPT, source),
			config = CwBottomSheetConfig.default().copyV2(
				pageType = PageType.FAR_AWAY_ADD_ADDRESS,
				bgColor = ColorData(type = ColorName.BLACK, transparency = 0.15),
				heightConfig = HeightConfig(shouldWrap = true)
			)
		)
	)

	fun getFarAwaySelectAddressAction(source: SearchAddressScreenSource? = null) = ActionItemData(
		actionType = QdActionItemsConstant.SELECT_ADDRESS, actionData = SelectAddressData(
			addressSelectionSource = SOURCE_FAR_AWAY_ADDRESS_PROMPT, screenSource = source
		)
	)
}
