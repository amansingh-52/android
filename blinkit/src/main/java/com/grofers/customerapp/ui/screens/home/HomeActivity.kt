package com.grofers.customerapp.ui.screens.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.res.Resources.Theme
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkResult
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent
import com.blinkit.analytics.jumbo.tables.devlogging.DevLoggingEvent
import com.blinkit.appupdate.core.interfaces.AppUpdateListener
import com.blinkit.base.core.customviews.textview.BlinkitIconView
import com.blinkit.base.core.extensions.isAtLeastState
import com.blinkit.base.utility.stack.activity.ActivityStackManager
import com.blinkit.blinkitCommonsKit.actions.PageLevelActionValidator
import com.blinkit.blinkitCommonsKit.base.DialogLifecycleObserver
import com.blinkit.blinkitCommonsKit.base.ILoadingStateNotifier
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.BlinkitActionKey
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.FetchApiActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData.Companion.getInAppUpdateActionItem
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.SnackBarData.Companion.getDefaultSnackBarData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateAeroBarVisibilityData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IOverlayMediaHandler
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IPermissionRequestHandler
import com.blinkit.blinkitCommonsKit.base.action.interfaces.PageRefreshCallback
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.globalStore.GlobalAppStore
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.interaction.PageRenderingLifecycleCallback
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.Common
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys.NOTIFICATION_PERMISSION_STATE
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationFetchType
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.PromptType
import com.blinkit.blinkitCommonsKit.models.QdStatusBarConfig
import com.blinkit.blinkitCommonsKit.store.volatileData.modifiers.OneTimeIdentifierModifier
import com.blinkit.blinkitCommonsKit.ui.cache.ViewListCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.ViewListCacheHelper.ViewCacheHelperData
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.CartStripViewCacheWrapper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.HeaderLiteCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.ProductUnboundedCardCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.PromiseTimeCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.SearchBarCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.TopGroupImageSnippetCacheHelper
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.customviews.stickyoverlay.interfaces.IBottomContainer
import com.blinkit.blinkitCommonsKit.ui.customviews.stickyoverlay.interfaces.TranslateData
import com.blinkit.blinkitCommonsKit.ui.customviews.viewstub.image.ZLottieAnimationViewStub
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.UrlUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.getQueryParameterSafely
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType.SOURCE_LOCATION_DENIED
import com.blinkit.blinkitCommonsKit.utils.constants.EnabledFeatures
import com.blinkit.blinkitCommonsKit.utils.constants.QueryParamsKey
import com.blinkit.blinkitCommonsKit.utils.constants.QueryParamsKey.OPEN_LOGIN
import com.blinkit.blinkitCommonsKit.utils.constants.QueryParamsKey.SESSION_LOCATION_REFRESH
import com.blinkit.blinkitCommonsKit.utils.enums.NotificationPermissionState
import com.blinkit.blinkitCommonsKit.utils.extensions.dismissAllDialogs
import com.blinkit.blinkitCommonsKit.utils.extensions.doForAllStartedStateFragments
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.blinkitCommonsKit.utils.extensions.getSerializable
import com.blinkit.blinkitCommonsKit.utils.extensions.hideStatusAndNavigationBars
import com.blinkit.blinkitCommonsKit.utils.extensions.removeAllFragments
import com.blinkit.blinkitCommonsKit.utils.extensions.showStatusAndNavigationBars
import com.blinkit.blinkitCommonsKit.utils.helpers.OverlayMediaHandler
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.AppPermissionHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.BasePermissionRequester
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.CwToolbarConfig
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.CwToolbarStyle
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.constants.ToolbarType
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.modifiers.CwCacheModifier
import com.blinkit.commonWidgetizedUiKit.ui.view.interfaces.PageIdProvider
import com.blinkit.commonWidgetizedUiKit.ui.view.interfaces.PageLevelActionValidatorProvider
import com.blinkit.commonWidgetizedUiKit.ui.view.interfaces.RecyclerViewScrollListener
import com.blinkit.commonWidgetizedUiKit.ui.view.pagelevel.interfaces.ICwPageLevelComponents
import com.blinkit.commonWidgetizedUiKit.ui.view.pagelevel.toolbar.extensions.setStatusBarType
import com.blinkit.commonWidgetizedUiKit.utils.getPageNameFromUrl
import com.blinkit.performance.Performance
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Key
import com.grofers.blinkitanalytics.events.models.EventConstants.Value
import com.grofers.blinkitanalytics.events.models.EventConstants.Value.BOTTOM_NAV
import com.grofers.blinkitanalytics.events.models.EventConstants.Value.HOME_SCREEN_NOT_SHOWN
import com.grofers.blinkitanalytics.events.models.EventConstants.Value.NON_BOTTOM_NAV
import com.grofers.blinkitanalytics.events.models.EventConstants.Value.SHOULD_HANDLE_NATIVE_DEEPLINK
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.R
import com.grofers.customerapp.appupdate.InAppUpdateAnalyticsHelper
import com.grofers.customerapp.appupdate.InAppUpdateUtils
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.deeplink.DeeplinkUtils
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.getDeeplink
import com.grofers.customerapp.base.deeplink.DeeplinkUtils.setAppEntrySourceForHeaders
import com.grofers.customerapp.base.deeplink.WebLinkConverter
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.base.fcm.NotificationUtil
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants
import com.grofers.customerapp.common.CommonLib.BundleConstants.POST_LOGIN_ACTIONS
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys.APP_LAUNCH_TO_FEED_RENDER_COUNT
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.isAppFlyersLink
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.libraries.appsflyer.AppsflyerSdk
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarHelper
import com.grofers.customerapp.ui.aerobar.AeroBarObservable
import com.grofers.customerapp.ui.aerobar.common.AerobarLayoutListener
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarHelperV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarApiDataCommunicatorV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarCommunicatorV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarObservableV2
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.aerobar.v2.models.ConfigData
import com.grofers.customerapp.ui.bottomnavbar.BottomNavBar
import com.grofers.customerapp.ui.bottomnavbar.BottomNavWrapper
import com.grofers.customerapp.ui.bottomnavbar.IBottomNavWrapperCommunicator
import com.grofers.customerapp.ui.bottomnavbar.indicators.BottomNavBarIndicator
import com.grofers.customerapp.ui.bottomnavbar.onboarding.BottomNavigationOnBoardingHandler.BottomNavigationOnBoardingElements
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.INTENT_RECEIVER_SOURCE
import com.grofers.customerapp.ui.screens.address.invalidaddress.InvalidAddressBottomSheet
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.home.helpers.ConfigCallHelper
import com.grofers.customerapp.ui.screens.home.helpers.FeedSetupHelper
import com.grofers.customerapp.ui.screens.home.helpers.HomeAerobarHelper
import com.grofers.customerapp.ui.screens.home.interfaces.ConfigCallsHandler
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.interfaces.ILoginInteractor
import com.grofers.customerapp.ui.screens.login.interfaces.ILogoutInteractor
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource.ACCESS_TOKEN
import com.grofers.customerapp.ui.screens.profile.utils.ProfileBanner
import com.grofers.customerapp.ui.screens.profile.views.ProfileActivity
import com.grofers.customerapp.ui.screens.support.utils.Constants.INTENT_DEEPLINK
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.SplashUtils
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.base.BlinkitActivityStackListener
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.deeplink.isFeedTabsDeeplink
import com.grofers.quickdelivery.common.deeplink.isFeedTopTabsDeeplink
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.common.performance.constants.RenderedPage
import com.grofers.quickdelivery.common.performance.constants.Traces.AppLaunch
import com.grofers.quickdelivery.common.performance.constants.Traces.PageRender
import com.grofers.quickdelivery.common.performance.utils.PerformanceUtils
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.config.constants.FetchConfigState.APP_LAUNCH_WITH_ONBOARDING_LOGIN
import com.grofers.quickdelivery.config.constants.FetchConfigState.AUTO_SELECT_NEAREST_ADDRESS
import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import com.grofers.quickdelivery.config.response.BottomNavConfigData
import com.grofers.quickdelivery.config.response.OnBoardingConfig
import com.grofers.quickdelivery.config.response.OnBoardingData
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.grofers.quickdelivery.service.store.payment.actions.GlobalPaymentFlowActions
import com.grofers.quickdelivery.ui.base.payments.utils.PaymentServiceType
import com.zomato.android.zcommons.baseClasses.BackPressConsumer
import com.zomato.android.zcommons.baseClasses.BackPressPropagator
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.commons.polling.SubscriberChannel
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.runSafely
import com.zomato.ui.lib.utils.ViewStateListener
import com.zomato.ui.lib.utils.getActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.lang.ref.WeakReference
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity: BaseLocationActivity<ActivityHomeBinding>(), AeroBarObservable, ILogoutInteractor,
	ViewStateListener, AerobarLayoutListener, ILoginInteractor, InteractionClickHandler, Provider,
	GenericActionsCallback, SplashUtils.Listener, IPermissionRequestHandler, PageRenderingLifecycleCallback,
	ICwPageLevelComponents, PageIdProvider, ILoadingStateNotifier, AppUpdateListener by InAppUpdateAnalyticsHelper(),
	BackPressPropagator, AeroBarApiDataCommunicatorV2, AeroBarCommunicatorV2, AeroBarObservableV2,
	DialogLifecycleObserver, IOverlayMediaHandler by OverlayMediaHandler(), ConfigCallsHandler,
	RecyclerViewScrollListener, IBottomContainer, IBottomNavWrapperCommunicator, BottomNavigationOnBoardingElements,
	PageLevelActionValidatorProvider {

	@Inject
	lateinit var inAppUpdateUtils: InAppUpdateUtils

	@Inject
	lateinit var splashUtils: SplashUtils

	override val pageId: Int = UUID.randomUUID().toString().hashCode()

	private val isInCreatedState
		get() = isAtLeastState(Lifecycle.State.CREATED)

	override val crossIconView: BlinkitIconView?
		get() = if (isInCreatedState) {
			binding.onBoardingCrossIcon
		} else {
			null
		}

	override val onBoardingView: ZLottieAnimationViewStub?
		get() = if (isInCreatedState) {
			binding.onBoardingIv
		} else {
			null
		}

	override val indicator: BottomNavBarIndicator?
		get() = if (isInCreatedState) {
			binding.bottomNavBarIndicator
		} else {
			null
		}

	override val navigationBar: BottomNavBar?
		get() = if (isInCreatedState) {
			binding.bottomNavBar
		} else {
			null
		}

	override val backdropView: View?
		get() = if (isInCreatedState) {
			binding.onboardingViewBackdrop
		} else {
			null
		}

	override val onBoardingConfig: OnBoardingConfig?
		get() = ConfigCall.primaryConfigFlow.value?.response?.bottomBarConfig?.onBoardingConfig

	override val itemsOnBoardingList: List<OnBoardingData>?
		get() = ConfigCall.primaryConfigFlow.value?.response?.bottomBarConfig?.tabs?.mapNotNull {
			it.config?.onBoarding?.apply { id = it.id ?: "" }
		}?.filter { it.id.isBlank().not() }

	private var aeroBarApiDataCommunicatorV2: AeroBarApiDataCommunicatorV2? = null
	private var selectedAddress: Address? = null
	private var defaultNavigationBarColor = 0
	private var entrySource: LoginEntrySource? = null
	private var isAerobarAvailable = false
	private var isHomeScreenShown = false
	private var isFeedRendered = false
	private var isAppRestartOnError = false
	private var currentStatusBarConfig: QdStatusBarConfig? = null
	override val permissionRequester = BasePermissionRequester(
		this,
		{ _: Set<String>, _: List<ActionItemData>? -> }) { _: Set<String>, _: List<ActionItemData>? -> }

	private var updateAerobarVisibilityActionPending: Boolean = false
	private var intentDeeplink: String? = null
	private var processedDeeplink: String? = null
	private var customFeedApiParams: ApiParams? = null
	private val isAerobarShown: Boolean
		get() = bottomNavWrapper.getCurrentSelectedTab()?.config?.shouldShowAerobar != false && isAerobarAvailable

	private val bottomNavConfigData: BottomNavConfigData?
		get() = ConfigCall.primaryConfigResponse?.bottomBarConfig

	private val homeViewModel by viewModels<HomeViewModel>()

	private val feedSetupHelper by lazy { FeedSetupHelper(this, binding.fragmentContainer.id) }

	private val configCallHelper by lazy { ConfigCallHelper(this, homeViewModel) }

	private val bottomNavWrapper by lazy {
		BottomNavWrapper(
			WeakReference(this),
			binding.viewPager,
			binding.bottomNavBarContainer,
			binding.bottomNavBar,
			binding.bottomNavBarIndicator,
			listOf(binding.aerobarContainer)
		)
	}

	private val viewCacheDataList by lazy {
		listOf(
			ViewCacheHelperData(PromiseTimeCacheHelper(), 1, 1),
			ViewCacheHelperData(SearchBarCacheHelper(), 2, 2),
			CartStripViewCacheWrapper().get(),
			ProductUnboundedCardCacheHelper().get(),
			ViewCacheHelperData(TopGroupImageSnippetCacheHelper(), 3, 6),
			ViewCacheHelperData(HeaderLiteCacheHelper(), 4, 6),
		)
	}

	private val appLaunchLocationResultCallback by lazy {
		getDeviceLocationResultCallback(
			FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS, FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE
		)
	}

	private val inSessionLocationResultCallback by lazy {
		getDeviceLocationResultCallback(
			FetchConfigState.IN_SESSION_LOCATION_FETCH, FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE
		)
	}

	override fun getTheme(): Theme {
		val theme = resources.newTheme()
		theme.applyStyle(R.style.QDTheme_NoActionBar, true)
		return theme
	}

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)
		startAppLaunchTraces()
		decodeIntent()
		checkForDeeplink(savedInstanceState)
		performLocationOrFeedFetch(appLaunchLocationResultCallback)
		resetConfigs()
		handleAppsflyerAppLink()
		trackAppLaunch()
		postSetup()
	}

	private fun startAppLaunchTraces() {
		if (intent.hasExtra(BundleConstants.SOURCE) && intent.extras?.getString(BundleConstants.SOURCE) != INTENT_RECEIVER_SOURCE) {
			Utils.startAppLaunchTraces()
		}
	}

	private fun postSetup() {
		registerReceivers()
		setUpViews()
		try {
			GlobalAppStore.getStore().addOwnerScopedStateModifier(this, OneTimeIdentifierModifier())
			GlobalAppStore.getStore().addOwnerScopedStateModifier(this, CwCacheModifier(pageId))
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private fun resetConfigs() {
		ActivityStackManager.registerDefaultActivity(this)
		configCallHelper.invalidate()
	}

	private fun checkForDeeplink(savedInstanceState: Bundle?) {
		GlobalAppStore
			.getStore()
			.dispatch(GlobalPaymentFlowActions.RequestPaymentClientCreation(PaymentServiceType.BLINKIT.value))

		isAppRestartOnError = savedInstanceState != null

		setIntentDeeplink(savedInstanceState)

		intentDeeplink?.let {
			Timber.i("App Launched with Deeplink $intentDeeplink")
			PerformanceUtils.putAttributeInAppLaunchTraces(AppLaunch.APP_LAUNCH_TYPE, AppLaunchType.DEEPLINK.name)
		} ?: PerformanceUtils.putAttributeInAppLaunchTraces(AppLaunch.APP_LAUNCH_TYPE, AppLaunchType.DEFAULT.name)

		handleNotificationAnalytics(intentDeeplink)

		if (intentDeeplink.isAppFlyersLink().not()) {
			saveDeeplinkFromUrl(intentDeeplink)
		}

		setAppEntrySourceForHeaders(intent)
	}

	private fun getDeviceLocationResultCallback(
		successState: FetchConfigState, failureState: FetchConfigState
	): DeviceLocationResultCallback {
		return object: DeviceLocationResultCallback {
			override fun gotLocation(location: Location) {
				super.gotLocation(location)
				selectedAddress = LocationHelper.getSelectedAddress()
				LocationHelper.saveAddress(
					Address(
						lat = location.latitude, lon = location.longitude
					)
				)
				configCallHelper.fetchConfigAndPages(
					successState, selectedAddress, customFeedApiParams
				)
			}

			override fun showLoader() {
				if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity)) {
					this@HomeActivity.showLoader(successState)
				}
			}

			override fun hideLoader() {
				if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity)) {
					this@HomeActivity.hideLoader()
				}
			}

			override fun failed() {
				configCallHelper.fetchConfigAndPages(
					failureState, customFeedApiParams = customFeedApiParams
				)
			}
		}
	}

	private val getResultForPhoneVerification = registerForActivityResult(StartActivityForResult()) { result ->
		showStatusAndNavigationBars()
		when (result.resultCode) {
			Activity.RESULT_OK -> {
				PerformanceUtils.putAttributeInAppLaunchTraces(AppLaunch.APP_LAUNCH_TYPE, AppLaunchType.LOGIN.name)
				val fetchConfigState = intent?.extras?.get(BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
					?: APP_LAUNCH_WITH_ONBOARDING_LOGIN
				onLoginSuccess(result.data?.extras, fetchConfigState)
			}

			else -> {}
		}
	}

	private fun onLoginSuccess(extras: Bundle?, fetchConfigState: FetchConfigState) {

		val postLoginActions = extras?.get(POST_LOGIN_ACTIONS) as? Array<ActionItemData>

		when {
			LocationHelper.isPreviousLatLonPresent() -> {
				configCallHelper.fetchConfigAndPages(
					fetchConfigState, customFeedApiParams = customFeedApiParams
				)
			}

			LocationHelper.canFetchDeviceLocation() -> {
				binding.shimmerBackground.visibility = View.VISIBLE
				setDeviceLocationResultCallback(appLaunchLocationResultCallback)
			}

			else -> startAddressOnboardingFlow()
		}

		ActionManager.performActions(this, postLoginActions?.toList())
	}

	override fun customStatusBar(): QdStatusBarConfig {
		return currentStatusBarConfig ?: QdStatusBarConfig(
			QdStatusBarConfig.StatusBarColorType.LIGHT, ResourceUtils.getColor(R.color.splash_color)
		)
	}

	override val bindingInflater: (LayoutInflater) -> ActivityHomeBinding
		get() = ActivityHomeBinding::inflate

	override fun onResume() {
		super.onResume()
		updateAerobarVisibility()
	}

	private fun updateAerobarVisibility() {
		if (updateAerobarVisibilityActionPending) {
			binding.aerobarContainer.visibility = View.VISIBLE
			updateAerobarVisibilityActionPending = false
		}
		HomeAerobarHelper.refreshAerobars(this, homeViewModel)
	}

	override fun onRestart() {
		super.onRestart()
		splashUtils.stopSplash(lifecycleScope, binding.splash, isHomeScreenShown)
	}

	override fun showLoader(fetchConfigState: FetchConfigState) {
		if (shouldShowLoaderBeforeLoginScreen(fetchConfigState)) {
			homeViewModel.setLoadingOverlay()
		}
	}

	override fun hideLoader() {
		homeViewModel.removeOverlay()
	}

	private fun registerReceivers() {
		AeroBar.addAeroBarObservable(this)
	}

	private fun trackAppLaunch() {
		updateUserAnalyticsAttributes()
		Utils.trackAppLaunchEvents()
	}

	private fun handleNotificationAnalytics(deeplink: String?) {
		if (NotificationUtil.isFromNotification(intent).not()) return

		val notificationBundle = intent.getBundleExtra(BundleConstants.NOTIFICATION_BUNDLE)
		val notificationTypeId = intent.getIntExtra(BundleConstants.NOTIFICATION_TYPE_ID, -1)
		NotificationUtil.trackNotificationClicked(deeplink, notificationTypeId, notificationBundle)
	}

	override fun isSkipCachedLocationUsage(): Boolean = false

	private fun handleAppsflyerAppLink() {
		AppsflyerSdk.performDeeplinking(this, intent) { result ->
			DeeplinkAnalytics.handleAppsflyer(this, result)

			if (result.status != DeepLinkResult.Status.FOUND) return@performDeeplinking

			val deepLinkObj = result.deepLink
			try {
				val deeplink = result.getDeeplink()
				Timber.i("The DeepLink data is: $deeplink")

				if (!deeplink.isNullOrEmpty()) {
					DeeplinkAnalytics.trackDeeplinkEvent(
						DeeplinkEvent.EventName.DEFERRED_CLIENT_DEEPLINK_HANDLED, deeplink
					)
					saveDeeplinkFromUrl(deeplink, result.deepLink.isDeferred == true)
					if (requiresCustomHandling(deeplink)) {
						handleCustomDeeplink(deepLinkObj)
					} else if (isHomeScreenShown) {
						handleNativeDeeplink()
					} else {
						trackDeeplinkNotHandled(HOME_SCREEN_NOT_SHOWN)
						GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.SetDeeplink(deeplink))
					}
				}
			} catch (e: Exception) {
				Timber.e(e)
				DeeplinkAnalytics.trackDeeplinkFailure(
					this, deepLinkObj.toString(), DeeplinkEvent.ErrorType.APPSFLYER_EXCEPTION
				)
			}
		}
	}

	// TODO: to be removed by @namanmahendra
	private fun trackDeeplinkNotHandled(source: String) {
		processedDeeplink?.let {
			Analytics.JUMBO.trackEvent {
				DevLoggingEvent
					.newBuilder(Value.DEEPLINK_NOT_HANDLED_DEBUG)
					.addMetaData(mapOf(Key.DEEPLINK to it, Key.TYPE to source))
					.build()
			}
		}
	}

	private fun shouldHandleDeeplink(): Boolean {
		val isStarted = isInStartedState()
		val isPreviousLocationPresent = LocationHelper.isPreviousLatLonPresent()
		val isPrimaryResponseSuccess = ConfigCall.primaryConfigResponse?.isSuccess == true

		val shouldHandle = isStarted && isPreviousLocationPresent && isPrimaryResponseSuccess

		if (shouldHandle.not()) {
			trackDeeplinkNotHandled("$SHOULD_HANDLE_NATIVE_DEEPLINK isStarted=$isStarted  isPreviousLocationPresent=$isPreviousLocationPresent  isPrimaryResponseSuccess=$isPrimaryResponseSuccess")
		}

		return shouldHandle
	}

	private fun requiresCustomHandling(deeplink: String?): Boolean {
		// referral link
		val uri = Uri.parse(deeplink)
		val queryParameters = uri.queryParameterNames.associateWith {
			uri.getQueryParameterSafely(it)
		}
		return queryParameters[CommonLib.CUSTOM_HANDLING] == "true"
	}

	override fun setIntent(newIntent: Intent?) {
		super.setIntent(newIntent)
		decodeIntent()
	}

	override fun onNewIntent(intent: Intent) {
		this.intent = intent
		super.onNewIntent(intent)
		setIntentDeeplink()
		AppsflyerSdk.performDeeplinking(this, intent)

		setAppEntrySourceForHeaders(intent)

		handleNotificationAnalytics(intentDeeplink)

		if (intentDeeplink.isAppFlyersLink().not()) {
			saveDeeplinkFromUrl(intentDeeplink)
			handleNativeDeeplink()
		}

		intent.getSerializable<HashMap<*, *>>(BundleConstants.QUERY_PARAMS)?.let {
			if (it[BlinkitActionKey.PAGE_REFRESH].toString().toBoolean()) {
				(supportFragmentManager.findFragmentByTag(TAG_FEED_FRAGMENT) as? PageRefreshCallback)?.refreshPage()
			}
			if (it[SESSION_LOCATION_REFRESH] == true) {
				performLocationOrFeedFetch(inSessionLocationResultCallback)
			}
			if (it[OPEN_LOGIN] == true) {
				dismissAllDialogs()
				startActivityLogin(ACCESS_TOKEN)
			}
		}
	}

	private fun handleNativeDeeplink() {
		if (shouldHandleDeeplink().not()) return

		GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)

		when {
			bottomNavConfigData?.isValidToShow() == true -> {
				val isHandledOnBottomNav = bottomNavWrapper.handleDeeplink(processedDeeplink)
				if (!isHandledOnBottomNav) {
					val isDeeplinkHandled =
						DeeplinkHelper.openAppStartDeeplink(this, processedDeeplink, remoteConfigUtils)
					bottomNavWrapper.handleDegradedModePostDeeplink(isDeeplinkHandled)
				} else trackDeeplinkNotHandled(BOTTOM_NAV)
			}
			else -> {
				val shouldHandleDeeplink =
					processedDeeplink.isFeedTabsDeeplink().not() || HostAppHelper.enabledFeatures?.contains(
						EnabledFeatures.APP_REVAMP_V_16_ENABLED
					) == true
				if (shouldHandleDeeplink) {
					val isDeeplinkHandled =
						DeeplinkHelper.openAppStartDeeplink(this, processedDeeplink, remoteConfigUtils)
					feedSetupHelper.setupFeed(isDeeplinkHandled.not(), configCallHelper) { processedDeeplink }
				} else trackDeeplinkNotHandled(NON_BOTTOM_NAV)
			}
		}

		resetDeeplink()
	}

	private fun resetDeeplink() {
		processedDeeplink = null
		intentDeeplink = null
	}

	override fun onLogoutSuccessful(fetchConfigState: FetchConfigState) {
		refreshConfig(fetchConfigState)
	}

	private fun refreshConfig(fetchConfigState: FetchConfigState) {
		resetDeeplink()
		configCallHelper.fetchConfigAndPages(fetchConfigState, customFeedApiParams = customFeedApiParams)
		bottomNavWrapper.fallbackToDefault()
	}

	override fun onBottomNavShown(animate: Boolean) {
		homeViewModel.onBottomBarViewStateChange(
			TranslateData(
				animate, -getBottomStickyTotalHeight(), BottomNavWrapper.BOTTOM_NAV_TRANSLATION_DURATION
			)
		)
	}

	override fun onBottomNavHidden(animate: Boolean) {
		homeViewModel.onBottomBarViewStateChange(
			TranslateData(
				animate,
				-getBottomStickyTotalHeight(excludeBottomNav = true),
				BottomNavWrapper.BOTTOM_NAV_TRANSLATION_DURATION
			)
		)
	}

	override fun onBottomNavTabSelected(position: Int?) {
		lifecycleScope.launchWhenResumed {
			handleAerobarVisibility()
		}
	}

	override fun getProcessedDeeplink(): String? = processedDeeplink

	override fun onBottomNavViewPagerSetupComplete() {
		configCallHelper.makePrefetchPagesCallsIfAppLaunchedInDegradedMode()
	}

	private fun setUpViews() {
		BlinkitActivityStackListener.startStack(QuickDeliveryLib.SDK_ROOT_STACK)
		defaultNavigationBarColor = window.navigationBarColor
		hideStatusAndNavigationBars()
		splashUtils.startSplash(lifecycleScope, binding.splash, this)

		if (CommonUtils.isViewCacheEnabled(PageConstant.FEED)) {
			ViewListCacheHelper.cache(this, viewCacheDataList, lifecycleScope)
		}
	}

	private fun setUpObservers() {
		configCallHelper.setupConfigFlowObservers()

		homeViewModel.aerobarsData.observe(this) { data ->
			data?.let { (aerobarList, pollingInterval) ->
				aeroBarApiDataCommunicatorV2?.pushApiDataToAerobar(
					aerobarList, null, null, pollingInterval
				)
			}
		}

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

		homeViewModel.showAerobarEvent.observe(this) {
			it?.let {
				if (it.first) {
					AeroBarHelper.showAeroBar(this, it.second)
				} else {
					AeroBarHelper.hideAerobar(this)
				}
			}
		}

		homeViewModel.showAerobarEventV2.observe(this) {
			it?.let { (showAerobar, notified, shouldAddDelayTransition) ->
				if (showAerobar) {
					AeroBarHelperV2.showAeroBar(this, notified, shouldAddDelayTransition)
				} else {
					AeroBarHelperV2.hideAerobar(this)
				}
			}
		}


		lifecycleScope.launch {
			AddressUtils.getAppAddressRefreshFlow().collectLatest {
				showLoader(it.fetchConfigState)
			}
		}

		lifecycleScope.launch {
			AddressUtils.getAutoSelectNearestAddressFlow().collectLatest {
				when (it) {
					AUTO_SELECT_NEAREST_ADDRESS -> configCallHelper.fetchConfigAndPages(
						it, customFeedApiParams = customFeedApiParams
					)
					else -> {}
				}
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
					setStatusBarType(CwToolbarConfig(style = CwToolbarStyle(type = ToolbarType.DEFAULT)))
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.SHIMMER_VIEW
							overlaySizeType = updatedOverlaySizeType
							progressBarSizeType = ProgressBarSizeType.DEFAULT
							shimmerLayoutID = R.layout.feed_shimmer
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
								isAppRestartOnError = true
								performLocationOrFeedFetch(appLaunchLocationResultCallback)
							}
							ncvData.screenType = it.screenType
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

		lifecycleScope.launch {
			homeViewModel.fetchApiFlow.collect { ActionManager.performActions(this@HomeActivity, it?.actions) }
		}
	}

	private fun performActions(actionList: List<ActionItemData>) {
		this.runSafely { actionList.forEach { it.actionIdentifier = pageId } }
		BlinkitCommonsKitInit.blinkitCommonsKitCallback.performActions(this, actionList)
	}

	private fun updateAutoSelectedAddress(primaryConfigResponse: PrimaryConfigResponse) {
		val nearestAddresses: List<Address>? = primaryConfigResponse.nearestAddresses
		val locationInfo = primaryConfigResponse.locationInfo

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
				).apply {
					displayAddressLine = geocodeAddressResult?.formattedAddress
				}
				LocationHelper.trackLocationSelected(address)
				LocationHelper.onLocationChanged(address)
			}
		}
	}

	private fun shouldShowLoaderBeforeLoginScreen(fetchConfigState: FetchConfigState): Boolean {
		// check for loader visibility only for app launch cases
		return fetchConfigState in listOf(
			FetchConfigState.MANUAL_LOCATION_UPDATE,
			FetchConfigState.LOGIN,
			FetchConfigState.LOGOUT,
			FetchConfigState.IN_SESSION_LOCATION_FETCH
		) || !PreferencesManager.getBoolean(
			CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, true
		) || LoginSignUpUtils.isUserLoggedIn() || intentDeeplink.isNullOrEmpty().not()
	}

	override fun startActivityLogin(
		entrySource: LoginEntrySource
	) {
		this.entrySource = entrySource
		var paramsDeeplink: String? = null
		val loginIntent = Intent(this, ActivityLogin::class.java)

		if (isLoginScreenDeeplink()) {
			paramsDeeplink = processedDeeplink
			resetDeeplink()
			intent.action = null
			intent.data = null
		}

		when (entrySource) {
			LoginEntrySource.APP_LAUNCH -> {
				loginIntent.apply {
					action = intent.action
					data = intent.data
					putExtra(BundleConstants.SOURCE, entrySource)
					putExtra(INTENT_DEEPLINK, paramsDeeplink)
				}
			}
			else -> {
				loginIntent.apply {
					putExtra(BundleConstants.SOURCE, entrySource)
					putExtra(INTENT_DEEPLINK, paramsDeeplink)
				}
			}
		}

		getResultForPhoneVerification.launch(loginIntent)
	}

	private fun performLocationOrFeedFetch(locationResultCallback: DeviceLocationResultCallback) {
		if (LocationHelper.isPreviousLatLonPresent() && LocationHelper.canFetchDeviceLocation()) {
			detectLocation(
				locationResultCallback,
				if (remoteConfigUtils.accurateLocationEnabled() == true) LocationUpdateType.ACCURATE_LOCATION else LocationUpdateType.ONE_SHOT,
				remoteConfigUtils.locationConfigData
			)
		} else if (LocationHelper.isPreviousLatLonPresent()) {
			PerformanceUtils.putAttributeInAppLaunchTraces(
				AppLaunch.LOCATION_FETCH_TYPE, LocationFetchType.SESSION_LAST_LOCATION.name
			)
			configCallHelper.fetchConfigAndPages(
				FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION, customFeedApiParams = customFeedApiParams
			)
		}
	}

	private fun updateUserAnalyticsAttributes() {
		val userId = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).takeIf { it > 0 }?.toString()
		BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
			UserModel(
				userId, PreferencesManager.getInt(
					com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys.EXTERNAL_USER_ID,
					0
				).takeIf { it > 0 }?.toString(), _androidId = DeviceInfo.getAndroidId()
			)
		)
		BlinkitAnalyticsLibCommunicatorImpl.onFrontendAttributesChanged(
			hashMapOf(
				EventConstants.Key.Global.CHANNEL to HostAppHelper.getHostAppType(),
				Constants.APPSFLYER_INSTANCE_ID to PreferencesManager.get(
					com.grofers.customerapp.ui.screens.support.utils.Constants.APPSFLYER_APP_INSTANCE_ID, null
				),
				EventConstants.Key.Global.FIREBASE_APP_INSTANCE_ID to PreferencesManager.get(
					com.grofers.customerapp.ui.screens.support.utils.Constants.FIREBASE_APP_INSTANCE_ID, null
				)
			)
		)
		BlinkitAnalyticsLibCommunicatorImpl.onCartAttributesChanged(CartDataProvider.getCartId())
	}

	override fun handlePrimaryConfigResponse(primaryCallData: PrimaryCallRequestModel) {

		when (primaryCallData) {
			is PrimaryCallRequestModel.Success -> redirectToHome(primaryCallData)
			is PrimaryCallRequestModel.Failure -> homeViewModel.setConfigLoadingErrorOverlay(
				primaryCallData.fetchConfigState, customFeedApiParams
			)
			else -> {}
		}
	}

	override fun handleSecondaryConfigResponse(secondaryConfigData: SecondaryConfigResponse) {
		ProfileBanner.referralProperties = secondaryConfigData.referralProperties
		splashUtils.handleSplashAdsData(secondaryConfigData.splashAds)
	}

	private fun redirectToHome(primaryCallSuccessData: PrimaryCallRequestModel.Success) {
		val response = primaryCallSuccessData.response
		val configState = primaryCallSuccessData.fetchConfigState

		BlinkitCommonsKitInit.initClaritySdk()
		updateAutoSelectedAddress(response)
		checkAndShowSearchAddressBottomSheet(configState, response.nearestAddresses)
		setupFeedOrRefreshApp(configState)
		HomeAerobarHelper.setupAerobar(this, response)
		setAerobarShadow()
		fetchReferralActions()

		// Please don't change the order of checkForUpdates & handleNativeDeeplink
		checkForUpdates(response)
		handleNativeDeeplink()
		setAvailableAppUpdateVersionCode(response)
	}

	private fun setAerobarShadow() {
		binding.aerobarShadow.background =
			if (AeroBarV2.aerobarV3Enabled) ResourceUtils.getDrawable(R.drawable.bg_above_aerobar) else null
	}

	private fun setupFeedOrRefreshApp(fetchConfigState: FetchConfigState) {
		binding.shimmerBackground.visibility = View.GONE
		val bottomBarConfigData = ConfigCall.primaryConfigResponse?.bottomBarConfig

		when {
			// Show BottomNav and SetupViewPager
			bottomBarConfigData?.isValidToShow() == true && bottomBarConfigData.tabs?.hashCode() != bottomNavWrapper.currentData?.tabs?.hashCode() -> {
				bottomNavWrapper.invalidate()
				showLoader(fetchConfigState)
				supportFragmentManager.removeAllFragments()
				homeViewModel.triggerAppRefresh(fetchConfigState)
				bottomNavWrapper.setupWithViewPager(bottomBarConfigData,
					processedDeeplink?.takeIf { it.isFeedTopTabsDeeplink() })
				feedSetupHelper.resetSetupJob()
			}

			// Hide BottomNav and ViewPager But Show Feed Fragment
			supportFragmentManager.findFragmentByTag(TAG_FEED_FRAGMENT) == null && feedSetupHelper.feedSetupJob == null && bottomBarConfigData?.isValidToShow() != true -> {
				bottomNavWrapper.invalidate()
				supportFragmentManager.removeAllFragments()
				feedSetupHelper.setupFeed(configCallHelper = configCallHelper) { processedDeeplink }
			}

			else -> {
				homeViewModel.triggerAppRefresh(fetchConfigState)
			}
		}
	}

	private fun checkAndShowSearchAddressBottomSheet(
		fetchConfigState: FetchConfigState, nearestAddresses: List<Address>?
	) {
		when (fetchConfigState) {
			FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE -> AddressUtils.openSearchAddressScreenFromDeeplink(
				this, AddressSelectionType.SOURCE_LOCATION_FETCHING_FAILURE
			)
			FetchConfigState.APP_LAUNCH_WITH_GPS_SUCCESS -> AddressUtils.checkAndShowInvalidAddressPopup(
				supportFragmentManager, nearestAddresses
			)
			else -> {}
		}
	}

	private fun onAnimationFinished() {
		currentStatusBarConfig = QdStatusBarConfig(
			QdStatusBarConfig.StatusBarColorType.LIGHT, ResourceUtils.getColor(R.color.GRC9)
		)
		Performance.FIREBASE.stopTrace(AppLaunch.APP_LAUNCH_TO_SPLASH_COMPLETE)
		startNextActivity()
		setUpObservers()
	}

	private fun shouldShowLoginScreen(): Boolean {
		return !LoginSignUpUtils.isUserLoggedIn() && ((PreferencesManager.getBoolean(
			CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, true
		) && (intentDeeplink.isNullOrEmpty() || isLoginScreenDeeplink())) || LoginSignUpUtils.requiresLogin)
	}

	private fun startNextActivity() {
		when {
			shouldShowLoginScreen() -> {
				startActivityLogin(LoginEntrySource.APP_LAUNCH)
			}
			AddressAndLocationHelper.checkIfLocationAbsent() -> {
				showStatusAndNavigationBars()
				showHomeScreen()
				startAddressOnboardingFlow()
			}
			else -> {
				showStatusAndNavigationBars()
				showHomeScreen()
			}
		}
	}

	private fun checkForUpdates(config: PrimaryConfigResponse) {
		ActionManager.performAction(
			context = this, action = getInAppUpdateActionItem(
				InAppUpdateData(
					config = config.extractInAppUpdateConfigData(), snackBarData = getDefaultSnackBarData()
				)
			)
		)
	}

	private fun setAvailableAppUpdateVersionCode(config: PrimaryConfigResponse) {
		inAppUpdateUtils.setAvailableAppVersionCode(config = config.extractInAppUpdateConfigData())
	}

	private fun isLoginScreenDeeplink(): Boolean {
		if (!processedDeeplink.isNullOrEmpty()) {
			if (processedDeeplink?.getDeeplinkHostPage() == BlinkitPageConstant.LOGIN) return true
		}
		return false
	}

	override fun getContainerIdForAeroBar() = R.id.aerobar_container

	private fun startAddressOnboardingFlow() {
		if (UserDetailsHelper.isInternationalUserFlowEnabled()) {
			openNsaScreen()
			return
		}

		openSearchAddressBottomSheet()
	}

	private fun openNsaScreen() {
		DeeplinkHelper.handleDeeplinkActionData(this, BlinkitPageConstant.NON_SERVICEABLE.toDeeplink())
	}

	private fun openSearchAddressBottomSheet() {
		binding.shimmerBackground.visibility = View.VISIBLE
		AddressUtils.openSearchAddressScreenFromDeeplink(
			this, SOURCE_LOCATION_DENIED
		)
	}

	private fun showHomeScreen() {
		if (isInResumedState().not()) return

		currentStatusBarConfig?.takeIf { !isHomeScreenShown }?.let { configureStatusBar(it) }
		isHomeScreenShown = true
		splashUtils.stopSplash(lifecycleScope, binding.splash, isHomeScreenShown)
		window.navigationBarColor = Color.parseColor(String.format("#%06X", 0xFFFFFF and defaultNavigationBarColor))
	}

	private fun fetchReferralActions() {
		if (LoginSignUpUtils.isUserLoggedIn()) {
			homeViewModel.fetchReferralPopup()
		}
	}

	private fun shouldShowNotificationPermission(): Boolean {
		if (!AppPermissionHelper.isPermissionGranted(
				Manifest.permission.POST_NOTIFICATIONS, this
			) && PreferencesManager.getInt(
				APP_LAUNCH_TO_FEED_RENDER_COUNT, 0
			) >= remoteConfigUtils.getMinAppLaunchCountForNotificationPrompt
		) {
			return PreferencesManager.get(
				NOTIFICATION_PERMISSION_STATE, NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
			) == NotificationPermissionState.PERMISSION_PROMPT_NOT_SHOWN.name
		}
		return false
	}

	private fun decodeIntent() {
		try {
			intent.data = intent.dataString?.let { UrlUtils.getDecodedUri(it) } ?: intent.data
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private fun setIntentDeeplink(savedInstanceState: Bundle? = null) {
		intentDeeplink = savedInstanceState?.getString(BundleConstants.HOME_INTENT_DEEPLINK) ?: intent.getDeeplink()
	}

	private fun canPromptForLocationPermission(): Boolean {
		if (UserDetailsHelper.isInternationalUserFlowEnabled()) return false

		val isPromptEnabledOnRemoteConfig = homeViewModel.canShowLocationPermission()
		val hasUserClickedOnPermissionDeny = PermissionUtils.shouldShowRPR(
			PermissionUtils.requestCodeMap[PermissionUtils.REQUEST_LOCATION], this
		)
		val isLocationDisabled = !LocationHelper.isLocationProviderEnabled()
		val isLocationPermissionMissing = !PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)
		return isPromptEnabledOnRemoteConfig && ((isLocationPermissionMissing && (hasUserClickedOnPermissionDeny || homeViewModel.shouldPromptWithSystemPopup())) || isLocationDisabled)
	}

	private fun promptForLocationPermission() {
		homeViewModel.getMissingLocationPromptInfo()?.let {
			homeViewModel.requestingLocationPrompt()
			BlinkitDialogFragment.showFragment(
				BottomShowcaseData.getLocationPermissionData(it), supportFragmentManager
			)
		}
	}

	override fun notifyObservable() {
		if (getActivity()?.isDestroyed == false) {
			homeViewModel.showAerobarIfPossible(true)
		}
	}

	override fun onDestroy() {
		splashUtils.stopSplash(lifecycleScope, binding.splash, isHomeScreenShown)
		super.onDestroy()

		AeroBar.removeAeroBarObservables(this)
		AeroBarV2.removeAeroBarObservables(this)
		ViewListCacheHelper.clear(this, viewCacheDataList)
	}

	override fun onLowMemory() {
		super.onLowMemory()
		ViewListCacheHelper.clear(this, viewCacheDataList)
	}

	override fun onAeroBarAboutToBeShown() {
	}

	override fun onAeroBarShown() {
		if (isAerobarAvailable) return

		isAerobarAvailable = true
		homeViewModel.onAeroBarShown()
		updateAerobarVisibilityActionPending = true
		if (isInStartedState()) {
			handleAerobarVisibility()
			updateAerobarVisibilityActionPending = false
		}
	}

	override fun onAeroBarHidden() {
		if (!isAerobarAvailable) return

		isAerobarAvailable = false
		homeViewModel.onAeroBarHidden()
		if (isInStartedState()) {
			handleAerobarVisibility()
		}
	}

	private fun handleAerobarVisibility() {
		when (isAerobarShown) {
			true -> {
				homeViewModel.onBottomBarViewStateChange(
					TranslateData(
						animate = false,
						final = -getBottomStickyTotalHeight(),
						BottomNavWrapper.BOTTOM_NAV_TRANSLATION_DURATION
					)
				)
				binding.aerobarContainer.visibility = View.VISIBLE
			}
			else -> {
				homeViewModel.onBottomBarViewStateChange(
					TranslateData(
						animate = false,
						final = -getBottomStickyTotalHeight(excludeAerobar = true),
						BottomNavWrapper.BOTTOM_NAV_TRANSLATION_DURATION
					)
				)
				binding.aerobarContainer.visibility = View.GONE
			}
		}
	}

	override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
		super.onActivityResult(requestCode, resultCode, data)
		inAppUpdateUtils.handleActivityResult(requestCode, resultCode)

		when (resultCode) {
			ActivityLogin.CODE_FINISH -> finish()
			ActivityLogin.RESULT_LOGIN_SUCCESS -> {
				val fetchConfigState = intent?.extras?.get(BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
					?: APP_LAUNCH_WITH_ONBOARDING_LOGIN
				onLoginSuccess(data?.extras, fetchConfigState)
			}

			ProfileActivity.RESULT_LOGIN_SUCCESSFUL -> {
				val fetchConfigState =
					data?.extras?.get(BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState ?: FetchConfigState.LOGIN
				onLoginSuccess(data?.extras, fetchConfigState)
			}
			ProfileActivity.RESULT_LOGOUT_SUCCESSFUL -> {
				onLogoutSuccessful(
					intent?.extras?.get(BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
						?: FetchConfigState.LOGOUT
				)
			}
			MapActivity.ADDRESS_CHANGED -> {
				if (requestCode == MapActivity.REQUEST_CODE) {
					(supportFragmentManager.findFragmentByTag(SEARCH_ADDRESS_BOTTOM_SHEET_TAG) as? BottomSheetDialogFragment)?.dismiss()
					(supportFragmentManager.findFragmentByTag(InvalidAddressBottomSheet::class.simpleName) as? BottomSheetDialogFragment)?.dismiss()
				}
			}
			else -> {
				showHomeScreen()
			}
		}
	}

	private fun saveDeeplinkFromUrl(deeplink: String?, isDeferred: Boolean = false) {
		processedDeeplink = deeplink
		if (deeplink?.isNotEmpty() == true) {
			val updatedDeeplink = if (deeplink.contains(getString(R.string.filter_blinkit_full_scheme))) {
				deeplink.replace(
					getString(R.string.filter_blinkit_full_scheme), getString(R.string.filter_grofers_full_scheme)
				)
			} else {
				deeplink
			}
			var parsedDeepLinkFromWeb = ""
			var uri = Uri.parse(DeeplinkUtils.sanitizeUrl(updatedDeeplink))
			if (uri.scheme == getString(R.string.scheme_http) || uri.scheme == getString(R.string.scheme_https)) {
				uri = WebLinkConverter.getAppUriFromWebLink(this, updatedDeeplink)
				parsedDeepLinkFromWeb = uri.toString().let { UrlUtils.getDecodedUrl(it) ?: it }
			}
			if (deeplink.isFeedTopTabsDeeplink()) {
				customFeedApiParams = getTopTabsApiParams(deeplink)
			}

			processedDeeplink = if (TextUtils.isEmpty(parsedDeepLinkFromWeb)) updatedDeeplink else parsedDeepLinkFromWeb

			processedDeeplink?.let { finalDeeplink ->
				DeeplinkAnalytics.setDeeplink(this, finalDeeplink, isDeferred)
			}
		}
	}

	private fun getTopTabsApiParams(deeplink: String): ApiParams {
		val uri = Uri.parse(deeplink)
		val allowedParams = setOf(QueryParamsKey.SELECTED_TAB_NAME, QueryParamsKey.SELECTED_TAB_TYPE)
		return ApiParams(queryParamsMap = uri.queryParameterNames
			.filterNotNull()
			.filter { paramName -> paramName in allowedParams }
			.associateWith { paramName -> uri.getQueryParameter(paramName).orEmpty() }
			.filterValues { paramValue -> paramValue.isNotBlank() })
	}

	override fun onSaveInstanceState(outState: Bundle) {
		outState.putString(BundleConstants.HOME_INTENT_DEEPLINK, intentDeeplink)
		super.onSaveInstanceState(outState)
	}

	override fun handleClickActionEvent(actionData: ActionItemData?) {
		when (actionData?.actionType) {
			Common.ENABLE_PERMISSION -> {
				detectLocation(inSessionLocationResultCallback, LocationUpdateType.ONE_SHOT)
			}
			else -> actionData?.let { ActionManager.performAction(this, it) }
		}
	}

	override fun handleClickActionEvents(actionDataList: List<ActionItemData>?) {
		super.handleClickActionEvents(actionDataList)
		ActionManager.performActions(this, actionDataList)
	}

	private fun handleCustomDeeplink(deeplinkValue: DeepLink) {
		val deeplink = deeplinkValue.deepLinkValue
		val uri = Uri.parse(deeplink)
		val queryParameters = uri.queryParameterNames.associateWith {
			uri.getQueryParameterSafely(it)
		}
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
					CommonLib.SharedPrefsKeys.GAME_IDENTIFIER, gameId
				)
				if (!LoginSignUpUtils.isUserLoggedIn() && queryParameters[CommonLib.REQUIRES_LOGIN] == "1") {
					LoginSignUpUtils.requiresLogin = true
					if (isHomeScreenShown) {
						startActivityLogin(LoginEntrySource.OTHERS)
					}
				} else if (LoginSignUpUtils.isUserLoggedIn() && isHomeScreenShown) {
					fetchReferralActions()
				}
			}
		}
	}

	private fun getBottomStickyTotalHeight(excludeAerobar: Boolean = false, excludeBottomNav: Boolean = false): Float {
		return (AeroBarV2.aeroBarHeight.toFloat().takeIf { isAerobarShown && !excludeAerobar }
			?: 0F).plus(binding.bottomNavBarContainer.height
			.toFloat()
			.takeIf { bottomNavWrapper.isShown() && !excludeBottomNav } ?: 0F)
	}

	override fun <T> get(clazz: Class<T>): T? {
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T?
		return null
	}

	companion object {

		const val TAG_FEED_FRAGMENT = "feed_fragment"
		private const val SEARCH_ADDRESS_BOTTOM_SHEET_TAG = "SearchAddressBottomSheet"
		private const val HOME_TABS_URI_SCHEME = "grofers://home_tabs/layout"
		private const val HOME_TABS_PATH = "home_tabs/"
	}

	override fun getViewVisibilityLD(): LiveData<Boolean> {
		return homeViewModel.aerobarVisibilityLD
	}

	private fun showPermissionPrompt() {
		if (canPromptForLocationPermission()) {
			promptForLocationPermission()
		} else if (shouldShowNotificationPermission()) {
			AppPermissionHelper
				.getPromptActionData(PromptType.PROMPT_TYPE_NOTIFICATION)
				?.let { ActionManager.performAction(this, it) }
		}
	}

	override fun onSplashAnimationEnd() {
		lifecycleScope.launchWhenResumed {
			onAnimationFinished()
		}
	}

	override fun onPageRenderingCompleted(pageName: String?) {
		pageName.let { url ->
			if (url == RenderedPage.FEED.pageName) {
				Performance.FIREBASE.stopTrace(PageRender.FEED_PAGE_LAUNCH_TO_RENDER)
				Performance.FIREBASE.stopTrace(AppLaunch.APP_LAUNCH_TO_FEED_RENDER)
				if (!isFeedRendered) {
					// It should be IntNow and not Int as we need to put real time count in Preferences
					PreferencesManager.putIntNow(
						APP_LAUNCH_TO_FEED_RENDER_COUNT,
						PreferencesManager.getInt(APP_LAUNCH_TO_FEED_RENDER_COUNT, 0) + 1
					)
					isFeedRendered = true
				}
				// do not show permission prompts in deeplink flow
				if (intent.getDeeplink().isNullOrEmpty()) {
					showPermissionPrompt()
				}
			}
		}
	}

	override fun setToolbarConfig(config: CwToolbarConfig?) {
		when (config?.style?.type) {
			ToolbarType.FULL_SCREEN -> {
				currentStatusBarConfig = QdStatusBarConfig.TRANSPARENT_STATUS_BAR
			}
			ToolbarType.DEFAULT -> {
				currentStatusBarConfig = QdStatusBarConfig(
					QdStatusBarConfig.StatusBarColorType.LIGHT, ResourceUtils.getColor(R.color.GRC9)
				)
			}
		}
	}

	override fun notifyLoadingState(loadingErrorState: LoadingErrorState, apiParams: ApiParams?) {
		val pageName = getPageNameFromUrl(apiParams?.url)
		val currentPageName =
			getPageNameFromUrl(bottomNavWrapper.getCurrentSelectedApiParams()?.url) ?: RenderedPage.FEED.pageName

		if (currentPageName == pageName && ConfigCall.primaryConfigFlow.value !is PrimaryCallRequestModel.Failure) {
			if (loadingErrorState == LoadingErrorState.NONE || loadingErrorState == LoadingErrorState.ERROR) {
				homeViewModel.removeOverlay()
				bottomNavWrapper.startOnBoardingFlow()
			} else if (loadingErrorState == LoadingErrorState.LOADING) {
				// Need to set default status bar when feed loader is started to keep shimmer stable
				setStatusBarType(CwToolbarConfig(style = CwToolbarStyle(type = ToolbarType.DEFAULT)))
			}
		}
	}

	override fun notifyObservable(addDelayTransition: Boolean) {
		if (getActivity()?.isDestroyed == false) {
			homeViewModel.showAerobarIfPossible(true, addDelayTransition)
		}
	}

	override fun getAerobarDataFromServer(aeroBarApiDataCommunicatorV2: AeroBarApiDataCommunicatorV2) {
		this.aeroBarApiDataCommunicatorV2 = aeroBarApiDataCommunicatorV2
		homeViewModel.fetchAerobarData()
	}

	override fun pushApiDataToAerobar(
		aeroBarDataArrayList: ArrayList<AeroBarData?>?,
		subscriberChannel: SubscriberChannel?,
		configData: ConfigData?,
		pollingInterval: Long?
	) {
	}

	override fun getBackPressConsumer(): BackPressConsumer? {
		return supportFragmentManager.fragments.find { it is BackPressConsumer } as? BackPressConsumer
	}

	override fun onDialogAttach() {
		doForAllStartedStateFragments { fragment ->
			(fragment.takeUnless { it is DialogFragment } as? DialogLifecycleObserver)?.onDialogAttach()
		}
	}

	override fun onDialogDetach() {
		doForAllStartedStateFragments { fragment ->
			(fragment.takeUnless { it is DialogFragment } as? DialogLifecycleObserver)?.onDialogDetach()
		}
	}

	override fun handleAction(actionItem: ActionItemData?): Boolean = when (val actionData = actionItem?.actionData) {
		is UpdateAeroBarVisibilityData -> {
			HomeAerobarHelper.updateAerobarVisibilty(this, actionData)
			true
		}

		is FetchApiActionData -> {
			homeViewModel.fetchApiActionData(actionData)
			true
		}
		else -> super.handleAction(actionItem)
	}

	override fun onScrolled(scrolledPosition: Int, layoutManager: LayoutManager, scrollState: Int, scrollDy: Int) {
		if (bottomNavWrapper.isEnabled().not()) return

		if (scrollState == RecyclerView.SCROLL_STATE_IDLE && scrolledPosition == 0) {
			Handler(Looper.getMainLooper()).postDelayed({
				bottomNavWrapper.show()
			}, 200)
			return
		}

		if (scrollState != RecyclerView.SCROLL_STATE_DRAGGING) return

		when {
			scrollDy < -10 -> bottomNavWrapper.show()
			scrollDy > 10 -> bottomNavWrapper.hide()
		}
	}

	override fun onScrollStateChanged(newState: Int) {}

	override fun getParentBottomContainerVisibilityLD(): LiveData<TranslateData> = homeViewModel.bottomBarVisibilityLD

	override fun getBottomContainerHeight(): Float = getBottomStickyTotalHeight()

	override fun onBackPressed() {
		val isBackPressedHandledWithBottomNav = bottomNavWrapper.handleBackPress()

		if (!isBackPressedHandledWithBottomNav) {
			super.onBackPressed()
		}
	}

	override fun getActionValidator(): PageLevelActionValidator = homeViewModel.actionValidator
}
