package com.grofers.customerapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.os.Process
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager.startTrace
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager.stopTrace
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.timber.DebugTree
import com.blinkit.blinkitCommonsKit.base.timber.LoggerTree
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.models.ApiParams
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
import com.google.gson.JsonElement
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.AnalyticsInitConstants
import com.grofers.blinkitanalytics.base.init.AnalyticsInitModel
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLib
import com.grofers.customerapp.analyticsclient.appsflyer.AppsFlyerClient
import com.grofers.customerapp.analyticsclient.clevertap.ClevertapClient
import com.grofers.customerapp.analyticsclient.firebase.FirebaseClient
import com.grofers.customerapp.analyticsclient.jumbo.JumboClient
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.base.fcm.ClevertapManager
import com.grofers.customerapp.common.BlinkitDatabaseManager
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.deviceInfo.KarmaSdkBridgeImpl
import com.grofers.customerapp.common.helpers.DbMigrationHelper
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.location.DeviceLocation
import com.grofers.customerapp.common.logoutCall.AppLogout
import com.grofers.customerapp.devoptions.LeakCanaryInitializer
import com.grofers.customerapp.network.BlinkitNetworkKit
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarApiData
import com.grofers.customerapp.ui.aerobar.AeroBarData
import com.grofers.customerapp.ui.nitroerroroverlay.NitroOverlayHelper
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.JumboAppCommunicatorImpl
import com.grofers.customerapp.ui.screens.support.utils.ZomatoChatSdkImpl
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.uikit.PaymentSdkCommunicatorImpl
import com.grofers.customerapp.uikit.initialize
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.appupdateutil.InAppUpdateHandler
import com.grofers.customerapp.utils.appupdateutil.InAppUpdateUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.init.ApiExceptionData
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.InitModel
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.SdkInitListener
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.ui.customViews.aerobar.AerobarData
import com.grofers.quickdelivery.ui.pagetransformer.UniversalPageTransformer
import com.grofers.quickdelivery.ui.screens.feed.models.FeedResponse
import com.library.zomato.jumbo2.Jumbo
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.commons.common.NetworkCommunicator
import com.zomato.commons.helpers.BasePreferencesManager
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.HttpManager
import com.zomato.commons.network.NetworkConfig
import com.zomato.karma.KarmaSdk
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.zimageloader.ZImageLoader
import dagger.hilt.EntryPoint
import dagger.hilt.EntryPoints
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CookieJar
import okhttp3.HttpUrl
import payments.zomato.paymentkit.common.PaymentsGlobalStore
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class BlinkitApplication : Application(), Configuration.Provider, NetworkCommunicator {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface HiltWorkerFactoryEntryPoint {
        fun workerFactory(): HiltWorkerFactory
    }

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    @Inject
    lateinit var inAppUpdateHandler: InAppUpdateHandler

    private val quickDeliveryInitModel by lazy {
        InitModel(
            AddressAndLocationHelper.getCurrentLocation(),
            UserDetails(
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
            AnalyticsInitModel(it, advId)
        }
    }

    private val cwKitInitCallback by lazy {
        object : CwKitInitCallback {
            override fun getFetchedFeedData(): CwBasePageResponse? {
                return ConfigCall.mFeedData as? CwBasePageResponse
            }

            override suspend fun getTransformedPage(
                response: JsonElement,
                apiParams: ApiParams
            ): CwBasePageResponse? {
                return UniversalPageTransformer().transformPage(response, apiParams)
            }
        }
    }

    private val quickDeliveryCallback by lazy {
        object : QuickDeliverySDKCallback {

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
                Timber.i(logMessage)
            }

            override fun getFetchedFeedData(): FeedResponse? {
                return ConfigCall.mFeedData as? FeedResponse
            }

            override fun invalidateFeedData() {
                ConfigCall.invalidateFeedData()
            }

            override fun fetchCurrentMerchantId(): Int? {
                return PreferencesManager.get(CommonLib.MERCHANT_ID, null).toIntOrNull()
            }

            override fun requestSdkInitialisation(listener: SdkInitListener) {

            }

            override fun getCompanyId(): String = "7"

            override suspend fun getAccessToken(): String? {
                return PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null)
            }

            override suspend fun fetchAccessToken(): String? {
                AppLogout.logoutUser(false)
                withContext(Dispatchers.Main) {
                    openLoginScreen(applicationContext(), true)
                }
                return null
            }

            override fun isUserLoggedIn(): Boolean? = LoginSignUpUtils.isUserLoggedIn()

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

            override fun requestDeviceLocation(
                activity: Activity,
                locationResultCallback: DeviceLocationResultCallback?,
                locationUpdateType: LocationUpdateType
            ) {
                val locationManager = getSystemService(LOCATION_SERVICE) as? LocationManager?
                if ((PermissionUtils.hasPermission(
                        PermissionUtils.REQUEST_LOCATION, activity
                    )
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

            override fun addAerobar(aerobarData: AerobarData?) {
                val aeroBarData = AeroBarData(AeroBarApiData())
                aerobarData?.aerobar?.getSafely(0)?.let { aerobar ->
                    aeroBarData.apply {
                        image = ZImageData.create(aerobar.image)
                        title = ZTextData.create(ZTextViewType.SEMIBOLD_500, aerobar.title)
                        subtitle = ZTextData.create(ZTextViewType.SEMIBOLD_500, aerobar.subtitle)
                        aerobarId = aerobar.aerobarId
                        button = aerobar.button
                        rightIcon = ZIconData.create(aerobar.rightIcon)
                        clickAction = aerobar.clickAction
                        lottieUrl = aerobar.lottie?.animationData?.url
                        cartId = aerobar.cartId
                        orderId = aerobar.orderId
                        orderState = aerobar.orderState
                        position = aerobar.position
                    }
                }
                AeroBar.pushAeroBarDataToList(mutableListOf(aeroBarData))
            }

            override fun removeAllAerobar() {
                AeroBar.removeAerobarAndNotify()
            }

            override fun openHomeScreen(context: Context?, params: Map<String, Any>) {
                context?.startActivity(Intent(context, HomeActivity::class.java).apply {
                    flags = FLAG_ACTIVITY_NEW_TASK
                    putExtra(CommonLib.BundleConstants.QUERY_PARAMS, HashMap(params))
                })
            }

            override fun openProfileScreen(context: Context?) {
                context?.let {
                    DeeplinkHelper().handleDeeplinkActionData(
                        it,
                        BlinkitPageConstant.PROFILE.toDeeplink()
                    )
                }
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
                return NitroOverlayHelper.setDataInExistingView(
                    view,
                    applicationContext,
                    loadingErrorStateData
                )
            }

            override fun sendAnalyticEvents(eventName: String, properties: Map<String, Any?>?) {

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

            override fun getNonSupportedBlinkitDeeplinks() =
                remoteConfigUtils.nonSupportedBlinkitDeeplinks

            override fun getDisableDeeplinkSupportCheck() =
                remoteConfigUtils.disableDeeplinkSupportCheck

            override fun checkForAppUpdate() {
                inAppUpdateHandler.checkForUpdate(isForceUpdate = false)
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
            initLogger()

            startTracesForPerformanceMonitoring()

            PreferencesManager.init(this)

            BasePreferencesManager.Initialize(this)

            DeviceInfo.getAndroidId()

            initFirebaseRemoteConfig()

            DatabaseManager.init(applicationContext)

            Places.initialize(applicationContext, getString(R.string.maps_api_key))

            disableNightModeAppWide()

            initialize(applicationContext as Application)
            ResourceUtils.initialize(applicationContext)

            initLocationAndAddress()

            /* Preferences to be initialized before quick delivery lib init, since it initialized payments sdk
            which reads values like phone number, etc from preferences */
            initQuickDelivery()
            QuickDeliveryLib.quickDeliveryProvider(quickDeliveryInitModel, quickDeliveryCallback)
//            Network kit init to be done after interceptors have been setup in quick delivery lib init
            initNetworkKit(this)
//            Work manager init to be done after network kit init is done because this inits Device info which in turn required network kit
            WorkManager.initialize(this, workManagerConfiguration)
            PaymentsGlobalStore.initCommunicator(PaymentSdkCommunicatorImpl())

            CWUiKitInitializer.init(applicationContext, cwKitInitCallback)
            fetchFirebaseInstanceId()
            BlinkitAnalyticsLib.addHostClients(
                listOf(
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

            initLeakCanary()
        }
    }

    private fun initLogger() {
        if (BuildConfig.DEBUG) {
            Timber.plant(LoggerTree(), DebugTree())
        } else {
            Timber.plant(LoggerTree())
        }
    }

    private fun initLeakCanary() {
        if (BuildConfig.DEBUG) {
            LeakCanaryInitializer.configureLeakCanary()
        }
    }

    private fun initQuickDelivery() {
        QuickDeliveryLib.init(applicationContext)
        initBlinkitCommonsKit()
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
    }

    @SuppressLint("ZCrashLoggerLogUsage")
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
            ZCrashLogger.logAndPrintException(Throwable("isMainProcess: ${e.message}"))
        }
        return false
    }

    private fun initialiseThirdPartyLibs() {
        BaseFcmService.initFcm(this)
        ClevertapManager.init(this, remoteConfigUtils)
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
                    Timber.e(Throwable("userPsuedoId is null"))
                }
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
        BlinkitNetworkKit.initialize(appContext, NetworkConfig(NetworkPreferences.create()))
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

    override fun getComponentName(): String = NetworkConstants.HeaderValues.APP_CLIENT_VALUE

    override fun getCountryId(): Int = 0
    override fun getIsCharlesProxyEnabled(): Boolean = BuildConfig.DEBUG

    override fun getLatitudeForHeaders(): Double =
        AddressAndLocationHelper.getCurrentLocation().latitude

    override fun getLoginCookieJar(): CookieJar? = null

    override fun getLongitudeForHeaders(): Double =
        AddressAndLocationHelper.getCurrentLocation().longitude

    override fun getPageName(url: HttpUrl): String = ""

    override fun getRuntimeHeaders(): HashMap<String, String>? = null

    override fun openLogin(context: Context, bundle: Bundle, source: String) {

    }

    override fun openLogin(source: String) {

    }

    override fun reInitNetworkKit() {
        BlinkitNetworkKit.initialize(this, NetworkConfig(NetworkPreferences.create()))
    }

}