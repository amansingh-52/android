package com.grofers.customerapp

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.view.View
import androidx.fragment.app.FragmentActivity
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
import com.grofers.customerapp.ui.overlay.NitroOverlay
import com.grofers.customerapp.ui.overlay.NitroOverlayData
import com.grofers.customerapp.ui.overlay.NitroOverlayType
import com.grofers.customerapp.ui.overlay.NoContentView
import com.grofers.customerapp.ui.overlay.NoContentViewData
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.JumboAppCommunicatorImpl
import com.grofers.customerapp.ui.screens.support.utils.ZomatoChatSdkImpl
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.ScreenType
import com.grofers.quickdelivery.base.init.AddressSelectionType
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.HostAppType
import com.grofers.quickdelivery.base.init.InitModel
import com.grofers.quickdelivery.base.init.LoadingErrorStateData
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.UserAddress
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.base.views.loadingerroroverlay.LoadingErrorState
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.ui.screens.cart.utils.CartConstants
import com.library.zomato.jumbo2.Jumbo
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.HttpManager
import com.zomato.commons.network.NetworkConfig
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.zimageloader.ZImageLoader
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
        AtomicUiKit.initialize(applicationContext as Application, null)
        ResourceUtils.initialize(applicationContext)
        QuickDeliveryLib.init(applicationContext)
        QuickDeliveryLib.quickDeliveryProvider(
            InitModel(
                PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null),
                AddressAndLocationHelper.getCurrentLocation(),
                UserDetails("1234", ContactDetails("", ""), ""),
                null,
                HostAppType.BLINKIT,
                UserAddress(addressId = 18080267, LocationDetails(28.454954, 77.074848), "home"),
                getClientRequestKey()
            ),
            object : QuickDeliverySDKCallback {
                override fun onFeedActivityResume(activity: FragmentActivity) {
                    TODO("Not yet implemented")
                }

                override suspend fun getAccessToken(): String {
                    QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
//                    Todo: Call Logout of blinkit
                    return PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null)
                }

                override fun getView(context: Context, loadingErrorStateData: LoadingErrorStateData): View {
                    return when (loadingErrorStateData.apiRequestType) {

                        ApiRequestType.DEFAULT -> {
                            when (loadingErrorStateData.state) {

                                LoadingErrorState.LOADING -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType =
                                                if (getShimmerLayoutId(loadingErrorStateData.screenType) != null)
                                                    NitroOverlayType.OverlayType.SHIMMER
                                                else NitroOverlayType.OverlayType.PROGRESS_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN
                                            progressBarType = NitroOverlayType.ProgressBarType.DEFAULT
                                            shimmerLayoutID =
                                                getShimmerLayoutId(loadingErrorStateData.screenType) ?: 0
                                        })
                                    }
                                }

                                LoadingErrorState.ERROR -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN
                                            ncvType =
                                                if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentView.TYPE_SOMETHING_WRONG
                                                else NoContentView.TYPE_NO_INTERNET
                                            ncvRefreshClickListener =
                                                OnButtonClickListener {
                                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                                }
                                        })
                                    }
                                }

                                LoadingErrorState.EMPTY -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN
                                            ncvType = NoContentView.TYPE_NO_CONTENT
                                            ncvRefreshClickListener =
                                                OnButtonClickListener {
                                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                                }
                                        })
                                    }
                                }

                                LoadingErrorState.NONE -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NONE
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN
                                        })
                                    }
                                }

                                else -> View(context)
                            }
                        }

                        ApiRequestType.PAGINATED -> {
                            when (loadingErrorStateData.state) {

                                LoadingErrorState.LOADING -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.PROGRESS_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            progressBarType = NitroOverlayType.ProgressBarType.MINI
                                        })
                                    }
                                }

                                LoadingErrorState.ERROR -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            noContentViewData = NoContentViewData(
                                                if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentView.TYPE_SOMETHING_WRONG
                                                else NoContentView.TYPE_NO_INTERNET
                                            )
                                            ncvRefreshClickListener =
                                                OnButtonClickListener {
                                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                                }
                                        })
                                    }
                                }

                                LoadingErrorState.EMPTY -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            ncvType = NoContentView.TYPE_NO_CONTENT
                                            ncvRefreshClickListener =
                                                OnButtonClickListener {
                                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                                }
                                        })
                                    }
                                }

                                LoadingErrorState.NONE -> {
                                    NitroOverlay<NitroOverlayData>(context).apply {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NONE
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                        })
                                    }
                                }

                                else -> View(context)
                            }
                        }
                        else -> View(context)
                    }
                }

                override fun setDataInView(view: View, loadingErrorStateData: LoadingErrorStateData) {
                    (view as? NitroOverlay<NitroOverlayData>)?.apply {
                        when (loadingErrorStateData.apiRequestType) {

                            ApiRequestType.DEFAULT -> {
                                when (loadingErrorStateData.state) {

                                    LoadingErrorState.LOADING -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType =
                                                if (getShimmerLayoutId(loadingErrorStateData.screenType) != null)
                                                    NitroOverlayType.OverlayType.SHIMMER
                                                else NitroOverlayType.OverlayType.PROGRESS_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                            progressBarType = NitroOverlayType.ProgressBarType.DEFAULT
                                            shimmerLayoutID =
                                                getShimmerLayoutId(loadingErrorStateData.screenType) ?: 0
                                        })
                                    }

                                    LoadingErrorState.ERROR -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                            ncvType =
                                                if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentView.TYPE_SOMETHING_WRONG
                                                else  NoContentView.TYPE_NO_INTERNET
                                            ncvRefreshClickListener = OnButtonClickListener {
                                                loadingErrorStateData.refreshClickListener?.onClick(it)
                                            }
                                        })
                                    }

                                    LoadingErrorState.EMPTY -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                            ncvType = NoContentView.TYPE_NO_CONTENT
                                            ncvRefreshClickListener = OnButtonClickListener {
                                                loadingErrorStateData.refreshClickListener?.onClick(it)
                                            }
                                        })
                                    }

                                    LoadingErrorState.NONE -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NONE
                                            sizeType = NitroOverlayType.OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        })
                                    }

                                    else -> {}
                                }
                            }

                            ApiRequestType.PAGINATED -> {
                                when (loadingErrorStateData.state) {

                                    LoadingErrorState.LOADING -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.PROGRESS_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            progressBarType = NitroOverlayType.ProgressBarType.MINI
                                        })
                                    }

                                    LoadingErrorState.ERROR -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            noContentViewData = NoContentViewData(
                                                if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentView.TYPE_SOMETHING_WRONG
                                                else NoContentView.TYPE_NO_INTERNET
                                            )
                                            ncvRefreshClickListener = OnButtonClickListener {
                                                loadingErrorStateData.refreshClickListener?.onClick(it)
                                            }
                                        })
                                    }

                                    LoadingErrorState.EMPTY -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NO_CONTENT_VIEW
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                            ncvType = NoContentView.TYPE_NO_CONTENT
                                            ncvRefreshClickListener = OnButtonClickListener {
                                                loadingErrorStateData.refreshClickListener?.onClick(it)
                                            }
                                        })
                                    }

                                    LoadingErrorState.NONE -> {
                                        setItem(NitroOverlayData().apply {
                                            overlayType = NitroOverlayType.OverlayType.NONE
                                            sizeType = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM
                                        })
                                    }

                                    else -> {}
                                }
                            }

                            else -> {}
                        }
                    }
                }
                private fun getShimmerLayoutId(screenType: ScreenType): Int? {
                    return when (screenType) {
                       // ScreenType.PRODUCT_LISTING -> BR.layout.shimmer_qd_plp
                        else -> null
                    }
                }
                override fun fetchCurrentAddress(): UserAddress {
                    TODO("Not yet implemented")
                }

                override fun openAddressAdditionAndSelectionScreen(activity: Activity) {
                    SearchAddressActivity.startActivity(
                        activity,
                        AddressUtils.getSearchActivityConfig(),
                        requestCode = SearchAddressActivity.QUICK_DELIVERY_REQUEST_CODE
                    )
                }

                override fun openAddressAdditionAndSelectionScreen(
                    activity: Activity,
                    addressSelectionType: AddressSelectionType
                ) {
                    SearchAddressActivity.startActivity(
                        activity,
                        AddressUtils.getSearchActivityConfig(addressSelectionType),
                        requestCode = SearchAddressActivity.QUICK_DELIVERY_REQUEST_CODE
                    )
                }

                override fun openSupportChatScreen(
                    context: Context?,
                    type: String?,
                    source: String?,
                    orderId: String?
                ) {
                    Intent(context, CustomerSupportActivity::class.java).apply {
                        this.putExtra(CommonLib.BundleConstants.ORDER_ID, orderId)
                        startActivity(this)
                    }
                }

                override fun addAerobar(
                    aerobartitle: String,
                    deeplink: String,
                    aerobarId: String,
                    shouldShowCrossIcon: Boolean
                ) {
                    TODO("Not yet implemented")
                }

            }
        )
        initNetworkKit(this)
        initLocationAndAddress()
        initialiseZomatoChatSDK()

//        Should be called at the end
        stopTraceForOnCreate()
    }

    private fun initialiseZomatoChatSDK() {
        ZImageLoader.initialise(this)
        Jumbo.initialize(JumboAppCommunicatorImpl(applicationContext))
        if (!Jumbo.isSessionValid()) {
            Jumbo.updateSessionId()
            Jumbo.scheduleJumboSyncService(Constants.JUMBO_SYNC_DURATION)
        }
        ResourceUtils.initialize(this)
        ChatSdk.initialize(this, ZomatoChatSdkImpl())
        HttpManager.useZomatoClient = false
    }

    private fun initLocationAndAddress() {
        AddressAndLocationHelper.initLocationAndAddress(
            LocationDetails(
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble(),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, "")
            ),
            UserAddress(
                addressId = PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID,
                    CartConstants.NO_ADDRESS_ID
                ).toInt(),
                location = LocationDetails(
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0").toDouble(),
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0").toDouble(),
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS, "")
                ),
                label = PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.ADDRESS_LABEL,
                    CartConstants.NO_ADDRESS_LABEL
                ),
                addressLineFirst = PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST,
                    null
                )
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