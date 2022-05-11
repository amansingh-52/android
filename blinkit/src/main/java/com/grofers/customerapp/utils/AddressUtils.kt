package com.grofers.customerapp.utils

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.common.views.clickhandler.ActionCallback
import com.grofers.customerapp.common.views.clickhandler.NoticeDialogListener
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.ApiLocationInfoResponse
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.common.models.SectionHeaderData
import com.grofers.customerapp.ui.screens.address.common.models.SeeMoreData
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.BaseAddressSectionConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.init.AddressSelectionType
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.UserAddress
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.isValid
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import com.zomato.ui.lib.R
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import com.grofers.customerapp.R as BR

/**
 * Created by Himanshu Yadav
 */

data class AddressRefreshPayload (
    val address: Address?,
    val source: MapEntrySource?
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

            address.addressLineFirst?.let {
                displayString.add(it)
            }

            address.addressLineSecond?.let {
                displayString.add(it)
            }

        } else {
            address?.displayLineFirst?.let {
                displayString.add(it)
            }

            address?.displayLineSecond?.let {
                displayString.add(it)
            }
        }

        address?.landmark?.let {
            displayString.add(it)
        }

        address?.city?.let {
            displayString.add(it)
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
        val theta = latLong1.longitude - latLong2.longitude
        var dist = (sin(deg2rad(latLong1.latitude))
                * sin(deg2rad(latLong2.latitude))
                + (cos(deg2rad(latLong1.latitude))
                * cos(deg2rad(latLong2.latitude))
                * cos(deg2rad(theta))))
        dist = acos(dist)
        dist = rad2deg(dist)
        dist *= 60 * 1.1515 * 1.60934
        dist = String.format("%.2f", dist).toDouble()
        return if(dist.isValid() && dist.isNaN().not()) {
            dist
        } else {
            0.0
        }
    }

    private fun deg2rad(deg: Double): Double {
        return deg * Math.PI / 180.0
    }

    private fun rad2deg(rad: Double): Double {
        return rad * 180.0 / Math.PI
    }

    fun sendAddressToQdSdk(address: Address?) {
        address?.let {
            QuickDeliveryLib.getQuickDeliveryCommunicator().setNewAddress(
                UserAddress(
                    addressId = it.id,
                    location = LocationDetails(it.lat, it.lon, getDisplayString(it)),
                    label = it.label,
                )
            )
        }
    }

    fun getAddressBundle(address: Address?, entrySource: MapEntrySource?) : Bundle? {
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
        val updatedEntrySource: MapEntrySource? = when(searchAddressScreenSource) {
            SearchAddressScreenSource.BASE_APP_MAP -> null
            else -> entrySource
        }

        (context as? FragmentActivity)?.let {
            MapActivity.startActivity(it, Bundle().apply {
                updatedEntrySource?.let { source -> putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, source) }
                putSerializable(CommonLib.BundleConstants.MAP_TITLE, screenTitle)
                putSerializable(CommonLib.BundleConstants.ADDRESS, address)
            })
        }
    }

    fun getEditAddressEntrySource(addressId: Int): MapEntrySource {
        return when (PreferencesManager.getInt(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID, -1) == addressId) {
            true -> MapEntrySource.EDIT_ADDRESS_WITH_REFRESH
            false -> MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH
        }
    }

    fun getSearchActivityConfig(
        addressSelectionType: AddressSelectionType? = null,
        source: SearchAddressScreenSource = SearchAddressScreenSource.QUICK_GROCERY
    ): SearchActivityStarterConfig {
        return when (addressSelectionType) {
            AddressSelectionType.SOURCE_FEED -> {
                SearchActivityStarterConfig(
                    source = source,
                    sectionsConfig = BaseAddressSectionConfig(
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
                    source = source,
                    sectionsConfig = BaseAddressSectionConfig(
                        showCurrentLocation = true,
                        showSavedAddress = false,
                        showAddressSuggestions = true,
                        showRecentSearches = true,
                        showAddNewAddress = false
                    )
                )
            }
            else -> {
                SearchActivityStarterConfig(
                    source = source,
                    sectionsConfig = BaseAddressSectionConfig(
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
        source: SearchAddressScreenSource = SearchAddressScreenSource.QUICK_GROCERY
    ) {
        DeeplinkHelper().handleDeeplinkActionData(
            context, BlinkitPageConstant.SEARCH_ADDRESS.toDeeplink(
                hashMapOf(
                    CommonLib.BundleConstants.ADDRESS_SELECTION_TYPE to (addressSelectionType?.toString()
                        ?: ""),
                    CommonLib.BundleConstants.SOURCE to source.toString()
                )
            )
        )
    }

    val currentLocationItem: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = ResourceUtils.getString(BR.string.use_current_location),
                font = TextSizeData(
                    weight = FontName.SEMI_BOLD,
                    size = VariationType.VARIATION_400
                )
            ),
            textColorRes = R.color.sushi_green_700,
            textViewType = ZTextViewType.SEMIBOLD_400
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
                    weight = FontName.BOLD,
                    size = VariationType.VARIATION_500
                ),
            ),
            textColorRes = R.color.sushi_black,
            textViewType = ZTextViewType.BOLD_500
        ),
        topSpacing = ResourceUtils.getDimension(BR.dimen.padding_18).toInt()
    )

    val recentSearchesHeader: RecyclerViewDataInterface = SectionHeaderData(
        title = ZTextData.create(
            textData = TextData(
                text = ResourceUtils.getString(BR.string.recent_locations),
                font = TextSizeData(
                    weight = FontName.BOLD,
                    size = VariationType.VARIATION_500
                )
            ),
            textColorRes = R.color.sushi_black,
            textViewType = ZTextViewType.BOLD_500
        ),
        topSpacing = ResourceUtils.getDimension(BR.dimen.padding_18).toInt()
    )

    val seeMoreItem: RecyclerViewDataInterface = SeeMoreData(
        title = ResourceUtils.getString(R.string.see_more)
    )

    val addNewAddressItem: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = "Add New Address",
                font = TextSizeData(
                    weight = FontName.REGULAR,
                    size = VariationType.VARIATION_400
                )
            ),
            textColorRes = R.color.sushi_green_700,
            textViewType = ZTextViewType.REGULAR_400
        ),
        icon = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_font_plus),
            colorRes = R.color.sushi_green_700,
            size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
        ),
        itemType = ViewHolderType.ADD_ADDRESS
    )

    val addNewAddressItemV2: RecyclerViewDataInterface = LocationTextIconData(
        title = ZTextData.create(
            textData = TextData(
                text = "Add New Address",
                font = TextSizeData(
                    weight = FontName.SEMI_BOLD,
                    size = VariationType.VARIATION_400
                )
            ),
            textColorRes = R.color.sushi_green_700,
            textViewType = ZTextViewType.SEMIBOLD_400
        ),
        icon = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_font_plus),
            colorRes = R.color.sushi_avacado_700,
            size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
        ),
        itemType = ViewHolderType.ADD_ADDRESS
    )

    val myAddressItem: RecyclerViewDataInterface = SectionHeaderData(
        title = ZTextData.create(
            textData = TextData(
                text = "My Addresses",
                font = TextSizeData(
                    weight = FontName.SEMI_BOLD,
                    size = VariationType.VARIATION_700
                )
            ),
            textColorRes = R.color.sushi_black,
            textViewType = ZTextViewType.SEMIBOLD_700
        ),
    )

    fun openLaunchLocationSettingsDialog(activity: BaseActivity<*>, actionCallback: ActionCallback?) {
        val dialogBox = CustomDialogBox()
        val bundle = Bundle()
        bundle.putString(
            CustomDialogBox.TITLE,
            "location permission denied"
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
        dialogBox.setNoticeDialogListener(object : NoticeDialogListener {
            override fun onDialogPositiveClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
                if (id == CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN) {
                    activity.launchSystemSettings(activity)
                }
                actionCallback?.positiveAction()
            }

            override fun onDialogNegativeClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
                val settingsDialog =
                    activity.supportFragmentManager.findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as? CustomDialogBox
                settingsDialog?.dismiss()
                actionCallback?.negativeAction()
            }

            override fun onDialogNeutralClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {}
            override fun onDialogDismiss(dialog: DialogFragment, bundle: Bundle?, id: Int) {}
        })
        dialogBox.show(
            activity.supportFragmentManager,
            CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS
        )
    }

    @DelicateCoroutinesApi
    fun updateAppLocation(address: Address?, source: MapEntrySource? = null) {
        if(source == MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH || source == MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH) {
            return
        }

        address?.let {
            GlobalScope.launch {
                appAddressRefreshFlow.emit(AddressRefreshPayload(address = address, source = source))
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