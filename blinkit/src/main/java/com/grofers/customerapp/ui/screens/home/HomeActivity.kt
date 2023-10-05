package com.grofers.customerapp.ui.screens.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkResult
import com.blinkit.appupdate.core.interfaces.AppUpdateListener
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsCode.common.address.models.locationPicker.LocationInfo
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsCode.common.models.PrimaryConfigData
import com.blinkit.blinkitCommonsCode.common.models.SecondaryConfigData
import com.blinkit.blinkitCommonsKit.base.DialogLifecycleObserver
import com.blinkit.blinkitCommonsKit.base.ILoadingStateNotifier
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.BlinkitActionKey
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData.Companion.getInAppUpdateActionItem
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.SnackBarData.Companion.getDefaultSnackBarData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateAeroBarVisibilityData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IPermissionRequestHandler
import com.blinkit.blinkitCommonsKit.base.action.interfaces.PageRefreshCallback
import com.blinkit.blinkitCommonsKit.base.constants.RenderedPage
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTraceAttributes
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants.ApplicationEndToHomeOnCreate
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
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.HeaderCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.ProductCardTypeUnboundedCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.PromiseTimeCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.SearchBarCacheHelper
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.blinkit.blinkitCommonsKit.utils.ActivityWindowUtil.showStatusAndNavigationBars
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.NotificationPermissionState
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.address.models.LocationAndAddressAppRefresh
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState.LOADING
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger.MANUAL_LOCATION_CHANGE
import com.blinkit.blinkitCommonsKit.utils.doForAllFragments
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.blinkit.blinkitCommonsKit.utils.extensions.removeAllDialogFragments
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.blinkit.blinkitCommonsKit.utils.extensions.toLong
import com.blinkit.blinkitCommonsKit.utils.getSerializable
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.AppPermissionHelper
import com.blinkit.blinkitCommonsKit.utils.permissions.BasePermissionRequester
import com.blinkit.commonWidgetizedUiKit.constants.CwConstants
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.CwToolbarConfig
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.CwToolbarStyle
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.constants.ToolbarType
import com.blinkit.commonWidgetizedUiKit.ui.view.fragment.CwFragment
import com.blinkit.commonWidgetizedUiKit.ui.view.interfaces.PageIdProvider
import com.blinkit.commonWidgetizedUiKit.ui.view.toolbar.interfaces.ICwPageLevelComponents
import com.blinkit.commonWidgetizedUiKit.ui.view.toolbar.setStatusBarType
import com.blinkit.commonWidgetizedUiKit.utils.getPageNameFromUrl
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLibCommunicatorImpl
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.identification.model.SessionLaunchModel
import com.grofers.blinkitanalytics.identification.model.UserModel
import com.grofers.customerapp.R
import com.grofers.customerapp.appupdate.InAppUpdateAnalyticsHelper
import com.grofers.customerapp.appupdate.InAppUpdateUtils
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.deeplink.DeeplinkSourceManager
import com.grofers.customerapp.base.deeplink.DeeplinkUtils
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants
import com.grofers.customerapp.common.CommonLib.MERCHANT_ID
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys.APP_LAUNCH_TO_FEED_RENDER_COUNT
import com.grofers.customerapp.common.DeeplinkException
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.isAppFlyersLink
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ActivityHomeBinding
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
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.invalidaddress.InvalidAddressBottomSheet
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSelectedListener
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivityModel
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressBottomSheet
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.interfaces.ILoginInteractor
import com.grofers.customerapp.ui.screens.login.interfaces.ILogoutInteractor
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.profile.utils.ProfileBanner
import com.grofers.customerapp.ui.screens.profile.views.ProfileActivity
import com.grofers.customerapp.ui.screens.support.utils.Constants.INTENT_DEEPLINK
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.SplashListener
import com.grofers.customerapp.utils.SplashUtils
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper.trackDeeplinkFailure
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.grofers.quickdelivery.service.store.appsFlyer.actions.AppsFlyerDeeplinkAction
import com.grofers.quickdelivery.service.store.payment.actions.PaymentFlowActions
import com.grofers.quickdelivery.ui.base.payments.utils.PaymentServiceType
import com.zomato.android.zcommons.baseClasses.BackPressConsumer
import com.zomato.android.zcommons.baseClasses.BackPressPropagator
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.commons.polling.SubscriberChannel
import com.zomato.karma.KarmaSdk
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.runSafely
import com.zomato.ui.lib.utils.ViewStateListener
import com.zomato.ui.lib.utils.getActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity: BaseLocationActivity<ActivityHomeBinding>(), LocationSelectedListener, AeroBarObservable,
	ILogoutInteractor, ViewStateListener, AerobarLayoutListener, ILoginInteractor, InteractionClickHandler, Provider,
	GenericActionsCallback, SplashListener, IPermissionRequestHandler, PageRenderingLifecycleCallback,
	ICwPageLevelComponents, PageIdProvider, ILoadingStateNotifier, AppUpdateListener by InAppUpdateAnalyticsHelper(),
	BackPressPropagator, AeroBarApiDataCommunicatorV2, AeroBarCommunicatorV2, AeroBarObservableV2,
	DialogLifecycleObserver {

	@Inject
	lateinit var inAppUpdateUtils: InAppUpdateUtils

	@Inject
	lateinit var splashUtils: SplashUtils

	override val pageId: Int = UUID.randomUUID().toString().hashCode()

	private var aeroBarApiDataCommunicatorV2: AeroBarApiDataCommunicatorV2? = null
	private var selectedAddress: Address? = null
	private var defaultNavigationBarColor = 0
	private var entrySource: LoginEntrySource? = null
	private var isAerobarAvailable = false
	private var isFeedShown = false
	private var isFeedRendered = false
	private var isAppRestartOnError = false
	private var currentStatusBarConfig: QdStatusBarConfig? = null
	override val permissionRequester = BasePermissionRequester(this,
		{ _: Set<String>, _: ActionItemData? -> }) { _: Set<String>, _: ActionItemData? -> }

	private var updateAerobarVisibilityActionPending: Boolean = false
	private var intentDeeplink: String? = null
	private var processedDeeplink: String? = null
	private val resumedFromBackgroundLd = MutableLiveData(false)
	private var _isInBackground = false
	private var _appBackgroundTs = Long.MAX_VALUE

	private val homeViewModel by viewModels<HomeViewModel>()

	private val viewCacheDataList by lazy {
		listOf(
			ViewCacheHelperData(PromiseTimeCacheHelper(), 1),
			ViewCacheHelperData(SearchBarCacheHelper(), 1),
			ViewCacheHelperData(ProductCardTypeUnboundedCacheHelper(), 9, 15),
			ViewCacheHelperData(HeaderCacheHelper(), 5, 8),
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

	private val backgroundToForegroundObserver by lazy {
		object: DefaultLifecycleObserver {
			override fun onStart(owner: LifecycleOwner) {
				super.onStart(owner)
				if (_isInBackground) {
					checkAndRefreshHome()
					_isInBackground = false
				}
			}

			override fun onStop(owner: LifecycleOwner) {
				super.onStop(owner)
				_isInBackground = true
				_appBackgroundTs = System.currentTimeMillis()
			}
		}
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
				fetchFeedAndConfigs(successState, selectedAddress)
			}

			override fun showLoader() {
				if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity) && shouldShowLoaderBeforeLoginScreen(
						successState
					)
				) {
					homeViewModel.setLoadingOverlay()
				}
			}

			override fun hideLoader() {
				if (!CommonUtils.checkIfActivityIsDestroyed(this@HomeActivity)) {
					homeViewModel.removeOverlay()
				}
			}

			override fun failed() {
				fetchFeedAndConfigs(failureState, null)
			}
		}
	}

	private fun openSearchAddressBottomSheet(addressSelectionType: AddressSelectionType) {
		if (isInResumedState()) {
			SearchAddressBottomSheet.newInstance(Bundle().apply {
				putSerializable(
					DEEPLINK_MODEL,
					SearchAddressActivityModel(starterConfig = AddressUtils.getSearchActivityConfig(addressSelectionType))
				)
			}).showSafely(supportFragmentManager, SEARCH_ADDRESS_BOTTOM_SHEET_TAG)
		}
	}

	private val getResultForPhoneVerification = registerForActivityResult(StartActivityForResult()) { result ->
		showStatusAndNavigationBars()
		when (result.resultCode) {
			Activity.RESULT_OK -> {
				Utils.putAttributeInAppLaunchTraces(
					PerformanceTraceAttributes.APP_LAUNCH_TYPE, AppLaunchType.LOGIN.name
				)
				onLoginSuccess(
					intent?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
						?: FetchConfigState.APP_LAUNCH_WITH_ONBOARDING_LOGIN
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

			LocationHelper.canFetchDeviceLocation() -> {
				binding.shimmerBackground.visibility = View.VISIBLE
				setDeviceLocationResultCallback(appLaunchLocationResultCallback)
			}

			else -> startOnboardingAddressBottomSheet()
		}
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

	private fun checkAndRefreshHome() {
		if (System.currentTimeMillis() - _appBackgroundTs >= AppRefreshHelper.DEFAULT_REFRESH_TIME) {
			supportFragmentManager.removeAllDialogFragments()
			QuickDeliveryLib.quickDeliverySDKCallback.openHomeScreen(
				this, hashMapOf(SESSION_LOCATION_REFRESH to true)
			)
		}
	}

	private fun updateAerobarVisibility() {
		if (updateAerobarVisibilityActionPending) {
			binding.aerobarContainer.visibility = View.VISIBLE
			updateAerobarVisibilityActionPending = false
		}
		HomeAerobarHelper.refreshAerobars(this, homeViewModel)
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
		splashUtils.stopSplash(binding.splash, isFeedShown)
	}

	private fun registerReceivers() {
		AeroBar.addAeroBarObservable(this)
	}

	private fun trackAppLaunch() {
		updateUserAnalyticsAttributes()
		Utils.trackAppLaunchEvents()
	}

	override fun setup() {
		PerformanceMonitoringManager.stopSubTrace(
			ApplicationEndToHomeOnCreate.NAME, ApplicationEndToHomeOnCreate.SPLASH_ON_CREATE_TO_HOME_ON_CREATE
		)
		PerformanceMonitoringManager.stopTrace(ApplicationEndToHomeOnCreate.NAME)
		registerReceivers()
		setUpViews()
		try {
			GlobalAppStore.getStore().addOwnerScopedStateModifier(
				this, OneTimeIdentifierModifier()
			)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		trackAppLaunch()

		// Payments Config Call
		/*CoroutineScope(Dispatchers.IO).launch(ExceptionHandlerHelper.defaultExceptionHandler) {
			PaymentUtils.getPaymentSdk(PaymentServiceType.BLINKIT.value)
		}*/

		GlobalAppStore
			.getStore()
			.dispatch(PaymentFlowActions.RequestPaymentClientCreation(PaymentServiceType.BLINKIT.value))
		savedInstanceState?.let {
			isAppRestartOnError = true
			intentDeeplink = it.getString(CommonLib.BundleConstants.HOME_INTENT_DEEPLINK)
		} ?: run {
			intentDeeplink = intent.getDeeplinkString()
		}

		intentDeeplink?.let {
			Timber.i("App Launched with Deeplink $intentDeeplink")
			Utils.putAttributeInAppLaunchTraces(PerformanceTraceAttributes.APP_LAUNCH_TYPE, AppLaunchType.DEEPLINK.name)
		} ?: Utils.putAttributeInAppLaunchTraces(PerformanceTraceAttributes.APP_LAUNCH_TYPE, AppLaunchType.DEFAULT.name)

		if (DeeplinkSourceManager.isFromNotification(intent)) {
			handleNotificationAnalytics(intentDeeplink)
		}
		if (!isThirdPartyDeeplink(intentDeeplink)) {
			saveDeeplinkFromUrl(intentDeeplink)
		}

		handleAppsflyerAppLink()
		if (remoteConfigUtils.isKarmaSdkEnabled) {
			// TODO: Remove after Karma SDK Debugging
			Timber.i(
				"Karma SDK Push Info Called Intent Deeplink: $intentDeeplink. App Restart on Error: $isAppRestartOnError. " + "Is from notification: ${
					DeeplinkSourceManager.isFromNotification(
						intent
					)
				}"
			)
			KarmaSdk.pushDeviceInfo()
		}
	}

	private fun handleNotificationAnalytics(deeplink: String?) {
		val notificationBundle = intent.getBundleExtra(CommonLib.BundleConstants.NOTIFICATION_BUNDLE)
		val notificationTypeId = intent.getIntExtra(CommonLib.BundleConstants.NOTIFICATION_TYPE_ID, -1)
		DeeplinkSourceManager.notificationClicked(deeplink, notificationTypeId, notificationBundle)
	}

	override fun isSkipCachedLocationUsage(): Boolean = false

	//Checks if deeplink is from AppsFlyer
	private fun isThirdPartyDeeplink(intentDeeplink: String?): Boolean = intentDeeplink.isAppFlyersLink(this)

	private fun handleAppsflyerAppLink() {
		AppsFlyerLib.getInstance().performOnDeepLinking(intent, this)
		AppsFlyerLib.getInstance().subscribeForDeepLink {
			when (it.status) {
				DeepLinkResult.Status.FOUND -> {
					Timber.i("Deep link found")
				}
				DeepLinkResult.Status.NOT_FOUND -> {
					trackDeeplinkFailure(it.deepLink.toString())
					Timber.e(Throwable("Deep link not found : $it + $intentDeeplink"))
					return@subscribeForDeepLink
				}
				else -> {
					trackDeeplinkFailure(it.deepLink.toString())
					Timber.tag("Appsflyer Error").e(DeeplinkException(it.error.name))
					return@subscribeForDeepLink
				}
			}
			val deepLinkObj = it.deepLink
			try {
				val deeplink = handleAppsFlyerDeferredDeeplink(deepLinkObj)
				Timber.i("The DeepLink data is: $deeplink")
				if (!TextUtils.isEmpty(deeplink)) {
					saveDeeplinkFromUrl(deeplink)
					if (requiresCustomHandling(deeplink)) {
						handleCustomDeeplink(deepLinkObj)
					} else if (isFeedShown) {
						handleNativeDeeplink()
					} else {
						GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.SetDeeplink(deeplink ?: ""))
					}
				}
			} catch (e: java.lang.Exception) {
				trackDeeplinkFailure(it.deepLink.toString())
				Timber.e(Throwable("Appsflyer DeepLink object parsing error : ${e.message}"))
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
		if (queryParameters[CommonLib.CUSTOM_HANDLING] == "true") return true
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

		newIntent?.getSerializable(CommonLib.BundleConstants.QUERY_PARAMS, HashMap::class.java)?.let {
			if (it[BlinkitActionKey.PAGE_REFRESH].toString().toBoolean()) {
				(supportFragmentManager.findFragmentByTag(TAG_FEED_FRAGMENT) as? PageRefreshCallback)?.refreshPage()
			}
			if (it[SESSION_LOCATION_REFRESH] == true) {
				performLocationOrFeedFetch(inSessionLocationResultCallback)
			}
		}
	}

	private fun handleNativeDeeplink() {
		if (isInStartedState() && LocationHelper.isPreviousLatLonPresent()) {
			GlobalAppStore.getStore().dispatch(AppsFlyerDeeplinkAction.ClearState)
			DeeplinkHelper().openNativeDeeplink(this, processedDeeplink, remoteConfigUtils)
			processedDeeplink = null
			intentDeeplink = null
		}
	}

	override fun onLogoutSuccessful(fetchConfigState: FetchConfigState) {
		refreshConfig(fetchConfigState)
	}

	private fun refreshConfig(fetchConfigState: FetchConfigState) {
		intentDeeplink = null
		processedDeeplink = null
		fetchFeedAndConfigs(fetchConfigState, null)
	}

	private fun setupFeed(fetchConfigState: FetchConfigState) {
		binding.shimmerBackground.visibility = View.GONE
		if (supportFragmentManager.findFragmentByTag(TAG_FEED_FRAGMENT) == null) {
			lifecycleScope.launchWhenResumed {
				supportFragmentManager.openFragment(
					CwFragment.newInstance(
						CwFragment.getModel(
							apiParams = ApiParams(url = CwConstants.Api.FEED_PATH, showLoader = false)
						), false
					), binding.fragmentContainer.id, tag = TAG_FEED_FRAGMENT
				)
			}
		} else {
			homeViewModel.triggerAppRefresh(fetchConfigState)
		}
	}

	private fun setUpViews() {
		QuickDeliveryLib.stackManager.startStack(QuickDeliveryLib.SDK_ROOT_STACK)
		defaultNavigationBarColor = window.navigationBarColor
		splashUtils.startSplash(this, binding.splash, this)

		if (CommonUtils.isViewCacheEnabled(PageConstant.FEED)) {
			ViewListCacheHelper.cache(this, viewCacheDataList, lifecycleScope)
		}
	}

	private fun setUpObservers() {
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

		lifecycleScope.launch {
			ConfigCall.getAppConfigRefreshFlow().collectLatest {
				it?.let {
					when (it.first.isServiceArea) {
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
				AppRefreshHelper.triggerAppRefresh(
					MANUAL_LOCATION_CHANGE, LocationAndAddressAppRefresh(
						AddressAndLocationHelper.getSelectedAppLocation(),
						AddressAndLocationHelper.getCurrentAddress(),
						LOADING
					)
				)
				QuickDeliveryLib.quickDeliverySDKCallback.onAddressChanged()
				fetchFeedAndConfigs(it.fetchConfigState, it.selectedAddress, true)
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
		ConfigCall.secondaryConfigData.observe(this, object: Observer<Pair<SecondaryConfigData?, FetchConfigState>?> {
			override fun onChanged(t: Pair<SecondaryConfigData?, FetchConfigState>?) {
				t?.first?.backendAnalyticsAttributes?.let { backendAnalyticsAttributes ->
					BlinkitAnalyticsLibCommunicatorImpl.onBackendAttributesChanged(
						backendAnalyticsAttributes
					)
				}
				ProfileBanner.referralProperties = t?.first?.referralProperties
				splashUtils.handleSplashAdsData(t?.first?.splashAds)
				PreferencesManager.putLong(
					BundleConstants.CITY_ID, t?.first?.backendAnalyticsAttributes?.get(BundleConstants.CITY_ID).toLong() ?: 0
				)

                 //   Fire Alternate App Launch event when backend traits are available
				if (t.shouldFireAppLaunchTraitTracking()){
					InteractionAnalytics.trackAction(hashMapOf(Pair(Constants.EVENT_NAME, AnalyticsEvent.AppLaunchTraits.event)))
				}
			}
		})

		ProcessLifecycleOwner.get().lifecycle.addObserver(backgroundToForegroundObserver)
	}

	private fun handleNonServiceableCase() {
		DeeplinkHelper().handleDeeplinkActionData(
			this, BlinkitPageConstant.NON_SERVICEABLE.toDeeplink()
		)
	}

	private fun performActions(actionList: List<ActionItemData>) {
		this.runSafely { actionList.forEach { it.actionIdentifier = pageId } }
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
			FetchConfigState.PROFILE_LOGIN,
			FetchConfigState.LOGOUT,
			FetchConfigState.IN_SESSION_LOCATION_FETCH
		) || !PreferencesManager.getBoolean(
			CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, true
		) || LoginSignUpUtils.isUserLoggedIn()
	}

	private fun fetchFeedAndConfigs(
		fetchConfigState: FetchConfigState,
		selectedAddress: Address?,
		showLoader: Boolean = true,
	) {
		if (canFetchConfig()) {
			if (showLoader && shouldShowLoaderBeforeLoginScreen(fetchConfigState)) {
				homeViewModel.setLoadingOverlay()
			}
			homeViewModel.fetchFeedAndConfigs(
				fetchConfigState, selectedAddress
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

	private fun performLocationOrFeedFetch(locationResultCallback: DeviceLocationResultCallback) {
		if (LocationHelper.isPreviousLatLonPresent() && LocationHelper.canFetchDeviceLocation()) {
			detectLocation(
				locationResultCallback,
				if (remoteConfigUtils.accurateLocationEnabled() == true) LocationUpdateType.ACCURATE_LOCATION else LocationUpdateType.ONE_SHOT,
				remoteConfigUtils.locationConfigData
			)
		} else if (LocationHelper.isPreviousLatLonPresent()) {
			Utils.putAttributeInAppLaunchTraces(
				PerformanceTraceAttributes.LOCATION_FETCH_TYPE, LocationFetchType.SESSION_LAST_LOCATION.name
			)
			fetchFeedAndConfigs(FetchConfigState.APP_LAUNCH_WITH_PREVIOUS_LOCATION, null)
		}
	}

	private fun updateUserAnalyticsAttributes() {
		val userId = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).takeIf { it > 0 }?.toString()
		BlinkitAnalyticsLibCommunicatorImpl.onUserAttributesChanged(
			UserModel(
				userId, PreferencesManager.getInt(
					com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys.EXTERNAL_USER_ID,
					0
				).takeIf { it > 0 }?.toString(), androidId = DeviceInfo.getAndroidId()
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

	private fun redirectToHome(refreshConfigData: Pair<PrimaryConfigData, FetchConfigState>) {
		updateAutoSelectedAddress(refreshConfigData.first)
		checkAndShowSearchAddressBottomSheet(refreshConfigData.second, refreshConfigData.first.nearestAddresses)
		setupFeed(refreshConfigData.second)
		HomeAerobarHelper.setupAerobar(this, refreshConfigData.first)
		fetchReferralActions()
		handleNativeDeeplink()
		checkForUpdates(refreshConfigData.first)
		setAvailableAppUpdateVersionCode(refreshConfigData.first)
	}

	private fun checkAndShowSearchAddressBottomSheet(
		fetchConfigState: FetchConfigState, nearestAddresses: List<Address>?
	) {
		when (fetchConfigState) {
			FetchConfigState.APP_LAUNCH_WITH_GPS_FAILURE -> openSearchAddressBottomSheet(AddressSelectionType.SOURCE_LOCATION_FETCHING_FAILURE)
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
		PerformanceMonitoringManager.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE)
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
				onFeedShown()
				startOnboardingAddressBottomSheet()
			}
			else -> {
				showStatusAndNavigationBars()
				onFeedShown()
			}
		}
	}

	private fun checkForUpdates(config: PrimaryConfigData) {

		ActionManager.performAction(
			context = this,
			action = getInAppUpdateActionItem(
				InAppUpdateData(
					config = config.extractInAppUpdateConfigData(),
					snackBarData = getDefaultSnackBarData()
				)
			)
		)
	}

	private fun setAvailableAppUpdateVersionCode(config: PrimaryConfigData) {
		inAppUpdateUtils.setAvailableAppVersionCode(config = config.extractInAppUpdateConfigData())
	}

	private fun isLoginScreenDeeplink(): Boolean {
		if (!processedDeeplink.isNullOrEmpty()) {
			if (processedDeeplink?.getDeeplinkHostPage() == BlinkitPageConstant.LOGIN) return true
		}
		return false
	}

	override fun getContainerIdForAeroBar(): Int {
		return R.id.aerobar_container
	}

	private fun canFetchConfig(): Boolean {
		return LocationHelper.isPreviousLatLonPresent()
	}

	private fun startOnboardingAddressBottomSheet() {
		binding.shimmerBackground.visibility = View.VISIBLE
		LocationSearchFragment().showSafely(supportFragmentManager, "location")
	}

	private fun onFeedShown() {
		currentStatusBarConfig?.takeIf { !isFeedShown }?.let { configureStatusBar(it) }
		isFeedShown = true
		splashUtils.stopSplash(binding.splash, isFeedShown)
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

	private fun canPromptForLocationPermission(): Boolean {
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
			homeViewModel.showAerobarIfPossible(true)
		}
	}

	override fun onDestroy() {
		splashUtils.stopSplash(binding.splash, isFeedShown)
		ProcessLifecycleOwner.get().lifecycle.removeObserver(backgroundToForegroundObserver)
		super.onDestroy()
		BlinkitAnalyticsLibCommunicatorImpl.onDestroy()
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
		isAerobarAvailable = true
		homeViewModel.onAeroBarShown()
		updateAerobarVisibilityActionPending = true
		if (isInResumedState()) {
			binding.aerobarContainer.visibleGoneIf(true)
			updateAerobarVisibilityActionPending = false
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
		inAppUpdateUtils.handleActivityResult(requestCode, resultCode)
		when (resultCode) {
			ActivityLogin.CODE_FINISH -> {
				finish()
			}
			ActivityLogin.RESULT_LOGIN_SUCCESS -> {
				onLoginSuccess(
					intent?.extras?.get(CommonLib.BundleConstants.FETCH_CONFIG_STATE) as? FetchConfigState
						?: FetchConfigState.APP_LAUNCH_WITH_ONBOARDING_LOGIN
				)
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
			MapActivity.ADDRESS_CHANGED -> {
				if (requestCode == MapActivity.REQUEST_CODE) {
					(supportFragmentManager.findFragmentByTag(SEARCH_ADDRESS_BOTTOM_SHEET_TAG) as? BottomSheetDialogFragment)?.dismiss()
					(supportFragmentManager.findFragmentByTag(InvalidAddressBottomSheet::class.simpleName) as? BottomSheetDialogFragment)?.dismiss()
				}
			}
			else -> {
				onFeedShown()
			}
		}
	}

	private fun saveDeeplinkFromUrl(deeplink: String?) {
		processedDeeplink = deeplink
		if (deeplink?.isNotEmpty() == true) {
			val updatedDeeplink = if (deeplink.contains(getString(R.string.filter_blinkit_full_scheme))) {
				deeplink.replace(
					getString(R.string.filter_blinkit_full_scheme), getString(R.string.filter_grofers_full_scheme)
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

			processedDeeplink = if (TextUtils.isEmpty(parsedDeepLinkFromWeb)) updatedDeeplink else parsedDeepLinkFromWeb

			if (!TextUtils.isEmpty(uri.host) && TextUtils.isEmpty(
					PreferencesManager.get(
						CommonLib.BundleConstants.DEEPLINK_TYPE, null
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
					CommonLib.SharedPrefsKeys.GAME_IDENTIFIER, gameId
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
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T?
		return null
	}

	companion object {

		private const val TAG_FEED_FRAGMENT = "feed_fragment"
		private const val SEARCH_ADDRESS_BOTTOM_SHEET_TAG = "SearchAddressBottomSheet"
		private const val SESSION_LOCATION_REFRESH = "session_location_refresh"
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

	override fun onAnimationStart() {
		performLocationOrFeedFetch(appLaunchLocationResultCallback)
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
		getPageNameFromUrl(apiParams?.url)?.let {
			if (it == RenderedPage.FEED.pageName) {
				if (loadingErrorState == LoadingErrorState.NONE) {
					homeViewModel.removeOverlay()
				} else if (loadingErrorState == LoadingErrorState.LOADING) {
					// Need to set default status bar when feed loader is started to keep shimmer stable
					setStatusBarType(CwToolbarConfig(style = CwToolbarStyle(type = ToolbarType.DEFAULT)))
				}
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
		doForAllFragments { fragment ->
			(fragment.takeUnless { it is DialogFragment } as? DialogLifecycleObserver)?.onDialogAttach()
		}
	}

	override fun onDialogDetach() {
		doForAllFragments { fragment ->
			(fragment.takeUnless { it is DialogFragment } as? DialogLifecycleObserver)?.onDialogDetach()
		}
	}

	override fun handleAction(actionItem: ActionItemData?): Boolean = when (val actionData = actionItem?.actionData) {
		is UpdateAeroBarVisibilityData -> {
			HomeAerobarHelper.updateAerobarVisibilty(this, actionData)
			true
		}
		else -> super.handleAction(actionItem)
	}

	private fun Pair<SecondaryConfigData?, FetchConfigState>?.shouldFireAppLaunchTraitTracking() =
		this?.second?.isAppLaunchConfigState() == true &&
			// adding this check to handle the case of non serviceability where merchant id is null
			this.first?.backendAnalyticsAttributes?.get(MERCHANT_ID) != null

}
