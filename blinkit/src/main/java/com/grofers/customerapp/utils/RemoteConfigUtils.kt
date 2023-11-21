package com.grofers.customerapp.utils

import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.common.models.MissingLocationPermissionPromptData
import com.blinkit.blinkitCommonsKit.ui.snippets.typeUploadFile.PrintCompressionConfigData
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.grofers.blinkitanalytics.base.init.AnalyticsInitConstants
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.location.models.LocationConfigs
import com.grofers.customerapp.common.models.appIcons.AppIcon
import com.grofers.customerapp.common.models.appIcons.toAppIcon
import com.grofers.customerapp.common.models.cart.DialogBoxData
import com.grofers.customerapp.common.models.notification.NotificationChannels
import com.grofers.customerapp.utils.RemoteConfigUtils.Parameters.APP_ICON
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class RemoteConfigUtils {

	private var firebaseRemoteConfig: FirebaseRemoteConfig? = null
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

	fun init() {
		initFirebaseRemoteConfig()
	}

	private fun activateRemoteConfig() {
		firebaseRemoteConfig
			?.activate()
			?.addOnFailureListener { e -> Timber.i("Remote Config Activation Error: ${e.message}") }
			?.addOnSuccessListener { Timber.i("Remote Config activated") }
	}

	private fun fetchFirebaseRemoteConfig() {
		//Fetch config from Firebase
		//setting cache_expiration to 0 in DEBUG mode and getting it from config in production.
		// @see <a href="https://firebase.google.com/docs/remote-config/android#caching">Official Doc</a>
		val firebaseCacheExpiration = if (BuildConfig.DEBUG) 0L else firebaseRemoteConfig?.getLong(
			Parameters.CACHE_EXPIRATION
		)
		firebaseCacheExpiration?.let {
			firebaseRemoteConfig?.fetch(it)?.addOnSuccessListener {
				Timber.i("Remote Config Fetch success")
				activateRemoteConfig()
			}?.addOnFailureListener { e ->
				Timber.i("Remote Config Fetch Error: ${e.message}")
				Timber.e(e)
				activateRemoteConfig()
			}
		}
	}

	val missingPermissionPromptInfo: MissingLocationPermissionPromptData?
		get() {
			val jsonString = firebaseRemoteConfig?.getString(Parameters.MISSING_PERMISSION_PROMPT_DATA)
			return try {
				val gson = GsonBuilder().create()
				gson.fromJson(jsonString, object: TypeToken<MissingLocationPermissionPromptData?>() {}.type)
			} catch (json: JsonSyntaxException) {
				null
			}
		}
	val webInternalDomains: String?
		get() = firebaseRemoteConfig?.getString(Parameters.WEB_INTERNAL_DOMAINS)
	val webWhitelistedDomains: String?
		get() = firebaseRemoteConfig?.getString(Parameters.WEB_WHITELISTED_DOMAINS)
	val privacyPolicyUrl: String?
		get() = firebaseRemoteConfig?.getString(Parameters.LINK_PRIVACY_POLICY)
	val termsAndConditionsUrl: String?
		get() = firebaseRemoteConfig?.getString(Parameters.LINK_TERMS_AND_CONDITIONS)
	val mapType: MapTypes
		get() = MapTypes.GOOGLE_MAPS
	val appIcon: AppIcon
		get() = when {
			BuildConfig.FLAVOR == HostAppFlavor.LIT.flavor -> AppIcon.getDefaultEnabledIcon()
			HostAppHelper.isLoggingEnabled() -> PreferencesManager
				.get(APP_ICON, firebaseRemoteConfig?.getString(APP_ICON))
				.toAppIcon()
			else -> firebaseRemoteConfig?.getString(APP_ICON).toAppIcon()
		}
	val showInAppUpdate: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(Parameters.SHOW_APP_UPDATE_IN_PROFILE)
	val analyticsConfigCacheExpiryMillis: Long
		get() = firebaseRemoteConfig?.getLong(Parameters.ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS)
			?: AnalyticsInitConstants.defaultConfigExpiryTime
	val isKarmaSdkEnabled: Boolean
		get() = firebaseRemoteConfig?.getValue(Parameters.IS_KARMA_SDK_ENABLED)?.let {
			it.takeUnless { it.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC }
		}?.asBoolean() ?: true
	val isNotificationDeferEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(Parameters.IS_NOTIFICATION_DEFER_ENABLED) ?: false
	val isLoginWithZEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(Parameters.IS_LOGIN_WITH_Z_ENABLED) ?: false
	val getMinAppLaunchCountForNotificationPrompt: Long
		get() = firebaseRemoteConfig
			?.getLong(Parameters.MIN_APP_LAUNCH_COUNT_FOR_NOTIFICATION_PROMPT)
			?.takeIf { it > 0 } ?: 3
	val isTrueCallerEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(Parameters.IS_TRUECALLER_ENABLED) ?: false
	val splashType: String
		get() = firebaseRemoteConfig?.getString(Parameters.SPLASH_TYPE)?.takeIf { splashType ->
			splashType in SplashType.values().map { it.name }
		} ?: SplashType.IMAGE.name

	fun fetchEnableDeviceLocationRequestMessage(): String? {
		return firebaseRemoteConfig?.getString(Parameters.ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE)
	}

	fun fetchDeviceLocationFailedMessage(): String? {
		return firebaseRemoteConfig?.getString(Parameters.DEVICE_LOCATION_FAILED_MESSAGE)
	}

	fun accurateLocationEnabled(): Boolean? {
		return firebaseRemoteConfig?.getBoolean(Parameters.ACCURATE_LOCATION_ENABLED)
	}

	val noNotificationData: DialogBoxData
		get() {
			val value = firebaseRemoteConfig?.getString(Parameters.NO_NOTIFICATION_DATA)
			val dialogBoxData: DialogBoxData
			dialogBoxData = try {
				Gson().fromJson(value, DialogBoxData::class.java)
			} catch (e: Exception) {
				e.printStackTrace()
				DialogBoxData()
			}
			return dialogBoxData
		}
	val isSegmentScreenEventsEnabled: Boolean?
		get() = firebaseRemoteConfig?.getBoolean(Parameters.ENABLE_SEGMENT_SCREEN_EVENTS)
	val notificationChannelData: NotificationChannels
		get() {
			val value = firebaseRemoteConfig?.getString(Parameters.NOTIFICATION_CHANNELS)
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
			val value = firebaseRemoteConfig?.getString(Parameters.LOCATION_CONFIGS)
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
			val value = firebaseRemoteConfig?.getString(Parameters.NON_SUPPORTED_BLINKIT_DEEPLINKS)
			return try {
				Gson().fromJson(value, Map::class.java)
			} catch (e: Exception) {
				Timber.e(e)
				null
			}
		}

	suspend fun getPrintCompressionConfigData(): PrintCompressionConfigData {
		val value = firebaseRemoteConfig?.getString(Parameters.PRINT_COMPRESSION_CONFIG)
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

	val isViewCachingEnabled: Boolean
		get() = firebaseRemoteConfig?.getBoolean(Parameters.IS_VIEW_CACHING_ENABLED) ?: false

	val appRefreshTimeInMs: Long
		get() = firebaseRemoteConfig?.getLong(Parameters.APP_REFRESH_TIME_IN_MS)
			?: AppRefreshHelper.DEFAULT_REFRESH_TIME

	fun getConfigJsonString(parameterName: String?): String? =
		parameterName?.let { firebaseRemoteConfig?.getString(it) }

	val viewCacheEnabledPages: List<String>?
		get() {
			val value = firebaseRemoteConfig?.getString(Parameters.VIEW_CACHE_ENABLED_PAGES)
			return try {
				Gson().fromJson(value, object: TypeToken<List<String>>() {}.type)
			} catch (e: Exception) {
				e.printStackTrace()
				listOf()
			}
		}

	fun isNewRuleSetEvaluatorEnabled(): Boolean =
		firebaseRemoteConfig?.getBoolean(Parameters.ENABLE_NEW_RULE_SET_EVALUATOR) ?: false

	fun isAvifImageEnabled(): Boolean = firebaseRemoteConfig?.getBoolean(Parameters.IS_AVIF_IMAGE_ENABLED) ?: false

	enum class MapTypes { GOOGLE_MAPS, MAP_MY_INDIA
	}

	object Parameters {

		const val CACHE_EXPIRATION = "cache_expiration_seconds"
		const val WEB_INTERNAL_DOMAINS = "web_internal_domains"
		const val WEB_WHITELISTED_DOMAINS = "web_whitelisted_domains"
		const val LINK_PRIVACY_POLICY = "link_privacy_policy"
		const val LINK_TERMS_AND_CONDITIONS = "link_terms_and_conditions"
		const val ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS = "analytics_config_cache_expiry_millis"
		const val ENABLE_SEGMENT_SCREEN_EVENTS = "enable_segment_screen_events"
		const val NO_NOTIFICATION_DATA = "no_notification_data"
		const val NOTIFICATION_CHANNELS = "notification_channels"
		const val ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE = "enable_device_location_request_message"
		const val MISSING_PERMISSION_PROMPT_DATA = "missing_permission_prompt_data"
		const val ACCURATE_LOCATION_ENABLED = "accurate_location_enabled"
		const val DEVICE_LOCATION_FAILED_MESSAGE = "device_location_failed_message"
		const val LOCATION_CONFIGS = "location_configs"
		const val IS_KARMA_SDK_ENABLED = "is_karma_sdk_enabled"
		const val IS_NOTIFICATION_DEFER_ENABLED = "is_notif_defer_enabled"
		const val IS_LOGIN_WITH_Z_ENABLED = "is_login_with_z_enabled"
		const val IS_TRUECALLER_ENABLED = "is_truecaller_enabled"
		const val MIN_APP_LAUNCH_COUNT_FOR_NOTIFICATION_PROMPT = "min_app_launch_count_for_notification_prompt"
		const val NON_SUPPORTED_BLINKIT_DEEPLINKS = "non_supported_blinkit_deeplinks"
		const val SPLASH_TYPE = "splash_type"
		const val PRINT_COMPRESSION_CONFIG = "print_compression_config"
		const val IS_VIEW_CACHING_ENABLED = "is_view_caching_enabled"
		const val APP_ICON = "app_icon"
		const val VIEW_CACHE_ENABLED_PAGES = "view_cache_enabled_pages"
		const val SHOW_APP_UPDATE_IN_PROFILE = "show_app_update_in_profile"
		const val APP_REFRESH_TIME_IN_MS = "app_refresh_time_in_ms"
		const val ENABLE_NEW_RULE_SET_EVALUATOR = "enable_new_rule_set_evaluator"
		const val IS_AVIF_IMAGE_ENABLED = "is_avif_image_enabled"
	}
}
