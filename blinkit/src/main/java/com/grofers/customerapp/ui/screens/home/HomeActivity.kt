package com.grofers.customerapp.ui.screens.home

import android.Manifest
import android.animation.Animator
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.util.Supplier
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkResult
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.address.models.locationPicker.LocationInfo
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsCode.common.models.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IPermissionRequestHandler
import com.blinkit.blinkitCommonsKit.base.constants.RenderedPage
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTraceAttributes
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.interaction.PageRenderingLifecycleCallback
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys.NOTIFICATION_PERMISSION_STATE
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.PromptType
import com.blinkit.blinkitCommonsKit.models.QdStatusBarConfig
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.blinkit.blinkitCommonsKit.utils.ActivityWindowUtil.resetStatusBar
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.NotificationPermissionState
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.AppPermissionHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.BasePermissionRequester
import com.blinkit.commonWidgetizedUiKit.base.models.page.response.success.pagelevel.CwPageLevelToolBarConfig
import com.blinkit.commonWidgetizedUiKit.ui.data.DEFAULT
import com.blinkit.commonWidgetizedUiKit.ui.data.FULL_SCREEN
import com.blinkit.commonWidgetizedUiKit.ui.data.utils.InfoStripDataHolder
import com.blinkit.commonWidgetizedUiKit.ui.updateStatusBarColor
import com.blinkit.commonWidgetizedUiKit.ui.view.models.ToolBarconfigListener
import com.blinkit.commonWidgetizedUiKit.ui.viewmodel.CommonWidgetizedSharedViewModel
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.AcquisitionModel
import com.grofers.blinkitanalytics.identification.model.SessionLaunchModel
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.deeplink.DeeplinkSourceManager
import com.grofers.customerapp.base.deeplink.DeeplinkUtils
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys.APP_LAUNCH_TO_FEED_RENDER_COUNT
import com.grofers.customerapp.common.DeeplinkException
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.isAppFlyersLink
import com.grofers.customerapp.common.isBranchAppLink
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarHelper
import com.grofers.customerapp.ui.aerobar.AeroBarObservable
import com.grofers.customerapp.ui.aerobar.AerobarLayoutListener
import com.grofers.customerapp.ui.bottomnavbar.adapters.HomeFragmentStateAdapter
import com.grofers.customerapp.ui.bottomnavbar.interactors.IBottomNavBarInteractor
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabClickedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabReselectedListener
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSelectedListener
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.interfaces.ILoginInteractor
import com.grofers.customerapp.ui.screens.login.interfaces.ILogoutInteractor
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.profile.utils.ProfileBanner
import com.grofers.customerapp.ui.screens.profile.views.ProfileActivity
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.customerapp.ui.screens.support.utils.Constants.INTENT_DEEPLINK
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.SplashListener
import com.grofers.customerapp.utils.SplashUtils
import com.grofers.customerapp.utils.appupdateutil.InAppUpdateHandler
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.grofers.quickdelivery.service.store.payment.actions.PaymentFlowActions
import com.grofers.quickdelivery.ui.base.payments.utils.PaymentServiceType
import com.grofers.quickdelivery.ui.customViews.aerobar.CrystalAerobarProvider
import com.grofers.quickdelivery.ui.screens.feed.views.FeedFragment
import com.zomato.android.zmediakit.utils.showToast
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.karma.KarmaSdk
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.runSafely
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import com.zomato.ui.lib.data.tab.PageTypeEnum
import com.zomato.ui.lib.utils.SubTabToTabsFragmentCommunicator
import com.zomato.ui.lib.utils.ViewStateListener
import com.zomato.ui.lib.utils.getActivity
import dagger.hilt.android.AndroidEntryPoint
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject
import timber.log.Timber
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlin.collections.HashMap

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity<ActivityHomeBinding>(), IBottomNavBarInteractor,
    OnTabReselectedListener, LocationSelectedListener, AeroBarObservable, ILogoutInteractor,
    SubTabToTabsFragmentCommunicator, ViewStateListener, AerobarLayoutListener,
    ILoginInteractor, InteractionClickHandler, Provider, FeedFragment.FeedCallback,
    GenericActionsCallback, SplashListener, IPermissionRequestHandler,
    PageRenderingLifecycleCallback, ToolBarconfigListener {

    @Inject
    lateinit var inAppUpdateHandler: InAppUpdateHandler

    @Inject
    lateinit var splashUtils: SplashUtils

    private val tagHome: String = HomeActivity::class.java.simpleName
    private var locationManager: LocationManager? = null
    private var selectedAddress: Address? = null
    private var defaultNavigationBarColor = 0
    private var entrySource: LoginEntrySource? = null
    private var homeTabPosition = 0
    private var isAerobarAvailable = false
    private var shouldShowCartStripAndAerobar = true
    private var isFeedShown = false
    private var isFeedRendered = false
    private val localPageId = UUID.randomUUID().toString().hashCode()
    private var currentStatusBarConfig: QdStatusBarConfig? = null
    override val permissionRequester = BasePermissionRequester(this, {}, {})

    private var intentDeeplink: String? = null
    private var processedDeeplink: String? = null
    private val listener = object : OnTabClickedListener {
        override fun onTabClicked(tabData: BottomTabData?) {
            lifecycleScope.launchWhenResumed {
                when (tabData?.title?.toLowerCase(Locale.getDefault())) {
                    PageConstant.ACCOUNT.toLowerCase(Locale.getDefault()) -> {
                        homeViewModel.onAeroBarHidden()
                        binding.aerobarContainer.visibility = View.GONE
                        binding.cartStripContainer.visibility = View.GONE
                    }
                    else -> {
                        if (shouldShowCartStripAndAerobar) {
                            if (isAerobarAvailable) {
                                homeViewModel.onAeroBarShown()
                                binding.aerobarContainer.visibility = View.VISIBLE
                            }
                            binding.cartStripContainer.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    private val homeViewModel by viewModels<HomeViewModel>()

    private val commonWidgetizedSharedViewModel: CommonWidgetizedSharedViewModel by lazy {
        val supplier = Supplier {
            CommonWidgetizedSharedViewModel()
        }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(
                CommonWidgetizedSharedViewModel::class.java,
                supplier
            )
        )[CommonWidgetizedSharedViewModel::class.java]
    }

    private val deviceLocationResultCallback by lazy {
        var fetchConfigState = FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION
        object : DeviceLocationResultCallback {
            override fun gotLocation(location: Location?) {
                super.gotLocation(location)
                if (location != null) {
                    selectedAddress = LocationHelper.getSelectedAddress()
                    LocationHelper.saveAddress(
                        Address(
                            lat = location.latitude,
                            lon = location.longitude
                        )
                    )
                    fetchConfigState = FetchConfigState.APP_LAUNCH_WITH_GPS_ON
                }
                fetchFeedAndConfigs(fetchConfigState, selectedAddress)
            }

            override fun showLoader() {
                if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity)) {
                    homeViewModel.setLoadingOverlay()
                }
            }

            override fun hideLoader() {
                if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity)) {
                    homeViewModel.removeOverlay()
                }
            }

            override fun failed() {
                if (canHandleFragmentTransaction()) {
                    showToast(ResourceUtils.getString(R.string.location_fetch_failed))
                    openAddressBottomSheet()
                }
            }
        }
    }

    private val viewPagerAdapter by lazy { HomeFragmentStateAdapter(this) }

    private val getResultForPhoneVerification =
        registerForActivityResult(StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    putSessionTypeInPerfTrace(AppLaunchType.LOGIN)
                    onLoginSuccess(
                        intent?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
                            ?: FetchConfigState.ONBOARDING_LOGIN
                    )
                }

                else -> {}
            }
        }

    private fun onLoginSuccess(fetchConfigState: FetchConfigState) {
        when {
            LocationHelper.isPreviousLatLonPresent() -> {
                fetchFeedAndConfigs(fetchConfigState, null)
            }

            canFetchDeviceLatLon() -> {
                binding.shimmerBackground.visibility = View.VISIBLE
                setDeviceLocationResultCallback(deviceLocationResultCallback)
            }

            else -> openAddressBottomSheet()
        }
    }

    private fun putSessionTypeInPerfTrace(appLaunchType: AppLaunchType) {
        PerformanceMonitoringManager.putAttribute(
            PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER,
            PerformanceTraceAttributes.APP_LAUNCH_TYPE,
            appLaunchType.name
        )
    }

    override fun onBackPressed() {
        val currentSelectedTabData = binding.bottomNavBar.getSelectedTabData()
        currentSelectedTabData?.let {
            if (it.position != homeTabPosition && it.tabId != BottomTabIds.HOME_TAB.route) {
                binding.bottomNavBar.selectTab(homeTabPosition)
            } else {
                super.onBackPressed()
            }
        } ?: run { super.onBackPressed() }
    }

    override fun customStatusBar(): QdStatusBarConfig {
        return currentStatusBarConfig ?: QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.splash_color)
        )
    }

    private fun canFetchDeviceLatLon(): Boolean {
        locationManager = getSystemService(LOCATION_SERVICE) as? LocationManager
        return (PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)
                && LocationHelper.isProviderEnabled(locationManager)
                && ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
                == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED)
    }

    override val bindingInflater: (LayoutInflater) -> ActivityHomeBinding
        get() = ActivityHomeBinding::inflate


    override fun onResume() {
        super.onResume()
        homeViewModel.showAerobarIfPossible(binding.viewPager.currentItem)
        if (viewPagerAdapter.getFragmentAt(binding.viewPager.currentItem) !is ProfileFragment) {
            CrystalAerobarProvider.updateAerobars(this)
        }
    }


    private fun handleAppsFlyerDeferredDeeplink(deepLinkObj: DeepLink): String? {
        val deeplinkValue1 = deepLinkObj.getStringValue(CommonLib.DEEPLINK_SUB_1)
        if (deeplinkValue1 != null) {
            return deepLinkObj.deepLinkValue?.replace(CommonLib.DEEPLINK_SUB_1, deeplinkValue1)
        }
        return deepLinkObj.deepLinkValue
    }

    override fun onRestart() {
        super.onRestart()
        splashUtils.stopSplash(binding, isFeedShown)
    }

    private fun registerReceivers() {
        AeroBar.addAeroBarObservable(this)
        splashUtils.setSplashListener(this)
    }

    private fun trackAppLaunch() {
        updateUserAnalyticsAttributes()
        InteractionAnalytics.trackAction(
            hashMapOf(Pair(Constants.EVENT_NAME, AnalyticsEvent.AppLaunch.event))
        )
    }

    override fun setup() {
        registerReceivers()
        setUpViews()
        inAppUpdateHandler.init(lifecycle, this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        trackAppLaunch()
        GlobalAppStore.getStore()
            .dispatch(PaymentFlowActions.RequestPaymentClientCreation(PaymentServiceType.BLINKIT.value))
        savedInstanceState?.let {
            intentDeeplink = it.getString(CommonLib.BundleConstants.HOME_INTENT_DEEPLINK)
        } ?: run {
            intentDeeplink = intent.getDeeplinkString()
        }

        intentDeeplink?.let {
            putSessionTypeInPerfTrace(AppLaunchType.DEEPLINK)
        } ?: putSessionTypeInPerfTrace(AppLaunchType.DEFAULT)

        if (DeeplinkSourceManager.isFromNotification(intent)) {
            handleNotificationAnalytics(intentDeeplink)
        }
        if (!isThirdPartyDeeplink(intentDeeplink)) {
            saveDeeplinkFromUrl(intentDeeplink)
        }

        try {
            Branch.sessionBuilder(this).withCallback(branchReferralInitListener)
                .withData(intent?.data).init()
        } catch (e: Exception) {
            Log.e(
                tagHome,
                "Branch sessionBuilder init onCreate ${e.message}",
                CommonLib.Priority.HIGH
            )
        }
        handleAppsflyerAppLink()
        if (remoteConfigUtils.isKarmaSdkEnabled) {
            KarmaSdk.pushDeviceInfo()
        }
    }

    private fun handleNotificationAnalytics(deeplink: String?) {
        val notificationBundle =
            intent.getBundleExtra(CommonLib.BundleConstants.NOTIFICATION_BUNDLE)
        val notificationTypeId =
            intent.getIntExtra(CommonLib.BundleConstants.NOTIFICATION_TYPE_ID, -1)
        DeeplinkSourceManager.notificationClicked(deeplink, notificationTypeId, notificationBundle)
    }

    override fun isSkipCachedLocationUsage(): Boolean = false

    //Checks if deeplink is from AppsFlyer or Branch
    private fun isThirdPartyDeeplink(intentDeeplink: String?): Boolean =
        intentDeeplink.isBranchAppLink(this) || intentDeeplink.isAppFlyersLink(this)

    private fun handleAppsflyerAppLink() {
        AppsFlyerLib.getInstance().performOnDeepLinking(intent, this)
        AppsFlyerLib.getInstance().subscribeForDeepLink {
            when (it.status) {
                DeepLinkResult.Status.FOUND -> {
                    ZCrashLogger.logMessage("Deep link found")
                }
                DeepLinkResult.Status.NOT_FOUND -> {
                    ZCrashLogger.logAndPrintException(Throwable("Deep link not found : $it + $intentDeeplink"))
                    return@subscribeForDeepLink
                }
                else -> {
                    Log.e(
                        "Appsflyer Error",
                        DeeplinkException(it.error.name),
                        CommonLib.Priority.HIGH
                    )
                    ZCrashLogger.logAndPrintException(Throwable(DeeplinkException("Appsflyer Error ${it.error.name}")))
                    return@subscribeForDeepLink
                }
            }
            val deepLinkObj = it.deepLink
            try {
                val deeplink = handleAppsFlyerDeferredDeeplink(deepLinkObj)
                ZCrashLogger.logMessage("The DeepLink data is: $deeplink")
                if (!TextUtils.isEmpty(deeplink)) {
                    saveDeeplinkFromUrl(deeplink)
                    if (requiresCustomHandling(deeplink)) {
                        handleCustomDeeplink(deepLinkObj)
                    } else if (isFeedShown) {
                        handleNativeDeeplink()
                    } else {
                        GlobalAppStore.getStore()
                            .dispatch(AppsFlyerDeeplinkAction.SetDeeplink(deeplink ?: ""))
                    }
                }
            } catch (e: java.lang.Exception) {
                ZCrashLogger.logAndPrintException(Throwable("Appsflyer DeepLink object parsing error : ${e.message}"))
                return@subscribeForDeepLink
            }
        }
    }


    private fun requiresCustomHandling(deeplink: String?): Boolean {
        // referral link
        val uri = Uri.parse(deeplink)
        val queryParameters = uri.queryParameterNames.map {
            Pair(it, uri.getQueryParameter(it) as Any?)
        }.toMap()
        if (queryParameters[CommonLib.CUSTOM_HANDLING] == "true")
            return true
        return false
    }


    override fun onNewIntent(newIntent: Intent?) {
        this.intent = newIntent
        super.onNewIntent(newIntent)

        intentDeeplink = intent.getDeeplinkString()

        if (DeeplinkSourceManager.isFromNotification(intent)) {
            handleNotificationAnalytics(intentDeeplink)
        }
        if (!isThirdPartyDeeplink(intentDeeplink)) {
            saveDeeplinkFromUrl(intentDeeplink)
            handleNativeDeeplink()
        }

        // if activity is in foreground (or in backstack but partially visible) launching the same
        // activity will skip onStart, handle this case with reInitSession
        try {
            intent?.putExtra(DeeplinkSourceManager.BRANCH_FORCE_NEW_SESSION, true)
            Branch.sessionBuilder(this).withCallback(branchReferralInitListener).reInit()
        } catch (e: Exception) {
            Log.e(
                tagHome,
                "Branch sessionBuilder reInit onNewIntent ${e.message}",
                CommonLib.Priority.HIGH
            )
        }
    }

    private fun handleNativeDeeplink() {
        if (isInStartedState()) {
            GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)
            DeeplinkHelper().openNativeDeeplink(this, processedDeeplink, remoteConfigUtils)
            processedDeeplink = null
            intentDeeplink = null
        }
    }

    override fun showBottomNavBar() {
        binding.bottomNavBar.apply {
            post {
                animate()
                    .setDuration(ANIMATION_DURATION)
                    .setInterpolator(FastOutSlowInInterpolator())
                    .translationY(0F)
                    .setListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator) {
                            binding.bottomNavBar.visibility = View.VISIBLE
                        }

                        override fun onAnimationEnd(animation: Animator) {}

                        override fun onAnimationCancel(animation: Animator) {}

                        override fun onAnimationRepeat(animation: Animator) {}
                    })
            }
        }
    }

    override fun hideBottomNavBar() {
        binding.bottomNavBar.apply {
            post {
                animate()
                    .setInterpolator(FastOutSlowInInterpolator())
                    .setDuration(ANIMATION_DURATION)
                    .translationY(this.height.toFloat())
                    .setListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator) {}

                        override fun onAnimationEnd(animation: Animator) {
                            binding.bottomNavBar.visibility = View.GONE
                        }

                        override fun onAnimationCancel(animation: Animator) {}

                        override fun onAnimationRepeat(animation: Animator) {}
                    })
            }
        }
    }

    override fun setBottomNavBarOffset(offset: Float) {
        val translation = when {
            offset < 0 -> 1f
            offset > 1 -> 0f
            else -> offset
        }

        binding.bottomNavBar.apply {
            translationY = translation * height
        }
    }

    override fun getBottomNavBarHeight(): Int = binding.bottomNavBar.height

    override fun getBottomNavBarVisibility(): Int = binding.bottomNavBar.visibility

    override fun onTabReselected(tabData: BottomTabData?) {
        val fragment = tabData?.let { viewPagerAdapter.getFragmentAt(it.position) }
        if (fragment is TopLevelNavigator) {
            fragment.goToTopLevel()
        }
    }

    override fun onLogoutSuccessful(fetchConfigState: FetchConfigState) {
        refreshConfig(fetchConfigState)
    }

    private fun refreshConfig(fetchConfigState: FetchConfigState) {
        homeViewModel.setLoadingOverlay()
        intentDeeplink = null
        processedDeeplink = null
        fetchFeedAndConfigs(fetchConfigState, null)
        binding.bottomNavBar.selectTab(homeTabPosition)
    }

    private fun setCartStripAndAerobarVisibility(visibility: Int) {
        shouldShowCartStripAndAerobar = visibility == View.VISIBLE

        binding.cartStripContainer.visibility = visibility
        binding.aerobarContainer.visibility = visibility
    }

    private fun setAerobarVisibility(visibility: Int) {
        binding.aerobarContainer.visibility = visibility
    }

    private fun setBottomNavBarVisibility(visibility: Int) {
        binding.bottomNavBar.visibility = visibility
        binding.bottomNavBarIndicator.visibility = visibility
        binding.navbarShadow.visibility = visibility
    }

    private fun setupFeed() {
        binding.shimmerBackground.visibility = View.GONE

        lifecycleScope.launchWhenResumed {
            ConfigCall.getAppPrimaryConfigData?.let { primaryConfig ->
                primaryConfig.bottomBarConfig?.apply {
                    viewPagerAdapter.setItems(mapIndexedNotNull { index, bottomBarConfigData ->
                        if (bottomBarConfigData.route == BottomTabIds.HOME_TAB.route) {
                            homeTabPosition = index
                        }
                        BottomTabData.getFromNetworkData(index, bottomBarConfigData)
                    })
                }

                primaryConfig.showBottomBar.takeIf { it }?.let {
                    setBottomNavBarVisibility(View.VISIBLE)
                    InfoStripDataHolder.applicableRuleSet.observe(this@HomeActivity) {
                        it?.let {
                            binding.navbarShadow.visibleIf(false)
                        }
                    }
                    binding.cartStripContainer.setMargin(marginBottom = R.dimen.qd_margin_4)
                    ImpressionAnalytics.viewShown(
                        hashMapOf(Pair(Constants.EVENT_NAME, AnalyticsEvent.BottomBarShown.event))
                    )
                } ?: run {
                    setBottomNavBarVisibility(View.GONE)
                    binding.cartStripContainer.setMargin(marginBottom = R.dimen.dimen_0)
                }

                if (primaryConfig.bottomBarConfig?.size == 1) {
                    setBottomNavBarVisibility(View.GONE)
                }
            }

            binding.bottomNavBar.addOnTabClickedListener(listener)

            binding.bottomNavBar.setUpWithViewPager(
                binding.viewPager,
                tabAnimationProvider = object : BottomTabData.AnimationProvider {
                    override fun shouldShowTabAnimation(tabData: BottomTabData): Boolean {
                        return tabData.animation?.url?.isNotEmpty() ?: false
                    }
                },
                isPageSlidingEnabled = false
            )

            binding.bottomNavBar.addOnTabReselectedListener(this@HomeActivity)
        }
    }

    private fun setUpViews() {
        QuickDeliveryLib.getStackManager().startStack(QuickDeliveryLib.SDK_ROOT_STACK)
        defaultNavigationBarColor = window.navigationBarColor
        window.navigationBarColor = ResourceUtils.getColor(R.color.splash_color)
        setUpViewPager()
        splashUtils.startSplash(binding, this)
    }

    private fun setUpViewPager() {
        binding.viewPager.apply {
            isUserInputEnabled = false
            adapter = viewPagerAdapter

            // Required since ViewPager Scraps the Fragments without this
            try {
                offscreenPageLimit = 5
            } catch (t: Throwable) {
                Timber.e(t)
            }
        }
    }

    private fun setUpObservers() {
        homeViewModel.shimmerBgVisibility.observe(this) { showShimmer ->
            when (entrySource) {
                LoginEntrySource.APP_LAUNCH -> {
                    binding.shimmerBackground.visibleGoneIf(showShimmer)
                }
                else -> {
                    binding.shimmerBackground.visibility = View.GONE
                }
            }
        }

        lifecycleScope.launch {
            ConfigCall.getAppConfigRefreshFlow().collectLatest {
                it?.let {
                    homeViewModel.removeOverlay()
                    when (it.isServiceArea) {
                        false -> handleNonServiceableCase()
                        else -> redirectToHome(it)
                    }
                }
            }
        }

        homeViewModel.showAerobarEvent.observe(this) {
            it?.let {
                if (it.first) {
                    AeroBarHelper.showAeroBar(this, it.second, this)
                } else {
                    AeroBarHelper.hideAerobar(this)
                }
            }
        }

        lifecycleScope.launch {
            AddressUtils.getAppAddressRefreshFlow().collectLatest {
                fetchFeedAndConfigs(it.fetchConfigState, null, true)
            }
        }

        homeViewModel.loadingErrorOverlayDataType.observe(this) {
            val updatedOverlaySizeType =
                when (currentStatusBarConfig?.statusBarColorType == QdStatusBarConfig.StatusBarColorType.TRANSPARENT) {
                    true -> OverlaySizeType.FULL_SCREEN_WITH_STATUS_BAR
                    else -> OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                }

            when (it.state) {
                LoadingErrorState.LOADING -> {
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.SHIMMER_VIEW
                            overlaySizeType = updatedOverlaySizeType
                            progressBarSizeType = ProgressBarSizeType.DEFAULT
                            shimmerLayoutID = R.layout.shimmer_home_order
                            shimmerPhrasesResourceId = R.array.qd_shimmer_phrases_array
                        })
                    }
                }
                LoadingErrorState.NONE -> {
                    binding.nitroOverlay.apply {
                        visibility = View.GONE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NONE
                            overlaySizeType = updatedOverlaySizeType
                        })
                    }
                }
                LoadingErrorState.EMPTY -> {}
                LoadingErrorState.ERROR -> {
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NO_CONTENT_VIEW
                            overlaySizeType = updatedOverlaySizeType
                            ncvType =
                                if (NetworkUtils.isNetworkAvailable(context)) NoContentViewType.TYPE_SOMETHING_WRONG
                                else NoContentViewType.TYPE_NO_INTERNET
                            ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                performLocationOrFeedFetch()
                            }
                        })
                    }
                }
                else -> {}
            }
        }

        homeViewModel.referralActionLD.observe(this) {
            it?.let { list ->
                performActions(list)
            }
        }

        //Please Do not change this to lambda expression "https://stackoverflow.com/questions/47025233/android-lifecycle-library-cannot-add-the-same-observer-with-different-lifecycle"
        ConfigCall.secondaryConfigData.observe(this, object : Observer<SecondaryConfigData?> {
            override fun onChanged(t: SecondaryConfigData?) {
                t?.backendAnalyticsAttributes?.let { backendAnalyticsAttributes ->
                    BlinkitAnalyticsLibCommunicatorImpl.onBackendAttributesChanged(
                        backendAnalyticsAttributes
                    )
                }
                ProfileBanner.referralProperties = t?.referralProperties
            }
        })
    }

    private fun handleNonServiceableCase() {
        DeeplinkHelper().handleDeeplinkActionData(
            this,
            BlinkitPageConstant.NON_SERVICEABLE.toDeeplink()
        )
    }


    private fun performActions(actionList: List<ActionItemData>) {
        this.runSafely {
            actionList.forEach {
                it.actionIdentifier = localPageId
            }
        }
        BlinkitCommonsKitInit.blinkitCommonsKitCallback.performActions(this, actionList)
    }

    private fun updateAutoSelectedAddress(primaryConfigData: PrimaryConfigData) {
        val nearestAddresses: List<Address>? = primaryConfigData.nearestAddresses
        val locationInfo: LocationInfo? = primaryConfigData.locationInfo

        when {
            // Case when nearby address is autoselected
            nearestAddresses?.isNotEmpty() == true -> {
                val nearestAddress: Address = nearestAddresses[0]
                LocationHelper.trackLocationSelected(nearestAddress)
                LocationHelper.onLocationChanged(nearestAddress)
            }
            // Case when current location is autoselected
            locationInfo != null -> {
                val geocodeAddressResult = locationInfo.geocodeResult?.addressResults.getSafely(0)
                val address = Address(
                    lat = LocationHelper.getPreviousLatLng().latitude,
                    lon = LocationHelper.getPreviousLatLng().longitude,
                    displayLineFirst = geocodeAddressResult?.formattedAddress ?: ""
                )
                LocationHelper.trackLocationSelected(address)
                LocationHelper.onLocationChanged(address)
            }
        }
    }

    private fun fetchFeedAndConfigs(
        fetchConfigState: FetchConfigState,
        selectedAddress: Address?,
        showLoader: Boolean = true,
    ) {
        if (canFetchConfig()) {
            if (showLoader) {
                homeViewModel.setLoadingOverlay()
            }
            homeViewModel.fetchFeedAndConfigs(
                fetchConfigState,
                selectedAddress
            )
        }
    }

    override fun startActivityLogin(
        entrySource: LoginEntrySource
    ) {
        this.entrySource = entrySource
        var paramsDeeplink: String? = null
        val loginIntent = Intent(this, ActivityLogin::class.java)

        if (isLoginScreenDeeplink()) {
            paramsDeeplink = processedDeeplink
            processedDeeplink = null
            intentDeeplink = null
            intent.action = null
            intent.data = null
        }

        when (entrySource) {
            LoginEntrySource.APP_LAUNCH -> {
                loginIntent.apply {
                    action = intent.action
                    data = intent.data
                    putExtra(CommonLib.BundleConstants.SOURCE, entrySource)
                    putExtra(INTENT_DEEPLINK, paramsDeeplink)
                }
            }
            else -> {
                loginIntent.apply {
                    putExtra(CommonLib.BundleConstants.SOURCE, entrySource)
                    putExtra(INTENT_DEEPLINK, paramsDeeplink)
                }
            }
        }

        getResultForPhoneVerification.launch(loginIntent)
    }

    private fun performLocationOrFeedFetch() {
        if (LocationHelper.isPreviousLatLonPresent() && canFetchDeviceLatLon()) {
            detectLocation(
                deviceLocationResultCallback,
                if (remoteConfigUtils.accurateLocationEnabled() == true) LocationUpdateType.ACCURATE_LOCATION else LocationUpdateType.ONE_SHOT,
                remoteConfigUtils.locationConfigData
            )
        } else if (LocationHelper.isPreviousLatLonPresent()) {
            fetchFeedAndConfigs(FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION, null)
        }
    }

    private fun updateUserAnalyticsAttributes() {
        val userId =
            PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).takeIf { it > 0 }
                ?.toString()
        ZCrashLogger.setUserIdentifier(userId)
        BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
            UserModel(
                userId,
                PreferencesManager.getInt(
                    com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys.EXTERNAL_USER_ID,
                    0
                ).takeIf { it > 0 }?.toString()
            )
        )
        BlinkitAnalyticsLibCommunicatorImpl.onFrontendAttributesChanged(
            hashMapOf(
                EventConstants.Key.Global.CHANNEL to HostAppHelper.getHostAppType(),
                Constants.APPSFLYER_INSTANCE_ID to PreferencesManager.get(
                    com.grofers.customerapp.ui.screens.support.utils.Constants.APPSFLYER_APP_INSTANCE_ID,
                    null
                ),
                EventConstants.Key.Global.FIREBASE_APP_INSTANCE_ID to PreferencesManager.get(
                    com.grofers.customerapp.ui.screens.support.utils.Constants.FIREBASE_APP_INSTANCE_ID,
                    null
                )
            )
        )
        BlinkitAnalyticsLibCommunicatorImpl.onCartAttributesChanged(CartDataProvider.getCartId())
    }

    private fun redirectToHome(primaryConfigData: PrimaryConfigData) {
        updateAutoSelectedAddress(primaryConfigData)
        setupFeed()
        fetchReferralActions()
        handleNativeDeeplink()
        checkForUpdates(primaryConfigData)
    }

    private fun onAnimationFinished() {
        currentStatusBarConfig = QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRC9)
        )
        PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE)
        startNextActivity()
        setUpObservers()
    }

    private fun startNextActivity() {
        when {
            (!LoginSignUpUtils.isUserLoggedIn() && ((PreferencesManager.getBoolean(
                CommonLib.SharedPrefsKeys.SHOW_ONBOARDING,
                true
            ) && (intentDeeplink.isNullOrEmpty() || isLoginScreenDeeplink())) || LoginSignUpUtils.requiresLogin))
            -> {
                startActivityLogin(LoginEntrySource.APP_LAUNCH)
            }
            AddressAndLocationHelper.checkIfLocationAbsent() -> {
                onFeedShown()
                openAddressBottomSheet()
            }
            else -> {
                onFeedShown()
            }
        }
    }

    private fun checkForUpdates(config: PrimaryConfigData) {
        if (config.updateRequired) {
            inAppUpdateHandler.checkForUpdate(config.forceUpdate)
        }
    }

    private fun isLoginScreenDeeplink(): Boolean {
        if (!processedDeeplink.isNullOrEmpty()) {
            if (processedDeeplink?.getDeeplinkHostPage() == BlinkitPageConstant.LOGIN)
                return true
        }
        return false
    }

    override fun getContainerIdForAeroBar(): Int {
        return R.id.aerobar_container
    }

    private fun canFetchConfig(): Boolean {
        return LocationHelper.isPreviousLatLonPresent()
    }

    private fun openAddressBottomSheet() {
        binding.shimmerBackground.visibility = View.VISIBLE
        LocationSearchFragment().show(supportFragmentManager, "location")
    }

    private fun onFeedShown() {
        currentStatusBarConfig?.takeIf { !isFeedShown }?.let { configureStatusBar(it) }
        isFeedShown = true
        splashUtils.stopSplash(binding, isFeedShown)
        window.navigationBarColor = Color.parseColor(
            String.format(
                "#%06X",
                0xFFFFFF and defaultNavigationBarColor
            )
        )
    }

    private fun fetchReferralActions() {
        if (LoginSignUpUtils.isUserLoggedIn()) {
            homeViewModel.fetchReferralPopup()
        }
    }

    private fun shouldShowNotificationPermission(): Boolean {
        if (!AppPermissionHelper.isPermissionGranted(Manifest.permission.POST_NOTIFICATIONS, this)
            && PreferencesManager.getInt(
                APP_LAUNCH_TO_FEED_RENDER_COUNT,
                0
            ) >= remoteConfigUtils.getMinAppLaunchCountForNotificationPrompt
        ) {
            return PreferencesManager.get(
                NOTIFICATION_PERMISSION_STATE,
                NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
            ) == NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
        }
        return false
    }

    private fun canPromptForLocationPermission(): Boolean {
        val isPromptEnabledOnRemoteConfig = homeViewModel.canShowLocationPermission()
        val hasUserClickedOnPermissionDeny = PermissionUtils.shouldShowRPR(
            PermissionUtils.requestCodeMap[PermissionUtils.REQUEST_LOCATION],
            this
        )
        val isLocationDisabled = !LocationHelper.isProviderEnabled(locationManager)
        val isLocationPermissionMissing =
            !PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)
        return isPromptEnabledOnRemoteConfig && ((isLocationPermissionMissing && (hasUserClickedOnPermissionDeny || homeViewModel.shouldPromptWithSystemPopup())) || isLocationDisabled)
    }

    private fun promptForLocationPermission() {
        homeViewModel.getMissingLocationPromptInfo()
            ?.let {
                homeViewModel.requestingLocationPrompt()
                BlinkitDialogFragment.showFragment(
                    BottomShowcaseData.getLocationPermissionData(it),
                    supportFragmentManager
                )
            }
    }

    private fun Intent.getDeeplinkString(): String? =
        dataString ?: getStringExtra(CommonLib.BundleConstants.DEEPLINK_URI)

    override fun startFetchingConfig(
        selectedAddress: Address?,
        fetchConfigState: FetchConfigState,
    ) {
        fetchFeedAndConfigs(fetchConfigState, selectedAddress)
    }

    override fun notifyObservable() {
        if (getActivity()?.isDestroyed == false) {
            homeViewModel.showAerobarIfPossible(binding.viewPager.currentItem, true)
        }
    }

    override fun addViewInSubtabFrameContainer(view: View) {
        val layoutParams =
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        layoutParams.gravity = Gravity.BOTTOM
        layoutParams.bottomMargin =
            ResourceUtils.getDimensionAsInt(com.zomato.ui.lib.R.dimen.dimen_0)
        view.rootView.layoutParams = layoutParams
        binding.cartStripContainer.addView(view)
    }

    override fun getSelectedSubTabPageTypeEnum(): PageTypeEnum? {
        return null
    }

    override fun getSubTabHeight(): Int {
        return 0
    }

    override fun onDestroy() {
        splashUtils.stopSplash(binding, isFeedShown)
        super.onDestroy()
        BlinkitAnalyticsLibCommunicatorImpl.onDestroy()
        AeroBar.removeAeroBarObservables(this)
    }

    override fun onAeroBarAboutToBeShown() {
    }

    override fun onAeroBarShown() {
        isAerobarAvailable = true
        homeViewModel.onAeroBarShown()
        if (isInResumedState()) {
            binding.aerobarContainer.visibleGoneIf(viewPagerAdapter.getFragmentAt(binding.viewPager.currentItem) !is ProfileFragment)
        }
    }

    override fun onAeroBarHidden() {
        isAerobarAvailable = false
        homeViewModel.onAeroBarHidden()
        if (isInResumedState()) {
            binding.aerobarContainer.visibility = View.GONE
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (resultCode) {
            ActivityLogin.CODE_FINISH -> {
                finish()
            }
            ActivityLogin.RESULT_LOGIN_SUCCESS -> {
                onLoginSuccess(
                    intent?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
                        ?: FetchConfigState.ONBOARDING_LOGIN
                )
            }
            InAppUpdateHandler.IN_APP_UPDATE_REQUEST_CODE -> {
                inAppUpdateHandler.handleActivityResult(resultCode)
            }
            ProfileActivity.RESULT_LOGIN_SUCCESSFUL -> {
                onLoginSuccess(
                    data?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
                        ?: FetchConfigState.PROFILE_LOGIN
                )
            }
            ProfileActivity.RESULT_LOGOUT_SUCCESSFUL -> {
                onLogoutSuccessful(
                    intent?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
                        ?: FetchConfigState.LOGOUT
                )
            }
            else -> {
                onFeedShown()
            }
        }
    }

    // do stuff with deep link data (nav to page, display content, etc)
    private val branchReferralInitListener = BranchReferralInitListener { linkProperties, error ->
        Log.d(tagHome, "Branch Session Init: $linkProperties", CommonLib.Priority.HIGH)
        error?.let {
            Log.e("Branch Error", DeeplinkException(it.message), CommonLib.Priority.HIGH)
        } ?: run {
            try {
                if (linkProperties?.getBoolean(DeeplinkUtils.CLICKED_BRANCH_LINK) == true) {
                    handleBranchDeeplinkParam(linkProperties)
                    if (isFeedShown) {
                        handleNativeDeeplink()
                    }
                }
            } catch (e: JSONException) {
                e.printStackTrace()
                Log.e("Branch Error", DeeplinkException(e.message), CommonLib.Priority.HIGH)
            }
        }
    }

    /**
     * use this function to save deep link params received via branch.io
     */
    private fun handleBranchDeeplinkParam(referringParams: JSONObject?) {
        if (referringParams == null) return

        try {
            val properties = HashMap<String, String>()
            Log.d(tagHome, "Branch Link Received: $referringParams", CommonLib.Priority.HIGH)
            DeeplinkSourceManager.addBranchDeeplinkSourceParams(referringParams, properties)
            BlinkitAnalyticsLibCommunicatorImpl.onAcquisitionAttributesChanged(
                AcquisitionModel(
                    properties[DeeplinkSourceManager.SOURCE],
                    properties[DeeplinkSourceManager.CAMPAIGN],
                    properties[DeeplinkSourceManager.MEDIUM]
                )
            )
            properties[DeeplinkSourceManager.DEEPLINK] = referringParams.getString(
                DeeplinkSourceManager.BRANCH_DEEPLINK_PATH
            )
            DeeplinkSourceManager.saveSourceParams(properties)
            DeeplinkSourceManager.sendDeeplinkFiredEvent(properties)

            val branchDeeplink =
                if (referringParams.has(DeeplinkSourceManager.BRANCH_DEEPLINK_PATH)) referringParams.getString(
                    DeeplinkSourceManager.BRANCH_DEEPLINK_PATH
                ) else PageConstant.HOME.toDeeplink()

            saveDeeplinkFromUrl(branchDeeplink)
            Log.d(tagHome, "Uri Saved: $branchDeeplink")
            referringParams.remove(DeeplinkSourceManager.BRANCH_DEEPLINK_PATH)
        } catch (e: JSONException) {
            Log.e("Branch Error", DeeplinkException(e.message), CommonLib.Priority.HIGH)
        }

        val keys: Iterator<*> = referringParams.keys()
        while (keys.hasNext()) {
            val key = keys.next() as String
            try {
                PreferencesManager.putStringNow(key, referringParams.get(key).toString())
            } catch (e: JSONException) {
                Log.e("Branch Error", DeeplinkException(e.message), CommonLib.Priority.HIGH)
            }
        }
    }

    private fun saveDeeplinkFromUrl(deeplink: String?) {
        processedDeeplink = deeplink
        if (deeplink?.isNotEmpty() == true) {
            val updatedDeeplink =
                if (deeplink.contains(getString(R.string.filter_blinkit_full_scheme))) {
                    deeplink.replace(
                        getString(R.string.filter_blinkit_full_scheme),
                        getString(R.string.filter_grofers_full_scheme)
                    )
                } else {
                    deeplink
                }
            BlinkitAnalyticsLibCommunicatorImpl.onSessionAttributesChanged(
                SessionLaunchModel(
                    deeplink
                )
            )
            var parsedDeepLinkFromWeb = ""
            var uri = Uri.parse(DeeplinkUtils.sanitizeUrl(updatedDeeplink))
            if (uri.scheme == getString(R.string.scheme_http) || uri.scheme == getString(R.string.scheme_https)) {
                uri = DeeplinkUtils.convertWebToAppLink(updatedDeeplink)
                processedDeeplink = uri.toString()
                parsedDeepLinkFromWeb = uri.toString()
            }

            processedDeeplink =
                if (TextUtils.isEmpty(parsedDeepLinkFromWeb)) updatedDeeplink else parsedDeepLinkFromWeb

            if (!TextUtils.isEmpty(uri.host) && TextUtils.isEmpty(
                    PreferencesManager.get(
                        CommonLib.BundleConstants.DEEPLINK_TYPE,
                        null
                    )
                )
            ) {
                PreferencesManager.putString(CommonLib.BundleConstants.DEEPLINK_TYPE, uri.host)
            }

            processedDeeplink?.let { DeeplinkSourceManager.handleDeeplink(it) }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(CommonLib.BundleConstants.HOME_INTENT_DEEPLINK, intentDeeplink)
        super.onSaveInstanceState(outState)
    }

    override fun handleClickActionEvent(actionData: ActionItemData?) {
        when (actionData?.actionType) {
            com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common.ENABLE_PERMISSION -> {
                detectLocation(
                    deviceLocationResultCallback,
                    LocationUpdateType.ONE_SHOT
                )
            }
            else -> actionData?.let { ActionManager.performAction(this, it) }
        }
    }

    private fun handleCustomDeeplink(deeplinkValue: DeepLink) {
        val deeplink = deeplinkValue.deepLinkValue
        val uri = Uri.parse(deeplink)
        val queryParameters = uri.queryParameterNames.map {
            Pair(it, uri.getQueryParameter(it) as Any?)
        }.toMap()
        deeplink?.let {
            // referral flow
            if (it.contains(CommonLib.COLLECT_REWARDS)) {
                handleReferralDeeplink(deeplinkValue, queryParameters)
            }
        }
    }


    private fun handleReferralDeeplink(
        deeplinkValue: DeepLink,
        queryParameters: Map<String, Any?>,
    ) {
        when (queryParameters[CommonLib.USECASE]) {
            CommonLib.NU_REFERRAL -> {
                val gameId = deeplinkValue.getStringValue(CommonLib.DEEPLINK_SUB_1)
                PreferencesManager.putStringNow(
                    CommonLib.SharedPrefsKeys.GAME_IDENTIFIER,
                    gameId
                )
                if (!LoginSignUpUtils.isUserLoggedIn() && queryParameters[CommonLib.REQUIRES_LOGIN] == "1") {
                    LoginSignUpUtils.requiresLogin = true
                    if (isFeedShown) {
                        startActivityLogin(LoginEntrySource.OTHERS)
                    }
                } else if (LoginSignUpUtils.isUserLoggedIn() && isFeedShown) {
                    fetchReferralActions()
                }
            }
        }
    }

    override fun <T> get(clazz: Class<T>): T? {
        if (clazz.isAssignableFrom(InteractionClickHandler::class.java))
            return this as? T?
        return null
    }

    override fun onFeedUpdate() {
        if (canPromptForLocationPermission()) {
            promptForLocationPermission()
        }
    }

    companion object {
        private const val ANIMATION_DURATION = 150L
        private const val INITIAL_SCROLL_Y = 0
    }

    override fun getViewVisibilityLD(): LiveData<Boolean> {
        return homeViewModel.aerobarVisibilityLD
    }

    private fun showPermissionPrompt() {
        if (canPromptForLocationPermission()) {
            promptForLocationPermission()
        } else if (shouldShowNotificationPermission()) {
            AppPermissionHelper.getPromptActionData(PromptType.PROMPT_TYPE_NOTIFICATION)
                ?.let { ActionManager.performAction(this, it) }
        }
    }

    override fun onAnimationStart() {
        performLocationOrFeedFetch()
    }

    override fun onAnimationEnd() {
        lifecycleScope.launchWhenResumed {
            onAnimationFinished()
        }
    }

    override fun onPageRenderingCompleted(pageName: String?) {
        pageName.let { url ->
            if (url == RenderedPage.FEED.pageName) {
                PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.FEED_PAGE_LAUNCH_TO_RENDER)
                PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER)
                if (!isFeedRendered) {
                    // It should be IntNow and not Int as we need to put real time count in Preferences
                    PreferencesManager.putIntNow(
                        APP_LAUNCH_TO_FEED_RENDER_COUNT,
                        PreferencesManager.getInt(APP_LAUNCH_TO_FEED_RENDER_COUNT, 0) + 1
                    )
                    isFeedRendered = true
                }
                showPermissionPrompt()
            }
        }
    }

    override fun setToolBar(config: CwPageLevelToolBarConfig?) {
        when (config?.styleData?.type) {
            FULL_SCREEN -> {
                currentStatusBarConfig = QdStatusBarConfig.TRANSPARENT_STATUS_BAR
                currentStatusBarConfig?.let { configureStatusBar(it, true) }
                this.updateStatusBarColor(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.status_bar_height),
                    INITIAL_SCROLL_Y,
                    config
                )
            }
            DEFAULT -> {
                resetStatusBar()
                currentStatusBarConfig = QdStatusBarConfig(
                    QdStatusBarConfig.StatusBarColorType.LIGHT,
                    ResourceUtils.getColor(R.color.GRC9)
                )
                currentStatusBarConfig?.let { configureStatusBar(it) }
            }
        }
    }
}