package com.grofers.customerapp

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Process
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.tracking.ClientCustomAttributes
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.init.interfaces.BlinkitCommonsKitCallback
import com.blinkit.blinkitCommonsKit.models.LocationDetails
import com.blinkit.blinkitCommonsKit.models.UserAddress
import com.blinkit.blinkitCommonsKit.network.NetworkPreferences
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorStateData
import com.blinkit.blinkitCommonsKit.utils.NetworkLoggingUtil
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.blinkit.blinkitCommonsKit.utils.hostapp.models.AppVersion
import com.blinkit.blinkitCommonsKit.utils.hostapp.models.HostAppConstants
import com.blinkit.commonWidgetizedUiKit.base.models.page.response.CwBasePageResponse
import com.blinkit.commonWidgetizedUiKit.init.CWUiKitInitializer
import com.blinkit.commonWidgetizedUiKit.init.CwKitInitCallback
import com.clevertap.android.sdk.ActivityLifecycleCallback
import com.google.android.libraries.places.api.Places
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.AnalyticsHostAppConstants
import com.grofers.blinkitanalytics.base.init.AnalyticsInitConstants
import com.grofers.blinkitanalytics.base.init.AnalyticsInitModel
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLib
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.customerapp.analyticsclient.appsflyer.AppsFlyerClient
import com.grofers.customerapp.analyticsclient.branch.BranchClient
import com.grofers.customerapp.analyticsclient.clevertap.ClevertapClient
import com.grofers.customerapp.analyticsclient.firebase.FirebaseClient
import com.grofers.customerapp.analyticsclient.jumbo.JumboClient
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.base.fcm.ClevertapManager
import com.grofers.customerapp.common.BlinkitDatabaseManager
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.deviceInfo.KarmaSdkBridgeImpl
import com.grofers.customerapp.common.helpers.DbMigrationHelper
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.logoutCall.AppLogout
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.startTrace
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager.stopTrace
import com.grofers.customerapp.network.BlinkitNetworkKit
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarApiData
import com.grofers.customerapp.ui.aerobar.AeroBarData
import com.grofers.customerapp.ui.nitroerroroverlay.NitroOverlayHelper
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.JumboAppCommunicatorImpl
import com.grofers.customerapp.ui.screens.support.utils.ZomatoChatSdkImpl
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.uikit.initialize
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.QuickDeliveryLoggerInterceptors
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.action.blinkitaction.deserializer.BlinkitActionDeserializerDataClassProvider
import com.grofers.quickdelivery.base.init.ApiExceptionData
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.InitModel
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.RenderedPage
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.QuickDeliveryAnalyticsHelper
import com.grofers.quickdelivery.common.preferences.PreferencesManagerHelper.CART_ID
import com.grofers.quickdelivery.service.store.cart.modifier.CartStateModifier
import com.grofers.quickdelivery.ui.screens.feed.models.FeedResponse
import com.library.zomato.jumbo2.Jumbo
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.commons.helpers.BasePreferencesManager
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.HttpManager
import com.zomato.commons.network.NetworkConfig
import com.zomato.karma.KarmaSdk
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.zimageloader.ZImageLoader
import dagger.hilt.EntryPoint
import dagger.hilt.EntryPoints
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import io.branch.referral.Branch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import javax.inject.Inject

@HiltAndroidApp
class BlinkitApplication : Application(), Configuration.Provider {

    private val TAG: String = BlinkitApplication::class.java.simpleName

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface HiltWorkerFactoryEntryPoint {
        fun workerFactory(): HiltWorkerFactory
    }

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
            AddressAndLocationHelper.getCurrentAddress(),
        )
    }

    private fun getAnalyticsConfigExpiryTime(): Long? {
        val expiryTime: Long? = if (::remoteConfigUtils.isInitialized) {
            remoteConfigUtils.analyticsConfigCacheExpiryMillis
        } else {
            AnalyticsInitConstants.defaultConfigExpiryTime
        }
        return expiryTime
    }

    private val analyticsInitModel by lazy {
        var advId: String? = null
         DeviceInfo.getAdvertisingId()?.let {
             when {
                 it != DeviceInfo.DEFAULT -> advId = it
             }
         }
        getAnalyticsConfigExpiryTime()?.let {
            AnalyticsInitModel(
                it,
                AnalyticsHostAppConstants(BuildConfig.VERSION_NAME, BuildConfig.RN_BUNDLE_VERSION_NAME, getHostAppFlavor().flavor),
                advId
            )
        }
    }

    private val cwKitInitCallback by lazy {
        object : CwKitInitCallback {
            override fun getFetchedFeedData(): CwBasePageResponse? {
                return ConfigCall.cwFeedData
            }
        }
    }

    private val quickDeliveryCallback by lazy {
        object : QuickDeliverySDKCallback {
            override fun onFeedActivityResume(activity: FragmentActivity) {
                TODO("Not yet implemented")
            }

            override fun logApiException(apiExceptionData: ApiExceptionData) {
                val map = hashMapOf<String, Any?>()
                map.putAll(apiExceptionData.params)
                map[com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME] = "Http Error"
                map["message"] = apiExceptionData.throwable?.stackTraceToString()
                    ?: AnalyticsDefaultValue.STRING.value
                InteractionAnalytics.trackAction(map)
                val logMessage = String.format(
                    "%s | %s | %s",
                    "NETWORK ERROR",
                    apiExceptionData.params[NetworkLoggingUtil.STATUS_CODE],
                    apiExceptionData.params["endpoint"]
                )
                ZCrashLogger.logMessage(logMessage)
            }

            override fun getFetchedFeedData(): FeedResponse? {
                return ConfigCall.mFeedData
            }

            override fun invalidateFeedData() {
                ConfigCall.invalidateFeedData()
            }

            override fun fetchCurrentMerchantId(): Int? {
                return PreferencesManager.get(CommonLib.MERCHANT_ID, null).toIntOrNull()
            }

            override suspend fun getAccessToken(): String? {
                AppLogout.logoutUser(false)
                withContext(Dispatchers.Main) {
                    openLoginScreen(applicationContext(), true)
                }
                return null
            }

            override fun fetchCurrentAddress(): UserAddress? {
                return null
            }

            override fun openAddressAdditionAndSelectionScreen(context: Context) {
                AddressUtils.openSearchAddressScreenFromDeeplink(context)
            }

            override fun openAddressAdditionAndSelectionScreen(
                context: Context,
                addressSelectionType: AddressSelectionType
            ) {
                AddressUtils.openSearchAddressScreenFromDeeplink(context, addressSelectionType)
            }

            override fun onPageRenderingCompleted(renderedPage: RenderedPage) {
                if (renderedPage === RenderedPage.FEED) {
                    stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER)
                }
            }

            override fun requestDeviceLocation(
                activity: Activity,
                locationResultCallback: DeviceLocationResultCallback?,
                locationUpdateType: LocationUpdateType
            ) {
                val locationManager = getSystemService(LOCATION_SERVICE) as? LocationManager?
                if ((PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, activity)
                            && LocationHelper.isProviderEnabled(locationManager)
                            && ActivityCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED)
                ) {
                    DeviceLocation.fetchDeviceLocation(
                        activity, locationResultCallback,
                        locationUpdateType, null
                    )
                }
            }

            override fun addAerobar(
                aerobartitle: String,
                deeplink: String,
                aerobarId: String,
                shouldShowCrossIcon: Boolean,
                orderId: String?,
                extOrderId: String?,
            ) {
                val cartId = deeplink.toUri().getQueryParameter(CART_ID)
                val aeroBarData = AeroBarData(AeroBarApiData())
                aeroBarData.title =
                    ZTextData.create(
                        ZTextViewType.MEDIUM_300,
                        text = AtomicUiKit.getString(R.string.your_order) + extOrderId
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
                aeroBarData.orderId = orderId
                AeroBar.pushAeroBarDataToList(mutableListOf(aeroBarData))
            }

            override fun removeAllAerobar() {
                AeroBar.removeAerobars()
            }

            override fun openProfileScreen(context: Context?) {
                context?.let {
                    DeeplinkHelper().handleDeeplinkActionData(
                        it,
                        BlinkitPageConstant.PROFILE.toDeeplink()
                    )
                }
            }

            override fun openLoginScreen(context: Context?, accessTokenRefresh: Boolean) {
                var source = LoginEntrySource.OTHERS
                if (accessTokenRefresh) {
                    source = LoginEntrySource.ACCESS_TOKEN
                }
                context?.startActivity(Intent(context, ActivityLogin::class.java).apply {
                    flags = FLAG_ACTIVITY_NEW_TASK
                    putExtra(CommonLib.BundleConstants.SOURCE, source)
                })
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

            override fun openAboutUsScreen(context: Context?) {
                context?.let {
                    DeeplinkHelper().handleDeeplinkActionData(
                        it,
                        BlinkitPageConstant.ABOUT_US.toDeeplink()
                    )
                }
            }

            override fun openExternalDeeplink(context: Context?, webUrl: String?) {
                if (context != null && webUrl != null) {
                    ChromeCustomTab.openCustomTab(
                        webUrl,
                        context,
                        remoteConfigUtils = remoteConfigUtils
                    )
                }
            }
        }
    }

    init {
        instance = this
    }

    override fun getWorkManagerConfiguration(): Configuration = Configuration.Builder()
        .setExecutor(Dispatchers.Default.asExecutor())
        .setWorkerFactory(
            EntryPoints.get(this, HiltWorkerFactoryEntryPoint::class.java).workerFactory()
        )
        .setTaskExecutor(Dispatchers.Default.asExecutor())
        .build()

    override fun onCreate() {
        if (isMainProcess()) {
            ActivityLifecycleCallback.register(this)
            super.onCreate()

            remoteConfigUtils.init()

            ZCrashLogger.initCrashlytics(true)

            startTracesForPerformanceMonitoring()

            initBlinkitCommonsKit()

            GlobalAppStore.initStore()

            PreferencesManager.init(this)

            BasePreferencesManager.Initialize(this)

            DeviceInfo.getAndroidId()

            initNetworkKit(this)

            initFirebaseRemoteConfig()

            DatabaseManager.init(applicationContext)

            Places.initialize(applicationContext, getString(R.string.maps_api_key))

            WorkManager.initialize(this, workManagerConfiguration)

            disableNightModeAppWide()

            initialize(applicationContext as Application)
            ResourceUtils.initialize(applicationContext)

            initLocationAndAddress()

            QuickDeliveryLib.init(applicationContext)
            QuickDeliveryLib.quickDeliveryProvider(quickDeliveryInitModel, quickDeliveryCallback)
            BlinkitAnalyticsLib.init(applicationContext)
            CWUiKitInitializer.init(applicationContext, cwKitInitCallback)
            fetchFirebaseInstanceId()
            BlinkitAnalyticsLib.addHostClients(
                listOf(
                    BranchClient(applicationContext),
                    JumboClient(),
                    FirebaseClient(applicationContext),
                    AppsFlyerClient(applicationContext),
                    ClevertapClient(applicationContext)
                )
            )
            analyticsInitModel?.let { BlinkitAnalyticsLib.analyticsModelProvider(it) }

            initDatabaseDataPrePopulation()

            setCrashlyticsKeys()

            ZImageLoader.initialise(this)

            initialiseThirdPartyLibs()
            initialiseZomatoChatSDK()

            // Should be called at the end
            stopTraceForOnCreate()

            initKarmaSdk()
        }
    }

    private fun getHostAppFlavor(): HostAppFlavor {
        return HostAppFlavor.getHostAppFlavorFromValue(BuildConfig.FLAVOR)
    }

    private fun initBlinkitCommonsKit() {
        HostAppHelper.setHostAppConstants(
            HostAppConstants(
                HostAppType.BLINKIT,
                getHostAppFlavor(),
                getClientRequestKey(),
                AppVersion(BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME),
                AppVersion(BuildConfig.RN_BUNDLE_VERSION_CODE, BuildConfig.RN_BUNDLE_VERSION_NAME),
                BuildConfig.VERSION_CODE_API
            )
        )

        BlinkitCommonsKitInit.addActionDataClasses(BlinkitActionDeserializerDataClassProvider.getActionDataClasses())

        BlinkitCommonsKitInit.provideApplicationContext(this.applicationContext)

        BlinkitCommonsKitInit.provideStaticStateModifiers(setOf(CartStateModifier()))

        val interceptors = mutableListOf<Interceptor>()
        interceptors.add(QuickDeliveryLoggerInterceptors())
        BlinkitCommonsKitInit.provideNetworkInterceptors(interceptors)

        BlinkitCommonsKitInit.provideBlinkitCommonsKitCallback(object : BlinkitCommonsKitCallback {
            override fun performActions(context: Context?, actions: List<ActionItemData>?) {
                ActionManager.performActions(context, actions)
            }

            override fun getClientCustomAttributes(clientCustomAttributes: List<ClientCustomAttributes>?): HashMap<String, Any?>? {
                return QuickDeliveryAnalyticsHelper.getClientCustomAttributes(clientCustomAttributes)
            }

            override fun openLocationChangeBottomSheet(
                context: Context,
                addressSelectionType: AddressSelectionType?
            ) {
                addressSelectionType?.let {
                    QuickDeliveryLib.quickDeliverySDKCallback?.openAddressAdditionAndSelectionScreen(
                        context,
                        it
                    )
                } ?: run {
                    QuickDeliveryLib.quickDeliverySDKCallback?.openAddressAdditionAndSelectionScreen(
                        context
                    )
                }
            }

            override suspend fun getAccessToken(): String? {
                return QuickDeliveryLib.quickDeliverySDKCallback?.getAccessToken()
            }

            override fun getView(
                context: Context,
                loadingErrorStateData: LoadingErrorStateData
            ): View {
                return NitroOverlayHelper.getLoadingErrorView(
                    context,
                    applicationContext,
                    loadingErrorStateData
                )
            }

            override fun setDataInView(view: View, loadingErrorStateData: LoadingErrorStateData) {
                NitroOverlayHelper.setDataInExistingView(
                    view,
                    applicationContext,
                    loadingErrorStateData
                )
            }
        })
    }

    private fun isMainProcess(): Boolean {
        try {
            (getSystemService(ACTIVITY_SERVICE) as? ActivityManager)?.let {
                val processInfoList = it.runningAppProcesses
                val mainProcessName = packageName
                val processId = Process.myPid()
                for (info in processInfoList) {
                    if (info.pid == processId && mainProcessName == info.processName) {
                        return true
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "isMainProcess: ${e.message}", CommonLib.Priority.HIGH)
        }
        return false
    }

    private fun initialiseThirdPartyLibs() {
        BaseFcmService.initFcm(this)
        ClevertapManager.init(this, remoteConfigUtils)
        initBranch()
    }

    private fun initBranch() {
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

    fun fetchFirebaseInstanceId() {
        FirebaseAnalytics.getInstance(applicationContext).appInstanceId.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userPsuedoId = task.result
                var firebaseAppInstanceId: String? =
                    PreferencesManager.get(Constants.FIREBASE_APP_INSTANCE_ID, "")
                userPsuedoId?.let {
                    if (firebaseAppInstanceId != userPsuedoId) {
                        firebaseAppInstanceId = userPsuedoId
                        PreferencesManager.putString(
                            Constants.FIREBASE_APP_INSTANCE_ID,
                            userPsuedoId
                        )
                    }
                } ?: run {
                    ZCrashLogger.logAndPrintException(Throwable("userPsuedoId is null"))
                }
                BlinkitAnalyticsLibCommunicatorImpl.onFrontendAttributesChanged(
                    hashMapOf(
                        Pair(
                            Constants.FIREBASE_APP_INSTANCE_ID,
                            firebaseAppInstanceId
                        )
                    )
                )
            }
        }
    }

    private fun initLocationAndAddress() {
        AddressAndLocationHelper.initLocationAndAddress(
            LocationDetails(
                LocationHelper.getCurrentLat().toDoubleOrNull() ?: 0.0,
                LocationHelper.getCurrentLong().toDoubleOrNull() ?: 0.0,
                LocationHelper.getCurrentAddress()
            ),
            UserAddress(
                addressId = LocationHelper.getCurrentAddressId(),
                location = LocationDetails(
                    LocationHelper.getCurrentLat().toDoubleOrNull() ?: 0.0,
                    LocationHelper.getCurrentLong().toDoubleOrNull() ?: 0.0,
                    LocationHelper.getCurrentAddress()
                ),
                label = LocationHelper.getAddressLabel(),
                addressLineFirst = PreferencesManager.get(
                    CommonLib.SharedPrefsKeys.ADDRESS_LINE_FIRST,
                    null
                ),
                recepientName = LocationHelper.getRecipientsName()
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

    private fun initKarmaSdk() {
        if (remoteConfigUtils.isKarmaSdkEnabled) {
            KarmaSdk.initialise(KarmaSdkBridgeImpl())
        }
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

    private fun setCrashlyticsKeys() {
        var userId: String? = null
        PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).let {
            if (it != 0L) {
                userId = it.toString()
            }
        }
        val deviceId = PreferencesManager.get(
            com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.DeviceInfoConstants.ANDROID_ID,
            NetworkConstants.HeaderValues.DEFAULT_VALUE
        )
        ZCrashLogger.setString(CommonLib.SharedPrefsKeys.USER_ID, userId)
        ZCrashLogger.setString(
            com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.DeviceInfoConstants.ANDROID_ID,
            deviceId
        );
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