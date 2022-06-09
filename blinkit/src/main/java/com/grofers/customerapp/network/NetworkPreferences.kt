package com.grofers.customerapp.network;

import android.util.Pair
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.helpers.ScreenMetricsHelper
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.network.interceptor.DynamicHeaderInterceptor
import com.grofers.quickdelivery.QuickDeliveryLoggerInterceptors
import com.grofers.quickdelivery.base.networklogger.NetworkLoggerInstance
import com.grofers.quickdelivery.network.authenticator.NetworkAuthKeyInterceptor
import com.grofers.quickdelivery.network.authenticator.NetworkAuthenticator
import com.zomato.commons.network.NetworkPreferencesInterface
import okhttp3.Interceptor
import retrofit2.CallAdapter

internal class NetworkPreferences : NetworkPreferencesInterface {

    override fun isStagingServerEnabled(): Boolean =
        NetworkConstants.HeaderValues.ENABLE_STAGING_COOKIE

    override fun setStagingServerEnabled(flag: Boolean) {
//        setStagingServerEnabledInPrefs(flag);
    }

    override fun getCookieName(): String = NetworkConstants.HeaderValues.COOKIE_NAME
    override fun setStagingServerCookieValue(cookieValue: String) {
//        setStagingServerCookieValueInPrefs(cookieValue);
    }

    override fun getCookieValue(): String = NetworkConstants.HeaderValues.COOKIE_VALUE

    override fun isNetworkLoggingEnabled(): Boolean = NetworkConstants.HeaderValues.LOGGING_ENABLED
    override fun setNetworkLogging(flag: Boolean) {
//        setNetworkLoggingInPrefs(flag);
    }

    /**
     * HTTP Logging Level BODY
     */
    override fun getNetworkLogLevel(): Int = NetworkConstants.HeaderValues.LOGGING_LEVEL
    override fun setNetworkLogLevel(level: Int) {
//        setNetworkLogLevelInPrefs(level);
    }

    override fun getServer(): String = NetworkConstants.HeaderValues.SERVER

    override fun getAPIEndPoint(): String = NetworkConstants.HeaderValues.DEFAULT_API_END_POINT
    override fun setAPIEndPoint(apiEndPoint: String) {
//        setAPIEndPointInPrefs(apiEndPoint);
    }

    override fun isTestBuild(): Boolean =
        NetworkConstants.HeaderValues.SERVER_WITHOUT_VERSION != NetworkConstants.HeaderValues.DEFAULT_API_END_POINT

    override fun getGuestAccessToken(): String = NetworkConstants.HeaderValues.DEFAULT_VALUE
    override fun setGuestAccessToken(accessToken: String) {
//        setGuestAccessTokenInPrefs(accessToken);
    }

    override fun getApiKey(): String = ""

    override fun getClientId(): String = NetworkConstants.HeaderValues.CLIENT_ID

    override fun getSource(): String = NetworkConstants.HeaderValues.SOURCE

    override fun getAppVersion(): Int = NetworkConstants.HeaderValues.APP_VERSION
    override fun setAppVersion(appVersion: Int) {}

    override fun getVersionString(): String = NetworkConstants.HeaderValues.VERSION_STRING

    override fun isBetaVariant(): Boolean = NetworkConstants.HeaderValues.IS_BETA_VARIANT

    override fun isBetaEnabled(): Boolean = NetworkConstants.HeaderValues.IS_BETA_ENABLED
    override fun getAdapters(): MutableList<CallAdapter.Factory>? {
        return null
    }

    override fun setBetaEnabled(enabled: Boolean) {}

    override fun getBetaAppVersion(): Int = NetworkConstants.HeaderValues.BETA_APP_VERSION
    override fun setBetaAppVersion(betaAppVersion: Int) {}

    override fun getCallTimeOut(): Long = NetworkConstants.HeaderValues.TIMEOUT
    override fun getConnectionTimeOut(): Long = NetworkConstants.HeaderValues.TIMEOUT
    override fun getReadTimeOut(): Long = NetworkConstants.HeaderValues.TIMEOUT
    override fun getWriteTimeOut(): Long = NetworkConstants.HeaderValues.TIMEOUT

    override fun getZDEVAuth(): Pair<String, String> = Pair("", "")
    override fun setZDEVAuth(zdevAuth: Pair<String, String>) {}

    override fun getServerWithoutVersion(): String =
        NetworkConstants.HeaderValues.SERVER_WITHOUT_VERSION

    override fun getOauthApiBaseUrl(): String = NetworkConstants.HeaderValues.DEFAULT_API_END_POINT

    override fun getSSLPinningState(): Boolean =
        NetworkConstants.HeaderValues.IS_SSL_PINNING_ENABLED

    override fun setSSLPinningState(sslPinningState: Boolean) {}

    override fun getHeaders(): HashMap<String, String> {
        val headers = HashMap<String, String>().apply {
            put(
                NetworkConstants.Headers.APP_VERSION,
                NetworkConstants.HeaderValues.APP_VERSION_STRING
            )
            put(NetworkConstants.Headers.VERSION_NAME, NetworkConstants.HeaderValues.VERSION_STRING)

            // TODO: REMOVE AND FIND BETTER WAY
            put(NetworkConstants.Headers.RN_BUNDLE_VERSION, "1009002001")
//            put(
//                NetworkConstants.Headers.RN_BUNDLE_VERSION,
//                PreferencesManager.getInt(Constants.SharedPrefsKeys.RN_BUNDLE_VERSION_CODE, -1)
//                    .toString()
//            )

            put(NetworkConstants.Headers.APP_CLIENT, NetworkConstants.HeaderValues.APP_CLIENT_VALUE)
            put(
                NetworkConstants.Headers.APP_API_VERSION,
                NetworkConstants.HeaderValues.APP_API_VERSION
            )

            ScreenMetricsHelper.density?.let {
                put(NetworkConstants.Headers.SCREEN_DENSITY, it)
            }
            put(
                NetworkConstants.Headers.SCREEN_DENSITY_NUM,
                ScreenMetricsHelper.screenDensity.toString()
            )

            val deviceId = PreferencesManager.get(
                Constants.DeviceInfoConstants.ANDROID_ID,
                NetworkConstants.HeaderValues.DEFAULT_VALUE
            )
            if (deviceId.isNotEmpty()) {
                put(NetworkConstants.Headers.DEVICE_ID, deviceId)
            }

            val registrationId = PreferencesManager.get(
                Constants.DeviceInfoConstants.REGISTRATION_ID,
                NetworkConstants.HeaderValues.DEFAULT_VALUE
            )
            if (registrationId.isNotEmpty()) {
                put(NetworkConstants.Headers.REGISTRATION_ID, registrationId)
            }

            put(NetworkConstants.Headers.ACCEPT, NetworkConstants.HeaderValues.APPLICATION_JSON)
            put(
                NetworkConstants.Headers.CONTENT_TYPE,
                NetworkConstants.HeaderValues.APPLICATION_JSON
            )
            put(
                NetworkConstants.Headers.LATITUDE,
                LocationHelper.getPreviousLatLng().latitude.toString()
            )
            put(
                NetworkConstants.Headers.LONGITUDE,
                LocationHelper.getPreviousLatLng().longitude.toString()
            )

            val cookie: String = PreferencesManager.get(
                NetworkConstants.Headers.COOKIE,
                NetworkConstants.HeaderValues.DEFAULT_VALUE
            )
            if (cookie.isNotEmpty()) put(NetworkConstants.Headers.COOKIE, cookie)
        }

        return headers
    }

    override fun getInterceptors(): List<Interceptor> {
        val interceptorList = mutableListOf<Interceptor>()

        interceptorList.add(DynamicHeaderInterceptor)

        interceptorList.add(NetworkAuthenticator())

        interceptorList.add(NetworkAuthKeyInterceptor())
        interceptorList.add(QuickDeliveryLoggerInterceptors())
        if (com.grofers.quickdelivery.BuildConfig.DEBUG) {
            NetworkLoggerInstance.getInterceptor(BlinkitApplication.applicationContext())
                ?.let { interceptorList.add(it) }
        }

        return interceptorList
    }
}