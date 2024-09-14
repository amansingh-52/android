package com.grofers.customerapp.utils

import com.blinkit.base.utility.constants.MediaType
import com.blinkit.base.utility.extensions.toObject
import com.blinkit.blinkitCommonsKit.common.models.MissingLocationPermissionPromptData
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.ui.snippets.typeUploadFile.PrintCompressionConfigData
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.helpers.RemoteConfigJsonHelper
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.get
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.grofers.blinkitanalytics.base.init.AnalyticsInitConstants
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.location.models.LocationConfigs
import com.grofers.customerapp.common.models.appIcons.AppIconPayload
import com.grofers.customerapp.common.models.cart.DialogBoxData
import com.grofers.customerapp.common.models.notification.NotificationChannels
import com.grofers.customerapp.common.monitoring.DroidLibsMonitoringCallback.MonitoringConfig
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse.SplashAdData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class RemoteConfigUtils {

	private var firebaseRemoteConfig: FirebaseRemoteConfig? = null

	private val mediaThresholdConfigHelper by lazy { RemoteConfigJsonHelper.create<Map<String, Long>>() }

	private val monitoringConfigHelper by lazy { RemoteConfigJsonHelper.create<MonitoringConfig>() }

	fun init() {
		initFirebaseRemoteConfig()
	}

	private fun initFirebaseRemoteConfig() {

		firebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

		val configSettings = FirebaseRemoteConfigSettings.Builder().build()
		firebaseRemoteConfig?.setConfigSettingsAsync(configSettings)

		//setting default values for config
		firebaseRemoteConfig
			?.setDefaultsAsync(R.xml.remote_config_defaults)
			?.addOnFailureListener { e -> Timber.i("Remote Config Defaults Error: ${e.message}") }
			?.addOnSuccessListener { Timber.i("Remote Config Defaults set") }

		//activating last fetched config
		activateRemoteConfig()

		fetchFirebaseRemoteConfig()
	}

	private fun activateRemoteConfig(onSuccessfulCallback: (() -> Unit)? = null) {
		firebaseRemoteConfig?.activate()?.addOnFailureListener { e ->
			Timber.i("Remote Config Activation Error: ${e.message}")
			Timber.e(e)
		}?.addOnSuccessListener {
			Timber.i("Remote Config activated")
			onSuccessfulCallback?.invoke()
		}
	}

	private fun fetchFirebaseRemoteConfig() {
		//Fetch config from Firebase
		//setting cache_expiration to 0 in DEBUG mode and getting it from config in production.
		// @see <a href="https://firebase.google.com/docs/remote-config/android#caching">Official Doc</a>
		val firebaseCacheExpiration = if (BuildConfig.DEBUG) 0L else firebaseRemoteConfig?.getLong(
			CACHE_EXPIRATION
		)
		firebaseCacheExpiration?.let {
			firebaseRemoteConfig?.fetch(it)?.addOnSuccessListener {
				Timber.i("Remote Config Fetch success")
				activateRemoteConfig { performOnLatestConfigActivated() }
			}?.addOnFailureListener { e ->
				Timber.i("Remote Config Fetch Error: ${e.message}")
				Timber.e(e)
				activateRemoteConfig()
			}
		}
	}

	private fun performOnLatestConfigActivated() {
		AppIconUtil.saveAppIconToSharedPref(getAppIcons())
	}

	val missingPermissionPromptInfo: MissingLocationPermissionPromptData?
		get() {
			val jsonString = firebaseRemoteConfig?.getString(MISSING_PERMISSION_PROMPT_DATA)
			return try {
				val gson = GsonBuilder().create()
				gson.fromJson(jsonString, object: TypeToken<MissingLocationPermissionPromptData?>() {}.type)
			} catch (json: JsonSyntaxException) {
				null
			}
		}
	val webInternalDomains: String?
		get() = firebaseRemoteConfig?.getString(WEB_INTERNAL_DOMAINS)
	val webWhitelistedDomains: String?
		get() = firebaseRemoteConfig?.getString(WEB_WHITELISTED_DOMAINS)
	val privacyPolicyUrl: String?
		get() = firebaseRemoteConfig?.getString(LINK_PRIVACY_POLICY)
	val termsAndConditionsUrl: String?
		get() = firebaseRemoteConfig?.getString(LINK_TERMS_AND_CONDITIONS)
	val showInAppUpdate: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(SHOW_APP_UPDATE_IN_PROFILE)
	val showAccountPrivacy: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(SHOW_ACCOUNT_PRIVACY_IN_PROFILE)
	val showAppRating: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(SHOW_APP_RATING)
	val isMaxRecycledViewsSizeChangesEnabled: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(ENABLE_MAX_RECYCLED_VIEWS_POOL_SIZE_CHANGES)
	val analyticsConfigCacheExpiryMillis: Long
		get() = firebaseRemoteConfig?.getLong(ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS)
			?: AnalyticsInitConstants.defaultConfigExpiryTime
	val isNotificationDeferEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(IS_NOTIFICATION_DEFER_ENABLED) ?: false
	val isLoginWithZEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(IS_LOGIN_WITH_Z_ENABLED) ?: false
	val getMinAppLaunchCountForNotificationPrompt: Long
		get() = firebaseRemoteConfig?.getLong(MIN_APP_LAUNCH_COUNT_FOR_NOTIFICATION_PROMPT)?.takeIf { it > 0 } ?: 3
	val shouldTriggerWebViewFallback: Boolean
		get() = firebaseRemoteConfig?.getBoolean(SHOULD_TRIGGER_WEB_VIEW_FALLBACK_FOR_SUPPORT) ?: true

	fun fetchEnableDeviceLocationRequestMessage(): String? {
		return firebaseRemoteConfig?.getString(ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE)
	}

	fun accurateLocationEnabled(): Boolean? {
		return firebaseRemoteConfig?.getBoolean(ACCURATE_LOCATION_ENABLED)
	}

	val noNotificationData: DialogBoxData
		get() {
			val value = firebaseRemoteConfig?.getString(NO_NOTIFICATION_DATA)
			val dialogBoxData: DialogBoxData = try {
				Gson().fromJson(value, DialogBoxData::class.java)
			} catch (e: Exception) {
				e.printStackTrace()
				DialogBoxData()
			}
			return dialogBoxData
		}

	val notificationChannelData: NotificationChannels
		get() {
			val value = firebaseRemoteConfig?.getString(NOTIFICATION_CHANNELS)
			val notificationChannels: NotificationChannels = try {
				Gson().fromJson(value, NotificationChannels::class.java)
			} catch (e: Exception) {
				e.printStackTrace()
				NotificationChannels()
			}
			return notificationChannels
		}

	val locationConfigData: LocationConfigs
		get() {
			val value = firebaseRemoteConfig?.getString(LOCATION_CONFIGS)
			val locationConfigs: LocationConfigs = try {
				Gson().fromJson(value, LocationConfigs::class.java)
			} catch (e: Exception) {
				e.printStackTrace()
				LocationConfigs()
			}
			return locationConfigs
		}

	val nonSupportedBlinkitDeeplinks: Map<*, *>?
		get() {
			val value = firebaseRemoteConfig?.getString(NON_SUPPORTED_BLINKIT_DEEPLINKS)
			return try {
				Gson().fromJson(value, Map::class.java)
			} catch (e: Exception) {
				Timber.e(e)
				null
			}
		}

	suspend fun getPrintCompressionConfigData(): PrintCompressionConfigData {
		val value = firebaseRemoteConfig?.getString(PRINT_COMPRESSION_CONFIG)
		return withContext(Dispatchers.IO) {
			val printCompressionConfigs: PrintCompressionConfigData = try {
				Gson().fromJson(value, PrintCompressionConfigData::class.java)
			} catch (e: Exception) {
				Timber.e(e)
				PrintCompressionConfigData()
			}
			printCompressionConfigs
		}
	}

	val appRefreshTimeInMs: Long
		get() = firebaseRemoteConfig?.getLong(APP_REFRESH_TIME_IN_MS) ?: AppRefreshHelper.DEFAULT_REFRESH_TIME

	fun getConfigJsonString(parameterName: String?): String? =
		parameterName?.let { firebaseRemoteConfig?.getString(it) }

	val viewCacheEnabledPages: List<String>?
		get() {
			val value = firebaseRemoteConfig?.getString(VIEW_CACHE_ENABLED_PAGES)
			return try {
				Gson().fromJson(value, object: TypeToken<List<String>>() {}.type)
			} catch (e: Exception) {
				e.printStackTrace()
				listOf()
			}
		}

	fun getDynamicSplashData(): List<SplashAdData>? {
		val value = firebaseRemoteConfig?.getString(DYNAMIC_SPLASH)
		return try {
			BlinkitCommonsKitInit.gson.fromJson(value, object: TypeToken<List<SplashAdData>?>() {}.type)
		} catch (t: Throwable) {
			Timber.e(t)
			listOf()
		}
	}

	fun getConfigJsonLong(parameterName: String?): Long? = parameterName?.let { firebaseRemoteConfig?.getLong(it) }

	fun isNewRuleSetEvaluatorEnabled(): Boolean =
		firebaseRemoteConfig?.getBoolean(ENABLE_NEW_RULE_SET_EVALUATOR) ?: false

	fun isAvifImageEnabled(): Boolean = firebaseRemoteConfig?.getBoolean(IS_AVIF_IMAGE_ENABLED) ?: false

	fun isNewCartOrderItemEnabled(): Boolean = firebaseRemoteConfig?.getBoolean(USE_NEW_CART_ORDER_ITEM) ?: true

	fun getMediaFileSizeThreshold(@MediaType mediaType: String): Long? =
		getConfigJsonString(MEDIA_SIZE_THRESHOLD_IN_KB)?.let {
			mediaThresholdConfigHelper.getConvertedValue(it)?.get(mediaType.lowercase())
		}

	fun getLoginDisabledCountries(): List<Int>? =
		firebaseRemoteConfig?.getString(LOGIN_DISABLED_COUNTRIES)?.toObject<List<Int>>()

	fun shouldHandleAllUnicornWebViewErrors() =
		firebaseRemoteConfig?.getBoolean(SHOULD_HANDLE_ALL_UNICORN_WEB_VIEW_ERRORS)

	private fun getAppIcons(): List<AppIconPayload> {
		val value = firebaseRemoteConfig?.getString(APP_ICON_V3)
		val appIcons: List<AppIconPayload> = try {
			BlinkitCommonsKitInit.gson.fromJson(value, object: TypeToken<List<AppIconPayload>?>() {}.type)
		} catch (e: Exception) {
			e.printStackTrace()
			emptyList()
		}
		return appIcons
	}

	fun getMonitoringConfig(): MonitoringConfig? = firebaseRemoteConfig
		?.get(MONITORING_CONFIG)
		?.takeIf { it.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE }
		?.asString()
		?.let { monitoringConfigHelper.getConvertedValue(it) }

	companion object Parameters {

		const val CACHE_EXPIRATION = "cache_expiration_seconds"
		const val WEB_INTERNAL_DOMAINS = "web_internal_domains"
		const val WEB_WHITELISTED_DOMAINS = "web_whitelisted_domains"
		const val LINK_PRIVACY_POLICY = "link_privacy_policy"
		const val LINK_TERMS_AND_CONDITIONS = "link_terms_and_conditions"
		const val ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS = "analytics_config_cache_expiry_millis"
		const val NO_NOTIFICATION_DATA = "no_notification_data"
		const val NOTIFICATION_CHANNELS = "notification_channels"
		const val ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE = "enable_device_location_request_message"
		const val MISSING_PERMISSION_PROMPT_DATA = "missing_permission_prompt_data"
		const val ACCURATE_LOCATION_ENABLED = "accurate_location_enabled"
		const val LOCATION_CONFIGS = "location_configs"
		const val IS_NOTIFICATION_DEFER_ENABLED = "is_notif_defer_enabled"
		const val IS_LOGIN_WITH_Z_ENABLED = "is_login_with_z_enabled"
		const val MIN_APP_LAUNCH_COUNT_FOR_NOTIFICATION_PROMPT = "min_app_launch_count_for_notification_prompt"
		const val NON_SUPPORTED_BLINKIT_DEEPLINKS = "non_supported_blinkit_deeplinks"
		const val PRINT_COMPRESSION_CONFIG = "print_compression_config"
		const val VIEW_CACHE_ENABLED_PAGES = "view_cache_enabled_pages"
		const val SHOW_APP_UPDATE_IN_PROFILE = "show_app_update_in_profile"
		const val SHOW_APP_RATING = "show_app_rating"
		const val SHOW_ACCOUNT_PRIVACY_IN_PROFILE = "show_account_privacy_in_profile"
		const val APP_REFRESH_TIME_IN_MS = "app_refresh_time_in_ms"
		const val ENABLE_NEW_RULE_SET_EVALUATOR = "enable_new_rule_set_evaluator"
		const val IS_AVIF_IMAGE_ENABLED = "is_avif_image_enabled"
		const val SHOULD_TRIGGER_WEB_VIEW_FALLBACK_FOR_SUPPORT = "should_trigger_web_view_fallback_for_support"
		const val MAX_NETWORK_RETRY_THROTTLE_DELAY = "max_network_retry_throttle_delay"
		const val NETWORK_RETRY_THROTTLE_TIME_MULTIPLIER = "network_retry_throttle_time_multiplier"
		const val IS_DEGRADED_MODE_ENABLED = "is_degraded_mode_enabled"
		const val USE_NEW_CART_ORDER_ITEM = "use_new_cart_order_item"
		const val IS_SAVED_ADDRESS_IN_LOCATION_SEARCH_ENABLED = "is_saved_address_in_location_search_enabled"
		const val DYNAMIC_SPLASH = "dynamic_splash"
		const val SHOULD_USE_CUSTOM_EXO_DATA_SOURCE = "should_use_custom_exo_data_source"
		const val MEDIA_SIZE_THRESHOLD_IN_KB = "media_size_threshold_in_kb"
		const val APP_ICON_V3 = "app_icon_v3"
		const val ENABLE_MAX_RECYCLED_VIEWS_POOL_SIZE_CHANGES = "enable_max_recycled_views_pool_size_changes"
		const val LOGIN_DISABLED_COUNTRIES = "login_disabled_countries"
		const val MONITORING_CONFIG = "monitoring_config"
		const val SHOULD_HANDLE_ALL_UNICORN_WEB_VIEW_ERRORS = "should_handle_all_unicorn_web_view_errors"
	}
}
