package com.grofers.customerapp.network

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.blinkit.blinkitCommonsKit.network.NetworkPreferences
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.zomato.commons.common.CoreKitMainAppCommunicator
import com.zomato.commons.network.NetworkConfig
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Request
import okhttp3.Response
import timber.log.Timber

object BlinkitNetworkCommunicator: CoreKitMainAppCommunicator {

    override fun getComponentName(): String = NetworkConstants.HeaderValues.APP_CLIENT_VALUE

    override fun getCountryId(): Int = 0

    override fun getIsCharlesProxyEnabled(): Boolean = HostAppHelper.isLoggingEnabled()

    override fun getLatitudeForHeaders(): Double =
        AddressAndLocationHelper.getCurrentLocation().latitude

    override fun getLoginCookieJar(): CookieJar? = null

    override fun getLongitudeForHeaders(): Double =
        AddressAndLocationHelper.getCurrentLocation().longitude

    override fun getPageName(url: HttpUrl): String = ""

    override fun getRuntimeHeaders(): HashMap<String, String>? = null

    override fun parsingFailureDetected(e: Throwable) {
        Timber.e(e)
    }

    override fun reInitNetworkKit() {
        BlinkitApplication.applicationContext()?.let { context ->
            BlinkitNetworkKit.initialize(context, NetworkConfig(NetworkPreferences.create()))
        }
    }

    override fun getAppVersion(): String = BuildConfig.VERSION_NAME

    override fun openLogin(context: Context, bundle: Bundle, source: String) {
        context.startActivity(Intent(context, ActivityLogin::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtras(bundle)
            putExtra(CommonLib.BundleConstants.SOURCE, source)
        })

    }

    override fun openLogin(source: String) {}

    override fun getCurrentScreenInfo(): String = ""

    override fun isCronetDisabled(): Boolean = true
    override fun isPinningDisabled(): Boolean = true

    override fun logAndPrintException(t: Throwable?) {
        Timber.e(t)
    }
    override fun logMessage(message: String?) {
        Timber.i(message)
    }

    override fun onNetworkCallAuthenticationFailed() {}

    override fun retryEnabled(): Boolean = false
    override fun getRetryAdapterEnabled(): Boolean = false
    override fun getBaseRetryBackoffTime(): Int = 0
    override fun getMaxRetryCount(): Int = 0

    override fun shouldAddResponseToCurlLogger(): Boolean = true
    override fun shouldEnableCURLLogging(): Boolean = true
    override fun shouldLogJsonResponse(): Boolean = true

    override fun shouldEnableHappyEyeBalls(): Boolean = false // TODO: discuss on this

    override fun isTestBuild(): Boolean = BuildConfig.DEBUG
    override fun renewTokenIfRequired() {}

    override fun startFirebasePerfTrace(request: Request) {}
    override fun stopFirebasePerfTrace(request: Request, response: Response) {}
}