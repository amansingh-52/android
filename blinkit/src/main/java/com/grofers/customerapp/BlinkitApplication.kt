package com.grofers.customerapp

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Process
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.clevertap.android.sdk.ActivityLifecycleCallback
import com.google.android.libraries.places.api.Places
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.base.fcm.ClevertapManager
import com.grofers.customerapp.common.BlinkitDatabaseManager
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.DbMigrationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.startTrace
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.stopTrace
import com.grofers.customerapp.network.BlinkitNetworkKit
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.network.NetworkPreferences
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarApiData
import com.grofers.customerapp.ui.aerobar.AeroBarData
import com.grofers.customerapp.ui.nitroerroroverlay.NitroOverlay
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.JumboAppCommunicatorImpl
import com.grofers.customerapp.ui.screens.support.utils.ZomatoChatSdkImpl
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.uikit.initialize
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.ApiRequestType
import com.grofers.quickdelivery.base.ScreenType
import com.grofers.quickdelivery.base.init.AddressSelectionType
import com.grofers.quickdelivery.base.init.ApiExceptionData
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
import com.grofers.quickdelivery.common.preferences.PreferencesManager.CART_ID
import com.grofers.quickdelivery.ui.screens.cart.utils.CartConstants
import com.library.zomato.jumbo2.Jumbo
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.HttpManager
import com.zomato.commons.network.NetworkConfig
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.zimageloader.ZImageLoader
import dagger.hilt.android.HiltAndroidApp
import io.branch.referral.Branch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BlinkitApplication : Application(), Configuration.Provider {

    private val TAG: String = BlinkitApplication::class.java.simpleName

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private val quickDeliveryInitModel by lazy {
        InitModel(
            PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null),
            AddressAndLocationHelper.getCurrentLocation(),
            UserDetails(
                PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).toString(),
                ContactDetails(
                    PreferencesManager.get(CommonLib.SharedPrefsKeys.USER_PHONE, ""),
                    ""
                ),
                PreferencesManager.get(CommonLib.SharedPrefsKeys.USER_NAME, "")
            ),
            null,
            HostAppType.BLINKIT,
            AddressAndLocationHelper.getCurrentAddress(),
            getClientRequestKey()
        )
    }

    private val quickDeliveryCallback by lazy {
        object : QuickDeliverySDKCallback {
            override fun onFeedActivityResume(activity: FragmentActivity) {
//                TODO("Not yet implemented")
            }

            override fun logApiException(apiExceptionData: ApiExceptionData) {
                ZCrashLogger.logAndPrintException(Exception("Exception in quick delivery sdk api: \n$apiExceptionData"))
            }

            override suspend fun getAccessToken(): String {
                QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
//                    Todo: Call Logout of blinkit
                return PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null)
            }

            override fun getView(
                context: Context,
                loadingErrorStateData: LoadingErrorStateData
            ): View {
                return when (loadingErrorStateData.apiRequestType) {

                    ApiRequestType.DEFAULT -> {
                        when (loadingErrorStateData.state) {

                            LoadingErrorState.LOADING -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.SHIMMER_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        progressBarSizeType = ProgressBarSizeType.DEFAULT
                                        shimmerLayoutID = getShimmerLayoutId(loadingErrorStateData)
                                        shimmerPhrasesResourceId = R.array.qd_shimmer_phrases_array
                                    })
                                }
                            }

                            LoadingErrorState.ERROR -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        ncvType =
                                            if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                            else NoContentViewType.TYPE_NO_INTERNET
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }
                            }

                            LoadingErrorState.EMPTY -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }
                            }

                            LoadingErrorState.NONE -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NONE
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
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
                                        overlayType = OverlayType.PROGRESS_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        progressBarSizeType = ProgressBarSizeType.MINI
                                    })
                                }
                            }

                            LoadingErrorState.ERROR -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        ncvType =
                                            if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                            else NoContentViewType.TYPE_NO_INTERNET
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }
                            }

                            LoadingErrorState.EMPTY -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }
                            }

                            LoadingErrorState.NONE -> {
                                NitroOverlay<NitroOverlayData>(context).apply {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NONE
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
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
                                        overlayType = OverlayType.SHIMMER_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        progressBarSizeType = ProgressBarSizeType.DEFAULT
                                        shimmerLayoutID =
                                            getShimmerLayoutId(loadingErrorStateData)
                                    })
                                }

                                LoadingErrorState.ERROR -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        ncvType =
                                            if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                            else NoContentViewType.TYPE_NO_INTERNET
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }

                                LoadingErrorState.EMPTY -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                        ncvType = getEmptyNcvType(loadingErrorStateData)
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }

                                LoadingErrorState.NONE -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NONE
                                        overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                    })
                                }

                                else -> {
                                }
                            }
                        }

                        ApiRequestType.PAGINATED -> {
                            when (loadingErrorStateData.state) {

                                LoadingErrorState.LOADING -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.PROGRESS_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        progressBarSizeType = ProgressBarSizeType.MINI
                                    })
                                }

                                LoadingErrorState.ERROR -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        ncvType =
                                            if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                            else NoContentViewType.TYPE_NO_INTERNET
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }

                                LoadingErrorState.EMPTY -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NO_CONTENT_VIEW
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                        ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                                        ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                        ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                            loadingErrorStateData.refreshClickListener?.onClick(it)
                                        }
                                    })
                                }

                                LoadingErrorState.NONE -> {
                                    setItem(NitroOverlayData().apply {
                                        overlayType = OverlayType.NONE
                                        overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                                    })
                                }

                                else -> {
                                }
                            }
                        }

                        else -> {
                        }
                    }
                }
            }

            @NoContentViewType
            private fun getEmptyNcvType(loadingErrorStateData: LoadingErrorStateData): Int {
                return when (loadingErrorStateData.screenType) {
                    ScreenType.ORDER_HISTORY -> NoContentViewType.TYPE_EMPTY_ORDER
                    ScreenType.WALLET -> NoContentViewType.TYPE_EMPTY_WALLET
                    else -> NoContentViewType.TYPE_EMPTY_CONTENT
                }
            }

            private fun getShimmerLayoutId(loadingErrorStateData: LoadingErrorStateData): Int {
                return loadingErrorStateData.shimmerLayoutId ?: R.layout.shimmer_home_order
            }

            override fun fetchCurrentAddress(): UserAddress? {
                return null
            }

            override fun openAddressAdditionAndSelectionScreen(activity: Activity) {
                AddressUtils.openSearchAddressScreenFromDeeplink(activity)
            }

            override fun openAddressAdditionAndSelectionScreen(
                activity: Activity,
                addressSelectionType: AddressSelectionType
            ) {
                AddressUtils.openSearchAddressScreenFromDeeplink(activity, addressSelectionType)
            }

            override fun openSupportChatScreen(
                context: Context?,
                type: String?,
                source: String?,
                orderId: String?
            ) {
                val intent = Intent(context, CustomerSupportActivity::class.java).apply {
                    this.putExtra(CommonLib.BundleConstants.ORDER_ID, orderId)
                }
                intent.addFlags(FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }

            override fun addAerobar(
                aerobartitle: String,
                deeplink: String,
                aerobarId: String,
                shouldShowCrossIcon: Boolean,
                orderId: String?
            ) {
                val cartId = deeplink.toUri().getQueryParameter(CART_ID)
                val aeroBarData = AeroBarData(AeroBarApiData())
                aeroBarData.title =
                    ZTextData.create(
                        ZTextViewType.MEDIUM_300,
                        text = AtomicUiKit.getString(R.string.your_order) + orderId
                    )
                aeroBarData.subtitle =
                    ZTextData.create(ZTextViewType.REGULAR_200, text = aerobartitle)
                aeroBarData.aerobarId = aerobarId
                aeroBarData.image = ZImageData.create(
                    ImageData(
                        text = "http://cdn.grofers.com/assets/ui/live_order/order_summary_blinkit.png"
                    )
                )
                if (shouldShowCrossIcon) {
                    aeroBarData.rightIcon = ZIconData.create(
                        IconData(
                            _code = ResourceUtils.getString(com.grofers.quickdelivery.R.string.qd_close_icon),
                            size = com.zomato.ui.lib.R.dimen.size14,
                            color = ColorData(ColorName.GREY, VariationType.VARIATION_800)
                        )
                    )
                }
                aeroBarData.button = ButtonData().apply { text = "view" }
                aeroBarData.cartId = cartId
                AeroBar.pushAeroBarDataToList(mutableListOf(aeroBarData))
            }

            override fun removeAllAerobar() {
                AeroBar.removeAerobars()
            }

            override fun openLoginScreen(context: Context?) {
                context?.startActivity(Intent(context, ActivityLogin::class.java).apply {
                    putExtra(CommonLib.BundleConstants.SOURCE, LoginEntrySource.OTHERS)
                })
            }

            override fun openAboutUsScreen(context: Context?) {
                context?.let {
                    DeeplinkHelper().handleDeeplinkActionData(
                        it,
                        BlinkitPageConstant.ABOUT_US.toDeeplink()
                    )
                }
            }
        }
    }

    init {
        instance = this
    }

    override fun getWorkManagerConfiguration(): Configuration = Configuration.Builder()
        .setWorkerFactory(workerFactory)
        .build()

    override fun onCreate() {
        if (isMainProcess()) {
            ActivityLifecycleCallback.register(this)
            super.onCreate()

            ZCrashLogger.initCrashlytics(true)
            startTracesForPerformanceMonitoring()

            initFirebaseRemoteConfig()

            PreferencesManager.init(this)
            DatabaseManager.init(applicationContext)

            Places.initialize(applicationContext, getString(R.string.maps_api_key))

            WorkManager.initialize(this, workManagerConfiguration)

            disableNightModeAppWide()

            initialize(applicationContext as Application)
            ResourceUtils.initialize(applicationContext)

            initLocationAndAddress()
            initNetworkKit(this)

            QuickDeliveryLib.init(applicationContext)
            QuickDeliveryLib.quickDeliveryProvider(quickDeliveryInitModel, quickDeliveryCallback)

            initDatabaseDataPrePopulation()

            ZImageLoader.initialise(this)

            initialiseThirdPartyLibs()
            initialiseZomatoChatSDK()

            // Should be called at the end
            stopTraceForOnCreate()
        }
    }

    private fun isMainProcess(): Boolean {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val processInfoList = am.runningAppProcesses
        val mainProcessName = packageName
        val myPid = Process.myPid()
        for (info in processInfoList) {
            if (info.pid == myPid && mainProcessName == info.processName) {
                return true
            }
        }
        return false
    }

    private fun initialiseThirdPartyLibs() {
        BaseFcmService.initFcm(this)
        ClevertapManager.init(this, remoteConfigUtils)
        initBranch()
    }

    private fun initBranch() {
        Branch.expectDelayedSessionInitialization(true)
        // Branch logging for debugging
        Branch.enableLogging()
        // Branch object initialization
        Branch.getAutoInstance(this)
    }

    private fun initialiseZomatoChatSDK() {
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
                addressId = PreferencesManager.getInt(
                    CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID,
                    CartConstants.NO_ADDRESS_ID.toInt()
                ),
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
        startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE)
        startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER)
        startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
    }

    private fun stopTraceForOnCreate() {
        stopTrace(PerformanceTracesConstants.APPLICATION_ON_CREATE)
    }

    private fun initNetworkKit(appContext: Context) {
        BlinkitNetworkKit.initialize(appContext, NetworkConfig(NetworkPreferences()))
    }

    /**
     * Force disable Night mode across the app. Even if users have selected the night mode theme in their devices
     */
    private fun disableNightModeAppWide() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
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

    private fun initDatabaseDataPrePopulation() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!PreferencesManager.getBoolean(
                    CommonLib.SharedPrefsKeys.PRELOADED_CART_SYNCED,
                    false
                )
            ) {
                BlinkitDatabaseManager.getAllCartItems().collect { cartItems ->
                    if (cartItems.isNotEmpty()) {
                        QuickDeliveryLib.getQuickDeliveryCommunicator()
                            .provideInitialCartData(
                                DbMigrationHelper.transformCartData(cartItems),
                                ::clearCartDB
                            )
                    }
                }
            }

        }
    }

    private fun clearCartDB(isOperationSuccessful: Boolean) {
        if (isOperationSuccessful) {
            BlinkitDatabaseManager.deleteCartData()
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.PRELOADED_CART_SYNCED, true)
        }
    }

    companion object {
        private const val KEY_PART_1 = "4e9f0f83-"
        private const val KEY_PART_2 = "b674-dee4"
        private const val KEY_PART_3 = "-9027-"
        private const val KEY_PART_4 = "33b046cbf6f0"

        private var instance: BlinkitApplication? = null

        fun applicationContext(): Context? {
            return instance?.applicationContext
        }
    }
}