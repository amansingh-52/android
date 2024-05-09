package com.grofers.customerapp.network

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues
import com.blinkit.blinkitCommonsKit.utils.UrlUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.google.gson.JsonElement
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.quickdelivery.common.network.QuickDeliveryNetworkKit
import com.library.zomato.jumbo2.tables.AuthMetrics.RenewTokenFlowType
import com.zomato.commons.common.CoreKitMainAppCommunicator
import com.zomato.commons.network.CacheConfig
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import timber.log.Timber

object BlinkitNetworkCommunicator: CoreKitMainAppCommunicator {

	override fun getComponentName(): String = HeaderValues.APP_CLIENT_VALUE

	override fun getCountryId(): Int = 0

	override fun getIsCharlesProxyEnabled(): Boolean = BuildConfig.DEBUG

	override fun getLatitudeForHeaders(): Double = AddressAndLocationHelper.getSelectedAppLocation().latitude

	override fun getLoginCookieJar(): CookieJar? = null

	override fun getLongitudeForHeaders(): Double = AddressAndLocationHelper.getSelectedAppLocation().longitude

	override fun getLocationAccuracy(): Int = -1

	override fun getPageName(url: HttpUrl): String = UrlUtils.getUrlWithoutLastNumericalPathSegment(url.encodedPath)

	override fun getRuntimeHeaders(): HashMap<String, String>? = null
	override fun isDynamicOAuthRenewTokenFlowEnabled(): Boolean = false

	override fun parsingFailureDetected(e: Throwable) {
		Timber.e(e)
	}

	override fun reInitNetworkKit() {
		QuickDeliveryNetworkKit.init(BlinkitApplication.getApplicationContext())
	}

	override fun getAppType(): String {
		return HeaderValues.CLIENT_ID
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

	override fun isCronetDisabled(): Boolean = false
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
	override fun renewTokenIfRequired(flowType: RenewTokenFlowType?) {}

	override fun startFirebasePerfTrace(request: Request) {}
	override fun stopFirebasePerfTrace(request: Request, response: Response) {}
	override fun tokenRefreshInterceptor(tag: String): Interceptor? = null
	override fun isInternalBuild() = BuildConfig.DEBUG
	override fun onCdnCallComplete(contentSize: Long, url: String) {}

	override fun cacheConfig(): CacheConfig? = null
	override fun getResponseForMockingBird(pageName: String?, type: String): JsonElement? = null
	override fun onSSLPinningFailure() {}
	override fun isNetworkKitIntegrationInAuthEnabled(): Boolean = false
}
