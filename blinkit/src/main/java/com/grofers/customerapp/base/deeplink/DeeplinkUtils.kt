package com.grofers.customerapp.base.deeplink

import android.content.Intent
import android.net.Uri
import com.appsflyer.deeplink.DeepLinkResult
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues
import com.blinkit.blinkitCommonsKit.store.keyValueCache.state.utils.KeyValueCacheUtils
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants
import com.zomato.commons.helpers.ResourceUtils
import timber.log.Timber

object DeeplinkUtils {

	fun Intent.getDeeplink(): String? = dataString ?: getStringExtra(BundleConstants.DEEPLINK_URI)

	fun String.isWebUrl(): Boolean = Uri.parse(this).scheme in listOf(
		ResourceUtils.getString(R.string.scheme_http), ResourceUtils.getString(R.string.scheme_https)
	)

	/**
	 * sanitizes a given url
	 *
	 * @param url
	 * @return
	 */
	fun sanitizeUrl(url: String): String {
		var sanitizedUrl = url
		try {
			if (url.contains("\$deeplink_path")) {
				sanitizedUrl = url.replace("\$deeplink_path", "deeplink_path")
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
		return sanitizedUrl
	}

	fun setAppEntrySourceForHeaders(intent: Intent?) {
		val entrySource =
			if (intent?.getDeeplink() == null) HeaderValues.ENTRY_SOURCE_DEFAULT else HeaderValues.ENTRY_SOURCE_EXTERNAL
		KeyValueCacheUtils.setAppEntrySource(entrySource)
	}

	fun DeepLinkResult.getDeeplink(): String? = deepLink.deepLinkValue?.let { deeplink ->
		deepLink.getStringValue(CommonLib.DEEPLINK_SUB_1)?.let {
			deeplink.replace(CommonLib.DEEPLINK_SUB_1, it)
		} ?: deeplink
	} ?: deepLink.getStringValue(CommonLib.AF_DP)
}
