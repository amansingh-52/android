package com.grofers.customerapp.utils

import android.content.Context
import android.location.Location
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.blinkit.blinkitCommonsCode.common.address.common.models.ApiLocationInfoResponse
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.common.views.clickhandler.NoticeDialogListener
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.common.models.SectionHeaderData
import com.grofers.customerapp.ui.screens.address.common.models.SeeMoreData
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.BaseAddressSectionConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import com.zomato.ui.lib.R
import java.lang.Double.NEGATIVE_INFINITY
import java.lang.Double.POSITIVE_INFINITY
import java.util.Locale
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import com.grofers.customerapp.R as BR

/**
 * Created by Himanshu Yadav
 */

data class AddressRefreshPayload(
    val address: Address?, val source: MapEntrySource?, val fetchConfigState: FetchConfigState
)

object AddressUtils {

    private val appAddressRefreshFlow = MutableSharedFlow<AddressRefreshPayload>()

    fun getAppAddressRefreshFlow(): SharedFlow<AddressRefreshPayload> {
        return appAddressRefreshFlow
    }

    const val MAX_SAVED_ADDRESS_TO_SHOW = 3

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
            address?.displayLineFirst?.let {
                displayString.add(it)
            }
            address?.displayLineSecond?.let {
                displayString.add(it)
            }
        }
        return displayString.joinToString(separator = ", ")
    }

    fun getAddressLabelIcon(address: Address): String {
        return when (address.label?.toLowerCase(Locale.getDefault())) {
            Address.LABEL_HOME.toLowerCase(Locale.getDefault()) -> ResourceUtils.getString(R.string.icon_font_home_line)
            Address.LABEL_OFFICE.toLowerCase(Locale.getDefault()) -> ResourceUtils.getString(R.string.icon_font_office_bag)
            else -> ResourceUtils.getString(R.string.icon_font_location)
        }
    }

    fun distanceBetweenInKm(latLong1: LatLng, latLong2: LatLng): Double {
        val distInMetersArray = FloatArray(1)
        Location.distanceBetween(
            latLong1.latitude,
            latLong1.longitude,
            latLong2.latitude,
            latLong2.longitude,
            distInMetersArray
        )

        val distInKM = distInMetersArray[0].times(0.001)
        return String.format("%.2f", distInKM).toDoubleOrNull() ?: 0.0
    }

    fun getAddressBundle(address: Address?, entrySource: MapEntrySource?): Bundle? {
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
        searchAddressScreenSource: SearchAddressScreenSource? = null
    ) {
        val updatedEntrySource: MapEntrySource? = when (searchAddressScreenSource) {
            SearchAddressScreenSource.BASE_APP_MAP_SCREEN -> null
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
        source: SearchAddressScreenSource = SearchAddressScreenSource.QUICK_GROCERY_SCREEN
    ): SearchActivityStarterConfig {
        return when (addressSelectionType) {
            AddressSelectionType.SOURCE_FEED -> {
                SearchActivityStarterConfig(
                    source = source, sectionsConfig = BaseAddressSectionConfig(
                        showCurrentLocation = true,
                        showSavedAddress = true,
                        showAddressSuggestions = true,
                        showRecentSearches = true,
                        showAddNewAddress = false
                    )
                )
            }
            AddressSelectionType.SOURCE_MAP -> {
                SearchActivityStarterConfig(
                    source = source, sectionsConfig = BaseAddressSectionConfig(
                        showCurrentLocation = true,
                        showSavedAddress = false,
                        showAddressSuggestions = true,
                        showRecentSearches = true,
                        showAddNewAddress = false,
                        focusKeyboardOnLaunch = true
                    )
                )
            }
            AddressSelectionType.SOURCE_LOCATION_FETCHING_FAILURE -> {
                SearchActivityStarterConfig(
                    source = source,
                    sectionsConfig = BaseAddressSectionConfig(
                        showCurrentLocation = false,
                        showSavedAddress = true,
                        showAddressSuggestions = true,
                        showRecentSearches = true,
                        showAddNewAddress = false,
                        focusKeyboardOnLaunch = false,
                        showErrorView = true,
                        heightFactor = 0.75f
                    )
                )
            }
            else -> {
                SearchActivityStarterConfig(
                    source = source, sectionsConfig = BaseAddressSectionConfig(
                        showRecentSearches = false,
                        showAddNewAddress = true,
                        showSavedAddress = true,
                        showAddressSuggestions = false,
                        showCurrentLocation = false
                    )
                )
            }
        }
    }

    fun openSearchAddressScreenFromDeeplink(
        context: Context,
        addressSelectionType: AddressSelectionType? = null,
        source: SearchAddressScreenSource = SearchAddressScreenSource.QUICK_GROCERY_SCREEN
    ) {
        DeeplinkHelper().handleDeeplinkActionData(
            context, BlinkitPageConstant.SEARCH_ADDRESS.toDeeplink(
                hashMapOf(
                    CommonLib.BundleConstants.ADDRESS_SELECTION_TYPE to (addressSelectionType?.toString()
                        ?: ""), CommonLib.BundleConstants.SOURCE to source.toString()
                )
            )
        )
    }

    val currentLocationItem: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = ResourceUtils.getString(BR.string.use_current_location), font = TextSizeData(
                    weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
                )
            ), textColorRes = R.color.sushi_green_700, textViewType = ZTextViewType.SEMIBOLD_400
        ),
        icon = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_font_current_location),
            colorRes = R.color.sushi_green_700,
            size = ResourceUtils.getDimension(R.dimen.dimen_18).toInt()
        ),
        itemType = ViewHolderType.CURRENT_LOCATION,
    )

    val savedAddressHeader: RecyclerViewDataInterface = SectionHeaderData(
        title = ZTextData.create(
            textData = TextData(
                text = ResourceUtils.getString(BR.string.saved_address),
                font = TextSizeData(
                    weight = FontName.MEDIUM,
                    size = VariationType.VARIATION_400
                ),
            ), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.BOLD_500
        ), topSpacing = ResourceUtils.getDimension(BR.dimen.padding_18).toInt()
    )

    val recentSearchesHeader: RecyclerViewDataInterface = SectionHeaderData(
        title = ZTextData.create(
            textData = TextData(
                text = ResourceUtils.getString(BR.string.recent_locations), font = TextSizeData(
                    weight = FontName.BOLD, size = VariationType.VARIATION_500
                )
            ), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.BOLD_500
        ), topSpacing = ResourceUtils.getDimension(BR.dimen.padding_18).toInt()
    )

    val seeMoreItem: RecyclerViewDataInterface = SeeMoreData(
        title = ResourceUtils.getString(R.string.see_more)
    )

    val addNewAddressItem: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = "Add New Address", font = TextSizeData(
                    weight = FontName.REGULAR, size = VariationType.VARIATION_400
                )
            ), textColorRes = R.color.sushi_green_700, textViewType = ZTextViewType.REGULAR_400
        ), icon = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_font_plus),
            colorRes = R.color.sushi_green_700,
            size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
        ), itemType = ViewHolderType.ADD_ADDRESS
    )

    val addNewAddressItemV2: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = "Add New Address", font = TextSizeData(
                    weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
                )
            ), textColorRes = R.color.sushi_green_700, textViewType = ZTextViewType.SEMIBOLD_400
        ), icon = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_font_plus),
            colorRes = R.color.sushi_avacado_700,
            size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
        ), itemType = ViewHolderType.ADD_ADDRESS
    )

    val myAddressItem: RecyclerViewDataInterface = SectionHeaderData(
        title = ZTextData.create(
            textData = TextData(
                text = "My Addresses", font = TextSizeData(
                    weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_700
                )
            ),
            textColorRes = R.color.sushi_black,
            textViewType = ZTextViewType.SEMIBOLD_700
        ),
    )

    fun openLaunchLocationSettingsDialog(
        activity: FragmentActivity, noticeDialogListener: NoticeDialogListener
    ) {
        val dialogBox = CustomDialogBox()
        val bundle = Bundle()
        bundle.putString(
            CustomDialogBox.TITLE,
            ResourceUtils.getString(com.grofers.customerapp.R.string.location_permission_denied)
        )
        bundle.putString(
            CustomDialogBox.MESSAGE,
            ResourceUtils.getString(com.grofers.customerapp.R.string.location_perm_post_never_ask_msg)
        )
        bundle.putString(
            CustomDialogBox.BUTTON_POSITIVE,
            ResourceUtils.getString(com.grofers.customerapp.R.string.go_to_settings)
        )
        bundle.putString(
            CustomDialogBox.BUTTON_NEGATIVE,
            ResourceUtils.getString(com.grofers.customerapp.R.string.cancel)
        )
        bundle.putInt(CustomDialogBox.ID, CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN)
        dialogBox.arguments = bundle
        dialogBox.isCancelable = false
        dialogBox.setNoticeDialogListener(noticeDialogListener)
        dialogBox.show(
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
        address: Address?, source: MapEntrySource? = null, fetchConfigState: FetchConfigState
    ) {
        if (source == MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH || source == MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH) {
            return
        }
        LocationHelper.onLocationChanged(address)
        address?.let {
            ProcessLifecycleOwner.get().lifecycleScope.launch {
                appAddressRefreshFlow.emit(
                    AddressRefreshPayload(
                        address = address, source = source, fetchConfigState = fetchConfigState
                    )
                )
            }
        }
    }
}

fun ApiLocationInfoResponse.toAddressModel() = Address(
    lat = coordinate.lat,
    lon = coordinate.lon,
    displayLineFirst = displayAddress.addressLine,
    displayLineSecond = displayAddress.description
)