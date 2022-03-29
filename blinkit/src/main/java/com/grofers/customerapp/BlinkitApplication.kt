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
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.InitModel
import com.grofers.quickdelivery.base.init.LoadingErrorStateData
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.UserAddress
import com.grofers.quickdelivery.base.init.UserDetails
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.NetworkConfig
import com.zomato.ui.atomiclib.init.AtomicUiKit
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BlinkitApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startTracesForPerformanceMonitoring()
        initFirebaseRemoteConfig()
        AtomicUiKit.initialize(applicationContext as Application,null)
        ResourceUtils.initialize(applicationContext)
        QuickDeliveryLib.init(applicationContext)
        QuickDeliveryLib.quickDeliveryProvider(
            InitModel(
                PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null),
                LocationDetails(
                    28.45966777,
                    77.094775
                ),
                UserDetails("1234", ContactDetails("", ""), ""),
                null,
                UserAddress(addressId = "18080267", LocationDetails(28.454954, 77.074848), "home")
            ),
            object : QuickDeliverySDKCallback {
                override suspend fun getAccessToken(): String {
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
                    TODO("Not yet implemented")
                }

                override fun openSupportChatScreen(
                    context: Context?,
                    type: String?,
                    source: String?,
                    orderId: String?
                ) {
                    TODO("Not yet implemented")
                }


            }
        )
        initNetworkKit(this)
        PreferencesManager.init(this)

//        Should be called at the end
        stopTraceForOnCreate()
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
}