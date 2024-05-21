package com.grofers.customerapp

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.os.Process
import android.view.View
import androidx.annotation.MainThread
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.FragmentActivity
import com.airbnb.lottie.Lottie
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieConfig
import com.blinkit.analytics.Analytics
import com.blinkit.base.core.utils.timber.DebugTree
import com.blinkit.base.core.utils.timber.LoggerTree
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.performance.droiddex.DeviceClassificationType
import com.blinkit.blinkitCommonsKit.base.performance.droiddex.getDeviceClassificationCount
import com.blinkit.blinkitCommonsKit.base.performance.jumbo.AnalyticsPerformanceManager
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.DeviceInfoConstants
import com.blinkit.blinkitCommonsKit.cart.models.CartItemData
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.LocationDetails
import com.blinkit.blinkitCommonsKit.models.UserAddress
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource.DEFAULT_SCREEN
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.network.interceptor.ImageInterceptor
import com.blinkit.blinkitCommonsKit.tracking.Constants.ERROR_CONTEXT
import com.blinkit.blinkitCommonsKit.tracking.Constants.ERROR_MESSAGE
import com.blinkit.blinkitCommonsKit.tracking.Constants.ERROR_TYPE
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorStateData
import com.blinkit.blinkitCommonsKit.utils.NetworkLoggingUtil
import com.blinkit.blinkitCommonsKit.utils.NetworkLoggingUtil.ERROR_TRACKING_KEYS
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.constants.QueryParamsKey.OPEN_LOGIN
import com.blinkit.blinkitCommonsKit.utils.constants.QueryParamsKey.SESSION_LOCATION_REFRESH
import com.blinkit.blinkitCommonsKit.utils.extensions.doOnLastActive
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.blinkit.blinkitCommonsKit.utils.helpers.AppForegroundTriggerManager
import com.blinkit.blinkitCommonsKit.utils.helpers.AppStateManager
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.blinkit.blinkitCommonsKit.utils.hostapp.models.AppVersion
import com.blinkit.blinkitCommonsKit.utils.hostapp.models.HostAppConstants
import com.blinkit.blinkitCommonsKit.utils.intenthandler.IntentHandler
import com.blinkit.blinkitCommonsKit.utils.intenthandler.IntentRequestCode
import com.blinkit.commonWidgetizedUiKit.init.CwUiKitInitializer
import com.blinkit.crashmonitoring.CrashMonitoring
import com.blinkit.crashmonitoring.constants.UIEvent
import com.blinkit.crashmonitoring.constants.UIType
import com.blinkit.devicedetails.DeviceDetails
import com.blinkit.network.NetworkKit
import com.blinkit.network.preferences.interfaces.NetworkKitPreferences
import com.blinkit.performance.Performance
import com.clevertap.android.sdk.ActivityLifecycleCallback
import com.google.android.libraries.places.api.Places
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.PermissionType
import com.grofers.blinkitanalytics.base.client.AnalyticsClient
import com.grofers.blinkitanalytics.base.init.AnalyticsInitModel
import com.grofers.blinkitanalytics.base.init.BlinkitAnalyticsLib
import com.grofers.blinkitanalytics.events.models.EventConstants.Name
import com.grofers.blinkitanalytics.networking.AnalyticsConfigFetcher
import com.grofers.customerapp.analyticsclient.appsflyer.AppsFlyerClient
import com.grofers.customerapp.analyticsclient.clevertap.ClevertapClient
import com.grofers.customerapp.analyticsclient.firebase.FirebaseClient
import com.grofers.customerapp.appupdate.InAppUpdateUtils
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.DeeplinkHelper.isSourceDeeplinkDegraded
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkErrorType
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.base.fcm.ClevertapManager
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.SharedPrefsKeys
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.deviceInfo.DeviceInfo.PREF_KEY_JUMBO_ADV_ID
import com.grofers.customerapp.common.deviceInfo.KarmaSdkBridgeImpl
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.location.DeviceLocation
import com.grofers.customerapp.devoptions.LeakCanaryInitializer
import com.grofers.customerapp.network.BlinkitNetworkCommunicator
import com.grofers.customerapp.network.lottiefetcher.BLottieNetworkFetcherImpl
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarApiData
import com.grofers.customerapp.ui.aerobar.AeroBarData
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarCacheHelper
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarHelperV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarObservableV2
import com.grofers.customerapp.ui.nitroerroroverlay.NitroOverlayHelper
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.Constants.JUMBO_SYNC_DURATION
import com.grofers.customerapp.ui.screens.support.utils.JumboAppCommunicatorImpl
import com.grofers.customerapp.ui.screens.support.utils.ZomatoChatSdkImpl
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.uikit.PaymentSdkCommunicatorImpl
import com.grofers.customerapp.uikit.UIKitBridgeProviderImpl
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.AppIconUtil
import com.grofers.customerapp.utils.AppStartListenersHelper
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.RemoteConfigUtils.Parameters.IS_DEGRADED_MODE_ENABLED
import com.grofers.customerapp.utils.SplashUtils
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.base.cart.CartDataProvider
import com.grofers.quickdelivery.base.init.ApiExceptionData
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.SdkInitListener
import com.grofers.quickdelivery.base.init.UserDataModel
import com.grofers.quickdelivery.base.init.UserDetails
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.Constants.FLAVOR
import com.grofers.quickdelivery.common.errorMonitoring.BUncaughtExceptionHandler
import com.grofers.quickdelivery.common.performance.constants.Traces.ApplicationOnCreate
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.config.userstate.AppUserState
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.grofers.quickdelivery.ui.customViews.aerobar.AerobarData
import com.grofers.quickdelivery.ui.pagetransformer.transformers.cart_preview.CartPreviewPageTransformer
import com.library.zomato.jumbo2.Jumbo
import com.library.zomato.jumbo2.tables.StackTrace
import com.pluto.Pluto
import com.pluto.plugins.exceptions.PlutoExceptionsPlugin
import com.pluto.plugins.layoutinspector.PlutoLayoutInspectorPlugin
import com.zomato.android.zcommons.init.ZCommons
import com.zomato.chatsdk.chatcorekit.network.helpers.ChatCoreNetworkConstants
import com.zomato.chatsdk.init.ChatSdk
import com.zomato.chatsdk.init.ZCommonsCommunicatorImpl
import com.zomato.commons.common.CoreKitMainAppCommunicator
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.network.HttpManager.createThirdPartyOkHttpClient
import com.zomato.karma.KarmaSdk
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.lib.init.UIKit
import com.zomato.zimageloader.CrossFadeConfig
import com.zomato.zimageloader.EventListener
import com.zomato.zimageloader.GlideApp
import com.zomato.zimageloader.NetworkClientCommunicator
import com.zomato.zimageloader.ZImageLoader
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import payments.zomato.paymentkit.common.PaymentsGlobalStore
import timber.log.Timber
import java.net.UnknownHostException
import java.util.concurrent.CancellationException
import javax.inject.Inject
import com.blinkit.blinkitCommonsKit.tracking.Utils as TrackingUtils

@HiltAndroidApp
class BlinkitApplication: Application(), CoreKitMainAppCommunicator by BlinkitNetworkCommunicator,
	NetworkClientCommunicator, EventListener {

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	@Inject
	lateinit var inAppUpdateUtils: InAppUpdateUtils

	@Inject
	lateinit var splashUtils: SplashUtils

	init {
		instance = this
	}

	override fun onCreate() {
		if (isMainProcess().not()) {
			CrashMonitoring.FIREBASE.log("isMainProcess returned . Initialization Check -> QD = ${QuickDeliveryLib.isInitialized}  CommonsKit = ${BlinkitCommonsKitInit.isInitialized} CwUiKit = ${CwUiKitInitializer.isInitialized}")
			return
		}

		dropBreadCrumb(UIEvent.ON_CREATE_START)
		CrashMonitoring.FIREBASE.setKey(FLAVOR, BuildConfig.FLAVOR)

		initJumbo()

		ActivityLifecycleCallback.register(this)

		AppStateManager.init()

		super.onCreate()

		Performance.FIREBASE.addDefaultAttribute(FLAVOR, BuildConfig.FLAVOR)
		AnalyticsPerformanceManager.startTrace(ApplicationOnCreate.NAME)

		initLoggers()

		initQuickDeliveryAndDependents()

		initHostAppConstants()

		initPreferences()

		initRemoteConfig()

		initAnalyticsManagers()

		AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

		runBlocking {
			val functionList = mutableListOf<Pair<String, suspend () -> Unit>>().apply {
				add(ApplicationOnCreate.GLOBAL_STORE to { initGlobalAppStore() })
				add(ApplicationOnCreate.REMOTE_CONFIG_DEPENDENTS to { initRemoteConfigDependents() })
				add(ApplicationOnCreate.DATABASE_AND_DEPENDENTS to { initDatabaseAndDependents() })
				add(ApplicationOnCreate.UI_KIT_AND_DEPENDENTS to { initUIKitAndDependents() })
				add(ApplicationOnCreate.TRANSFORMERS to { initTransformers() })
				add(ApplicationOnCreate.ANALYTICS_AND_DEPENDENTS to { initAnalyticsAndDependents() })
				add(ApplicationOnCreate.USER_DATA_AND_DEPENDENTS to { initUserDataAndDependents() })
				add(ApplicationOnCreate.CRASHLYTICS_AND_ANALYTICS_KEYS to { initCrashlyticsAndAnalyticsKeys() })
				add(ApplicationOnCreate.PLACES to { initPlaces() })
				add(ApplicationOnCreate.LEAK_CANARY to { initLeakCanary() })
				add(ApplicationOnCreate.APP_ICON to { initAppIconUtil() })
			}.map { launch(Dispatchers.IO) { runCatchingWithLog(it.first) { it.second() } } }.toMutableList()

			functionList.add(launch(Dispatchers.Main.immediate) {
				runCatchingWithLog(ApplicationOnCreate.NETWORK_KIT_AND_DEPENDENTS) { initNetworkKitAndDependents() }
			})

			functionList.joinAll()
		}

		// "appLifecycle" object is registered for activity lifecycle callbacks therefore on main thread
		initPluto()

		AnalyticsPerformanceManager.endTrace(ApplicationOnCreate.NAME)

		dropBreadCrumb(UIEvent.ON_CREATE_END)
	}

	@MainThread
	private fun initLoggers() {
		if (BuildConfig.DEBUG || BuildConfig.FLAVOR == HostAppFlavor.DEV.flavor) {
			Timber.plant(LoggerTree(), DebugTree())
		} else {
			Timber.plant(LoggerTree())
		}
	}

	private val quickDeliveryCallback by lazy {
		object: QuickDeliverySDKCallback {

			override fun logApiException(apiExceptionData: ApiExceptionData) {
				if (apiExceptionData.throwable !is CancellationException) {
					val map = hashMapOf<String, Any?>()
					map.putAll(apiExceptionData.params)
					map[com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME] = EventConstants.Name.HTTP_ERROR
					map[EventConstants.Key.MESSAGE] =
						apiExceptionData.throwable?.stackTraceToString() ?: AnalyticsDefaultValue.STRING.value
					InteractionAnalytics.trackAction(map)
				}
				val logMessage = String.format(
					"%s | %s | %s",
					"NETWORK ERROR",
					apiExceptionData.params[NetworkLoggingUtil.STATUS_CODE],
					apiExceptionData.params[ERROR_TRACKING_KEYS.ENDPOINT]
				)
				Timber.i(logMessage)
			}

			override fun requestSdkInitialisation(listener: SdkInitListener) {}

			override fun getCompanyId(): String = "7"

			override fun isUserLoggedIn(): Boolean = LoginSignUpUtils.isUserLoggedIn()

			override suspend fun getAccessToken(): String =
				PreferencesManager.get(NetworkConstants.Headers.ACCESS_TOKEN, null)

			override suspend fun fetchAccessToken(): String? {
				AppUserState.logoutUser(false)

				withContext(Dispatchers.Main) {
					openHomeScreen(
						QuickDeliveryLib.stackManager.peekRunningActivity()?.get(), params = hashMapOf(
							OPEN_LOGIN to true, SESSION_LOCATION_REFRESH to true
						)
					)

					showToast(ResourceUtils.getString(R.string.logged_out_other_device))
				}
				return null
			}

			override fun fetchCurrentMerchantId(): Int? =
				PreferencesManager.get(CommonLib.MERCHANT_ID, null).toIntOrNull()

			override fun fetchCurrentAddress(): UserAddress? = AddressAndLocationHelper.getCurrentAddress()

			override fun openAddressAdditionAndSelectionScreen(context: Context) {
				AddressUtils.openSearchAddressScreenFromDeeplink(context)
			}

			override fun openAddressAdditionAndSelectionScreen(
				context: Context,
				addressSelectionType: AddressSelectionType,
				screenSource: SearchAddressScreenSource?,
				queryMeta: String?
			) {
				AddressUtils.openSearchAddressScreenFromDeeplink(
					context = context,
					addressSelectionType = addressSelectionType,
					source = screenSource ?: DEFAULT_SCREEN,
					queryMeta = queryMeta
				)
			}

			override fun requestDeviceLocation(
				activity: Activity,
				locationResultCallback: DeviceLocationResultCallback?,
				locationUpdateType: LocationUpdateType
			) {
				if (LocationHelper.canFetchDeviceLocation()) {
					DeviceLocation.fetchDeviceLocation(activity, locationResultCallback, locationUpdateType, null)
				}
			}

			override fun getCurrentAddressId() = LocationHelper.getCurrentAddressId()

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

			override fun getView(context: Context, loadingErrorStateData: LoadingErrorStateData): View =
				NitroOverlayHelper.getLoadingErrorView(context, this@BlinkitApplication, loadingErrorStateData)

			override fun setDataInView(view: View, loadingErrorStateData: LoadingErrorStateData) =
				NitroOverlayHelper.setDataInExistingView(view, this@BlinkitApplication, loadingErrorStateData)

			override fun sendAnalyticEvents(eventName: String, properties: Map<String, Any?>?) {}

			override fun getAndroidId(): String = DeviceInfo.getAndroidId()

			override fun getDeviceInfoDefaultStringValue(): String = DeviceInfo.DEFAULT

			override fun openHomeScreen(
				context: Context?, params: Map<String, Any>, shouldClearTask: Boolean
			) {
				context?.startActivity(Intent(context, HomeActivity::class.java).apply {
					addFlags(FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_SINGLE_TOP)
					if (shouldClearTask) addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
					putExtra(CommonLib.BundleConstants.QUERY_PARAMS, HashMap(params))
				})
			}

			override fun openLoginScreen(context: Context?, accessTokenRefresh: Boolean) {
				val source = if (accessTokenRefresh) LoginEntrySource.ACCESS_TOKEN else LoginEntrySource.OTHERS
				try {
					context?.doOnLastActive<IntentHandler> { intentHandler ->
						intentHandler.intentHandlerForResult.launch(
							IntentRequestCode.LOGIN,
							Intent(context, ActivityLogin::class.java).apply {
								putExtra(CommonLib.BundleConstants.SOURCE, source)
							})
						true
					}
				} catch (e: Exception) {
					Timber.e(e)
				}
			}

			override fun openSupportChatScreen(
				context: Context?, type: String?, source: String?, orderId: String?, cartId: String?
			) {
				context?.startActivity(Intent(context, CustomerSupportActivity::class.java).apply {
					flags = FLAG_ACTIVITY_NEW_TASK
					putExtra(CommonLib.BundleConstants.ORDER_ID, orderId)
					putExtra(CommonLib.BundleConstants.CART_ID, cartId)
				})
			}

			override fun openProfileScreen(context: Context?) {
				context?.let { DeeplinkHelper.handleDeeplinkActionData(it, BlinkitPageConstant.PROFILE.toDeeplink()) }
			}

			override fun openAboutUsScreen(context: Context?) {
				context?.let {
					DeeplinkHelper.handleDeeplinkActionData(it, BlinkitPageConstant.ABOUT_US.toDeeplink())
				}
			}

			override fun openExternalDeeplink(context: Context, webUrl: String?) {
				if (webUrl != null) {
					ChromeCustomTab.openCustomTab(webUrl, context, remoteConfigUtils = remoteConfigUtils)
				}
			}

			override fun getNonSupportedBlinkitDeeplinks() = remoteConfigUtils.nonSupportedBlinkitDeeplinks

			override fun getRemoteConfigJsonString(parameterName: String?): String? =
				remoteConfigUtils.getConfigJsonString(parameterName)

			override fun getRemoteConfigLongValue(parameterName: String?): Long? =
				remoteConfigUtils.getConfigJsonLong(parameterName)

			override fun checkForAppUpdate(fragmentActivity: FragmentActivity?, inAppUpdateData: InAppUpdateData) {
				fragmentActivity ?: return

				inAppUpdateUtils.checkForUpdate(
					fragmentActivity, inAppUpdateData
				)
			}

			override fun onCartItemUpdated(items: List<CartItemData>?) {
				CartPreviewPageTransformer.transformData(items)
			}

			override suspend fun getPrintCompressionConfigData() = remoteConfigUtils.getPrintCompressionConfigData()

			override fun openAddAddressScreen(context: Context) {
				AddressUtils.openAddAddressScreen(context)
			}

			override fun onAddressChanged() {
				CartDataProvider.handleOfseOnAddressChange()
			}

			override fun getViewCacheEnabledPages(): List<String>? = remoteConfigUtils.viewCacheEnabledPages

			override fun isNonDismissibleAeroBarVisible(activity: Activity?): Boolean =
				isAeroBarSupported(activity) && AeroBarHelperV2.isNonDismissibleAeroBarVisible

			override fun getInAppUpdateConfigFromSdk(): InAppUpdateConfigData? =
				ConfigCall.primaryConfigResponse?.extractInAppUpdateConfigData()

			override fun onPermissionInteracted(permissionType: PermissionType, isPermissionGranted: Boolean) {
				when (permissionType) {
					PermissionType.NOTIFICATION -> {
						ClevertapManager.setNotificationPermissionGrantedStatus()
					}
					else -> {}
				}
			}

			override fun refreshAddress(address: Address, pageId: Int?) {
				AddressUtils.updateAppLocation(
					address = address, fetchConfigState = FetchConfigState.MANUAL_LOCATION_UPDATE, pageId = pageId
				)
			}

			override fun autoSelectNearestAddress() {
				AddressUtils.autoSelectNearestAddress(fetchConfigState = FetchConfigState.AUTO_SELECT_NEAREST_ADDRESS)
			}

			override fun isNewRuleSetEvaluatorEnabled() = remoteConfigUtils.isNewRuleSetEvaluatorEnabled()

			override fun isAvifImageEnabled(): Boolean = remoteConfigUtils.isAvifImageEnabled()

			override fun appRefreshTimeInMillis(): Long = remoteConfigUtils.appRefreshTimeInMs

			override fun restartSessionOnProcessDeath(activity: Activity): Boolean {
				if (Utils.isFromProcessDeath(activity).not()) {
					// TODO: to be removed by Ankit
					Timber.i("Process not killed - Activity: ${activity.javaClass.simpleName} Categories: ${activity.intent.categories} Stack Count: ${QuickDeliveryLib.stackManager.getActivityStackCount()}")
					return false
				}
				Utils.trackAppLaunchFromProcessDeath(activity.componentName.shortClassName)
				openHomeScreen(applicationContext, hashMapOf(SESSION_LOCATION_REFRESH to true), true)

				return true
			}

			override suspend fun logoutUser(): Boolean = AppUserState.logoutUser(false)

			override suspend fun doOnLogout() {
				PreferencesManager.removeNow(LocationHelper.CURRENT_ADDRESS_ID)
				withContext(Dispatchers.Main) {
					AeroBar.removeAerobarAndNotify()
					AeroBarV2.clearAllAerobarAndObservables()
					ChatSdk.resetChatSdk()
				}
			}

			override fun handleDeeplink(context: Context?, deeplink: String?, extraParams: Map<String, Any>?) {
				safeLet(context, deeplink) { ctx, link ->
					DeeplinkHelper.handleDeeplinkActionData(ctx, link, extraParams)
				}
			}

			override fun trackDeeplinkFailure(context: Context, deeplink: String, isExternal: Boolean) =
				DeeplinkAnalytics.trackDeeplinkFailure(
					context,
					deeplink,
					if (isExternal) DeeplinkErrorType.EXTERNAL_UNSUPPORTED else DeeplinkErrorType.IN_APP_LINK_UNSUPPORTED
				)

			override fun isAeroBarSupported(activity: Activity?): Boolean = activity is AeroBarObservableV2

			override fun saveAddress(address: Address) {
				LocationHelper.saveAddress(address)
			}

			override fun addAppStartListeners() {
				AppStartListenersHelper.init()
			}

			override fun removeAppStartListeners() {
				AppStartListenersHelper.removeListeners()
			}

			override fun isDegradedAppLaunch(): Boolean = (remoteConfigUtils
				.getConfigJsonString(IS_DEGRADED_MODE_ENABLED)
				.toBoolean() && DeeplinkAnalytics.sourceDeeplink != null) || isSourceDeeplinkDegraded()

			override fun isNewCartOrderItemEnabled(): Boolean = remoteConfigUtils.isNewCartOrderItemEnabled()
		}
	}

	@MainThread
	private fun initQuickDeliveryAndDependents() {
		startApplicationSubTrace(ApplicationOnCreate.QD_AND_DEPENDENTS)
		QuickDeliveryLib.init(this, false, quickDeliveryCallback)
		endApplicationSubTrace(ApplicationOnCreate.QD_AND_DEPENDENTS)
	}

	@MainThread
	private fun initHostAppConstants() {
		fun getClientRequestKey(): String {
			return StringBuilder()
				.append(CLIENT_REQUEST_KEY_PART_1)
				.append(CLIENT_REQUEST_KEY_PART_2.reversed())
				.append(CLIENT_REQUEST_KEY_PART_3)
				.append(CLIENT_REQUEST_KEY_PART_4.reversed())
				.toString()
		}

		HostAppHelper.setHostAppConstants(
			HostAppConstants(
				HostAppType.BLINKIT,
				HostAppFlavor.getHostAppFlavor(BuildConfig.FLAVOR),
				getClientRequestKey(),
				AppVersion(BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME),
				AppVersion(BuildConfig.RN_BUNDLE_VERSION_CODE, BuildConfig.RN_BUNDLE_VERSION_NAME),
				BuildConfig.VERSION_CODE_API
			)
		)
	}

	@MainThread
	private fun initPreferences() {
		startApplicationSubTrace(ApplicationOnCreate.PREFERENCES)

		// Needed for Android Libs to work. TODO: Migrate to Android Libs PreferencesManager
		com.blinkit.preferences.PreferencesManager.init(this)
		QuickDeliveryLib.initPreferences()

		endApplicationSubTrace(ApplicationOnCreate.PREFERENCES)
	}

	@MainThread
	private fun initRemoteConfig() {
		startApplicationSubTrace(ApplicationOnCreate.REMOTE_CONFIG)

		remoteConfigUtils.init()
		QuickDeliveryLib.initRemoteConfig()

		endApplicationSubTrace(ApplicationOnCreate.REMOTE_CONFIG)
	}

	@MainThread
	private fun initJumbo() {
		startApplicationSubTrace(ApplicationOnCreate.JUMBO)

		Jumbo.initialize(JumboAppCommunicatorImpl(this))

		endApplicationSubTrace(ApplicationOnCreate.JUMBO)

		BUncaughtExceptionHandler.init(this)
	}

	@MainThread
	private fun initAnalyticsManagers() {
		startApplicationSubTrace(ApplicationOnCreate.ANALYTICS_MANAGERS)

		QuickDeliveryLib.initAnalyticsMainThread()

		endApplicationSubTrace(ApplicationOnCreate.ANALYTICS_MANAGERS)
	}

	private fun initGlobalAppStore() {
		QuickDeliveryLib.initGlobalAppStore()
	}

	private fun initRemoteConfigDependents() {
		QuickDeliveryLib.initRemoteConfigDependents()
		initKarmaSdk()
	}

	private fun initDatabaseAndDependents() {
		startApplicationSubTrace(ApplicationOnCreate.APPLICATION_DATABASE)
		DatabaseManager.init(this)
		AeroBarCacheHelper.init()
		endApplicationSubTrace(ApplicationOnCreate.APPLICATION_DATABASE)

		startApplicationSubTrace(ApplicationOnCreate.QD_DATABASE)
		QuickDeliveryLib.initDatabaseAndDependents()
		endApplicationSubTrace(ApplicationOnCreate.QD_DATABASE)
	}

	private fun initUIKitAndDependents() {
		initDeviceDetails()

		initImageLoader()

		runBlocking {
			mutableListOf<Pair<String, suspend () -> Unit>>().apply {
				add(ApplicationOnCreate.UI_KIT to {
					UIKit.initialize(
						this@BlinkitApplication, QuickDeliveryLib.getUIKitBridgeProvider(UIKitBridgeProviderImpl)
					)

					QuickDeliveryLib.initUIKitAndDependents()
				})
				add(ApplicationOnCreate.SPLASH_PRELOAD to { initSplashPreload() })
			}.map { launch(Dispatchers.IO) { runCatchingWithLog(it.first) { it.second() } } }.joinAll()
		}
	}

	private fun initTransformers() {
		QuickDeliveryLib.initTransformers()
	}

	@MainThread
	private fun initNetworkKitAndDependents() {
		startApplicationSubTrace(ApplicationOnCreate.QD_NETWORK_KIT)
		QuickDeliveryLib.initNetworkKitAndDependents()
		endApplicationSubTrace(ApplicationOnCreate.QD_NETWORK_KIT)

		runBlocking {
			val functionList = mutableListOf<Pair<String, suspend () -> Unit>>().apply {
				add(ApplicationOnCreate.NOTIFICATION to { initNotifications() })
				add(ApplicationOnCreate.JUMBO_SESSION to { initJumboAndDependents() })
				add(ApplicationOnCreate.PAYMENTS to { PaymentsGlobalStore.initCommunicator(PaymentSdkCommunicatorImpl()) })
			}.map { launch(Dispatchers.IO) { runCatchingWithLog(it.first) { it.second() } } }.toMutableList()

			functionList.add(launch(Dispatchers.Main.immediate) {
				runCatchingWithLog(ApplicationOnCreate.DROID_LIBS_NETWORK_KIT) {
					// Needed for Non Play-Store In App Updates of Android Libs to work. TODO: Migrate to Android Libs NetworkKit
					NetworkKit.init(this@BlinkitApplication, object: NetworkKitPreferences {
						override fun getAppVersionCode(): Int = BuildConfig.VERSION_CODE
						override fun getAppVersionName(): String = BuildConfig.VERSION_NAME
						override fun getAppClient(): String = NetworkConstants.HeaderValues.CLIENT_ID
						override fun isNotificationNetworkLoggingEnabled(): Boolean = false
					})
					AppForegroundTriggerManager.init()
				}
			})

			functionList.joinAll()
		}

		initLottieLib()
	}

	private fun initAnalyticsAndDependents() {
		startApplicationSubTrace(ApplicationOnCreate.ANALYTICS_LIB)

		QuickDeliveryLib.initAnalyticsAndDependents()
		Utils.addDefaultEventDestinations()

		endApplicationSubTrace(ApplicationOnCreate.ANALYTICS_LIB)

		runBlocking {
			val clients = mutableListOf<Pair<String, suspend () -> AnalyticsClient>>().apply {
				add(ApplicationOnCreate.FIREBASE to { FirebaseClient(applicationContext) })
				add(ApplicationOnCreate.APPSFLYER to { AppsFlyerClient(applicationContext) })
				add(ApplicationOnCreate.CLEVERTAP to { ClevertapClient(applicationContext) })
			}.map { async(Dispatchers.IO) { runCatchingWithLog(it.first) { it.second() } } }.awaitAll().filterNotNull()
			BlinkitAnalyticsLib.addHostClients(clients)
		}

		AnalyticsConfigFetcher.retrieveAnalyticsConfigFromCache(this)

		BlinkitAnalyticsLib.analyticsModelProvider(
			AnalyticsInitModel(remoteConfigUtils.analyticsConfigCacheExpiryMillis,
				DeviceInfo.getAdvertisingId().takeIf { it != DeviceInfo.DEFAULT })
		)
	}

	private fun initUserDataAndDependents() {
		val userDataModel = UserDataModel(
			LocationDetails(
				LocationHelper.getCurrentLat().toDoubleOrNull() ?: 0.0,
				LocationHelper.getCurrentLong().toDoubleOrNull() ?: 0.0,
				LocationHelper.getCurrentAddress()
			),
			UserAddress(
				addressId = LocationHelper.getCurrentAddressId(), location = LocationDetails(
					LocationHelper.getCurrentLat().toDoubleOrNull() ?: 0.0,
					LocationHelper.getCurrentLong().toDoubleOrNull() ?: 0.0,
					LocationHelper.getCurrentAddress()
				), label = LocationHelper.getAddressLabel(), addressLineFirst = PreferencesManager.get(
					SharedPrefsKeys.ADDRESS_LINE_FIRST, null
				), recepientName = LocationHelper.getRecipientsName()
			),
			UserDetails(
				ContactDetails(
					PreferencesManager.get(SharedPrefsKeys.USER_PHONE, ""), ""
				), PreferencesManager.get(SharedPrefsKeys.USER_NAME, "")
			),
		)

		QuickDeliveryLib.initUserDataAndDependents(userDataModel)
	}

	private fun initSplashPreload() {
		splashUtils.preloadActiveSplashAd(this)
	}

	private fun initNotifications() {
		startApplicationSubTrace(ApplicationOnCreate.FIREBASE_NOTIFICATION)
		BaseFcmService.initFcm(this)
		endApplicationSubTrace(ApplicationOnCreate.FIREBASE_NOTIFICATION)

		startApplicationSubTrace(ApplicationOnCreate.CLEVERTAP_NOTIFICATION)
		ClevertapManager.init(this, remoteConfigUtils)
		endApplicationSubTrace(ApplicationOnCreate.CLEVERTAP_NOTIFICATION)
	}

	private fun initJumboAndDependents() {
		startApplicationSubTrace(ApplicationOnCreate.JUMBO_SESSION)
		if (Jumbo.isSessionValid().not()) {
			Jumbo.updateSessionId()
			Jumbo.scheduleJumboSyncService(JUMBO_SYNC_DURATION)
		}
		endApplicationSubTrace(ApplicationOnCreate.JUMBO_SESSION)

		initChat()
	}

	private fun initCrashlyticsAndAnalyticsKeys() {
		runBlocking {
			mutableListOf<Pair<String, suspend () -> Unit>>().apply {
				add(ApplicationOnCreate.FIREBASE_INSTANCE_ID to { fetchFirebaseInstanceId() })
				add(ApplicationOnCreate.ANDROID_ID to {
					DeviceInfo.getAndroidId()
					Analytics.FIREBASE.setKey(
						DeviceInfoConstants.ANDROID_ID, PreferencesManager.get(
							DeviceInfoConstants.ANDROID_ID, NetworkConstants.HeaderValues.DEFAULT_VALUE
						)
					)
				})
				add(ApplicationOnCreate.USER_ID to {
					PreferencesManager.getLong(SharedPrefsKeys.USER_ID, 0).takeIf { it > 0 }?.toString()?.let {
						CrashMonitoring.FIREBASE.setUserId(it)
						Analytics.FIREBASE.setUserId(it)
					}
					PreferencesManager.get(PREF_KEY_JUMBO_ADV_ID, null).takeIf { it.isNotEmpty() }?.let {
						CrashMonitoring.FIREBASE.setKey(NetworkConstants.Headers.DEVICE_ID, it)
					}
				})
			}.map { launch(Dispatchers.IO) { runCatchingWithLog(it.first) { it.second() } } }.joinAll()
		}
	}

	private fun initKarmaSdk() {
		val isKarmaEnabled = remoteConfigUtils.isKarmaSdkEnabled

		startApplicationSubTrace(
			ApplicationOnCreate.KARMA, hashMapOf(ApplicationOnCreate.IS_KARMA_ENABLED to isKarmaEnabled.toString())
		)

		if (isKarmaEnabled) KarmaSdk.initialise(KarmaSdkBridgeImpl())

		endApplicationSubTrace(ApplicationOnCreate.KARMA)
	}

	private fun initPlaces() {
		Places.initialize(this, getString(R.string.maps_api_key))
	}

	private fun initLeakCanary() {
		if (BuildConfig.DEBUG) {
			LeakCanaryInitializer.configureLeakCanary()
		}
	}

	private fun initDeviceDetails() {
		startApplicationSubTrace(ApplicationOnCreate.DEVICE_DETAILS)
		DeviceDetails.init(this, HostAppHelper.isLoggingEnabled())
		endApplicationSubTrace(ApplicationOnCreate.DEVICE_DETAILS)
	}

	private fun initImageLoader() {
		startApplicationSubTrace(ApplicationOnCreate.IMAGE_LOADER)
		ZImageLoader.initialise(this)
		endApplicationSubTrace(ApplicationOnCreate.IMAGE_LOADER)
	}

	private fun initPluto() {
		startApplicationSubTrace(ApplicationOnCreate.PLUTO)

		if (HostAppHelper.isLoggingEnabled()) {
			if (BuildConfig.DEBUG) {
				Pluto
					.Installer(this)
					.addPlugin(PlutoExceptionsPlugin("exceptions"))
					.addPlugin(PlutoLayoutInspectorPlugin("layout-inspector"))
					.install()
			} else {
				Pluto.Installer(this).addPlugin(PlutoExceptionsPlugin("exceptions")).install()
			}
		}

		endApplicationSubTrace(ApplicationOnCreate.PLUTO)
	}

	private fun initChat() {
		startApplicationSubTrace(ApplicationOnCreate.ZCOMMONS)
		ZCommons.initializeApp(this, ZCommonsCommunicatorImpl, ZCommonsCommunicatorImpl, ChatCoreNetworkConstants.CHAT)
		endApplicationSubTrace(ApplicationOnCreate.ZCOMMONS)

		startApplicationSubTrace(ApplicationOnCreate.CHAT)
		ChatSdk.initialize(this, ZomatoChatSdkImpl(remoteConfigUtils.shouldTriggerWebViewFallback))
		endApplicationSubTrace(ApplicationOnCreate.CHAT)
	}

	private fun initAppIconUtil() {
		AppIconUtil.initialize(this)
	}

	private fun initLottieLib() {
		startApplicationSubTrace(ApplicationOnCreate.LOTTIE)
		Lottie.initialize(LottieConfig.Builder().setNetworkFetcher(BLottieNetworkFetcherImpl()).build())
		endApplicationSubTrace(ApplicationOnCreate.LOTTIE)
	}

	private fun fetchFirebaseInstanceId() {
		Analytics.FIREBASE.getInstanceId { PreferencesManager.putString(Constants.FIREBASE_APP_INSTANCE_ID, it) }
	}

	@SuppressLint("FirebaseCrashLoggerLogUsage")
	private fun isMainProcess(): Boolean = try {
		(getSystemService(ACTIVITY_SERVICE) as? ActivityManager)?.runningAppProcesses?.any {
			it.pid == Process.myPid() && it.processName == packageName
		} ?: false
	} catch (e: Exception) {
		CrashMonitoring.FIREBASE.logException(Throwable("isMainProcess: ${e.message}"))
		false
	}

	override fun onTrimMemory(level: Int) {
		super.onTrimMemory(level)
		dropBreadCrumb(UIEvent.ON_TRIM_MEMORY, level.toString())
		try {

			// gets this Callback when the UI gets hidden, to avoid app kill experience while app icon switch
			if (level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
				AppIconUtil.updateAppIcon(this)
			}

			if (level != TRIM_MEMORY_UI_HIDDEN && level >= TRIM_MEMORY_RUNNING_LOW) {
				BlinkitCommonsKitInit.resetGson()
			}

			if (isMainProcess() && QuickDeliveryLib.stackManager.isAppLaunched()) {
				GlideApp.get(this).onTrimMemory(level)
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun onLowMemory() {
		super.onLowMemory()
		dropBreadCrumb(UIEvent.ON_LOW_MEMORY)
		try {
			if (isMainProcess()) {
				GlideApp.get(this).onLowMemory()

				// clearing LottieComposition in-memory cache size
				evictLottieInMemoryCache()
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	override fun getOkHttpClient(): OkHttpClient =
		createThirdPartyOkHttpClient(NetworkConstants.BLINKIT_CDN_TAG, listOf(ImageInterceptor()))

	override fun getCrossFadeConfig(): CrossFadeConfig = CrossFadeConfig(true, 400)

	override fun getDiskCacheSizeInMbs(): Int =
		getDeviceClassificationCount(DeviceClassificationType.ImageCacheSizeInMbs).toInt()

	override fun onLoadFailed(uri: String, e: Exception?, causes: List<Throwable>?) {
		val tailException = causes?.lastOrNull() ?: e

		// Don't track failures because of internet connectivity
		if (tailException is UnknownHostException) return

		if (uri.isEmpty() || uri == "null") return

		Timber.e(Throwable("Loading Failed for $uri because ${e?.message}", tailException))
	}

	override fun onException(e: Throwable) {
		Timber.e(e)
	}

	private fun startApplicationSubTrace(subTraceName: String, attrs: HashMap<String, String>? = null) {
		AnalyticsPerformanceManager.startSubTrace(ApplicationOnCreate.NAME, subTraceName)
		AnalyticsPerformanceManager.putSubTraceAttributes(ApplicationOnCreate.NAME, subTraceName, attrs ?: emptyMap())
	}

	private fun endApplicationSubTrace(subTraceName: String) {
		AnalyticsPerformanceManager.endSubTrace(ApplicationOnCreate.NAME, subTraceName)
	}

	private suspend inline fun <R> runCatchingWithLog(name: String, crossinline block: suspend () -> R): R? = try {
		startApplicationSubTrace(name)
		block()
	} catch (e: Exception) {
		Timber.e(e)

		TrackingUtils.trackErrorToJumbo(
			eventName = Name.APP_STARTUP_ERROR, payload = hashMapOf(
				ERROR_TYPE to name,
				ERROR_MESSAGE to e.message,
				ERROR_CONTEXT to StackTrace(e.stackTraceToString()).toJSONObject(),
			)
		)
		null
	} finally {
		endApplicationSubTrace(name)
	}

	private fun dropBreadCrumb(@UIEvent event: String, description: String? = null) {
		CrashMonitoring.FIREBASE.dropUIBreadCrumb(
			UIType.APPLICATION, event, javaClass.canonicalName ?: javaClass.simpleName, description
		)
	}

	private fun evictLottieInMemoryCache() {
		/**
		Setting the size to 1 trims down the list size to 1, eventually releasing memory.
		Then, setting the default size to 20 for upcoming Lottie animations to cache.
		 */
		LottieCompositionFactory.setMaxCacheSize(1)
		LottieCompositionFactory.setMaxCacheSize(20)
	}

	companion object {

		private const val CLIENT_REQUEST_KEY_PART_1 = "4e9f0f83-"
		private const val CLIENT_REQUEST_KEY_PART_2 = "b674-dee4"
		private const val CLIENT_REQUEST_KEY_PART_3 = "-9027-"
		private const val CLIENT_REQUEST_KEY_PART_4 = "33b046cbf6f0"

		private lateinit var instance: BlinkitApplication

		fun getApplicationContext(): Context = instance.applicationContext
	}
}
