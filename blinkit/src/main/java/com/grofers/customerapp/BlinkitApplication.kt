package com.grofers.customerapp

import android.app.Activity
import android.app.Application
import android.content.Context
import android.view.View
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.startTrace
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.stopTrace
import com.grofers.customerapp.network.BlinkitNetworkKit
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.network.NetworkPreferences
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.init.*
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.ui.screens.cart.utils.CartConstants
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.NetworkConfig
import com.zomato.ui.atomiclib.init.AtomicUiKit
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BlinkitApplication : Application() {

    companion object {
        private const val KEY_PART_1 = "4e9f0f83-"
        private const val KEY_PART_2 = "b674-dee4"
        private const val KEY_PART_3 = "-9027-"
        private const val KEY_PART_4 = "33b046cbf6f0"
    }

    override fun onCreate() {
        super.onCreate()
        PreferencesManager.init(this)
        startTracesForPerformanceMonitoring()
        initFirebaseRemoteConfig()
        DatabaseManager.init(applicationContext)
        AtomicUiKit.initialize(applicationContext as Application,null)
        ResourceUtils.initialize(applicationContext)
        QuickDeliveryLib.init(applicationContext)
        QuickDeliveryLib.quickDeliveryProvider(
            InitModel(
                PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null),
                AddressAndLocationHelper.getCurrentLocation(),
                UserDetails("1234", ContactDetails("", ""), ""),
                null,
                HostAppType.BLINKIT,
                UserAddress(addressId = "18080267", LocationDetails(28.454954, 77.074848), "home"),
                getClientRequestKey()
            ),
            object : QuickDeliverySDKCallback {
                override suspend fun getAccessToken(): String {
                    QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
//                    Todo: Call Logout of blinkit
                    return PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null)
                }

                override fun getView(
                    context: Context,
                    loadingErrorStateData: LoadingErrorStateData
                ): View {
                    return View(context)
                }

                override fun setDataInView(
                    view: View,
                    loadingErrorStateData: LoadingErrorStateData
                ) {

                }

                override fun fetchCurrentAddress(): UserAddress {
                    TODO("Not yet implemented")
                }

                override fun openAddressAdditionAndSelectionScreen(activity: Activity) {
                    SearchAddressActivity.startActivity(
                        activity, SearchActivityStarterConfig(
                            source = SearchAddressScreenSource.QUICK_GROCERY,
                            sectionsConfig = BaseAddressSectionConfig(
                                showRecentSearches = false,
                                showAddNewAddress = true,
                                showSavedAddress = false,
                                showAddressSuggestions = false,
                                showCurrentLocation = false
                            )
                        ), requestCode = SearchAddressActivity.QUICK_DELIVERY_REQUEST_CODE
                    )
                }

                override fun openAddressAdditionAndSelectionScreen(
                    activity: Activity,
                    addressSectionsConfig: BaseAddressSectionConfig
                ) {
                    SearchAddressActivity.startActivity(
                        activity, SearchActivityStarterConfig(
                            source = SearchAddressScreenSource.QUICK_GROCERY,
                            sectionsConfig = addressSectionsConfig
                        ), requestCode = SearchAddressActivity.QUICK_DELIVERY_REQUEST_CODE
                    )
                }

                override fun openSupportChatScreen(
                    context: Context?,
                    type: String?,
                    source: String?,
                    orderId: String?
                ) {
                    TODO("Not yet implemented")
                }

                override fun addAerobar(deeplink: String) {
                    TODO("Not yet implemented")
                }
            }
        )
        initNetworkKit(this)
        initLocationAndAddress()

//        Should be called at the end
        stopTraceForOnCreate()
    }

    private fun initLocationAndAddress() {
        AddressAndLocationHelper.initLocationAndAddress(
            LocationDetails(
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble(),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, "")
            ),
            UserAddress(
                addressId = PreferencesManager.get(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID, CartConstants.NO_ADDRESS_ID),
                location =  LocationDetails(
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble(),
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, "")
                ),
                label = PreferencesManager.get(CommonLib.SharedPrefsKeys.ADDRESS_LABEL, CartConstants.NO_ADDRESS_LABEL),
                addressLineFirst = PreferencesManager.get(CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST, null)
            )
        )
    }

    private fun startTracesForPerformanceMonitoring() {
        startTrace(PerformanceTracesConstants.APPLICATION_ON_CREATE)
    }

    private fun stopTraceForOnCreate() {
        stopTrace(PerformanceTracesConstants.APPLICATION_ON_CREATE)
    }

    private fun initNetworkKit(appContext: Context) {
        BlinkitNetworkKit.initialize(appContext, NetworkConfig(NetworkPreferences()))
    }

    private fun initFirebaseRemoteConfig() {
        val firebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        val configSettings: FirebaseRemoteConfigSettings = FirebaseRemoteConfigSettings.Builder()
            .build()
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings)

        //setting default values for config
//        firebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        //activating last fetched config
        firebaseRemoteConfig.activate()
    }

    private fun getClientRequestKey(): String {
        return StringBuilder().append(KEY_PART_1)
            .append(KEY_PART_2.reversed())
            .append(KEY_PART_3).append(KEY_PART_4.reversed())
            .toString()
    }
}