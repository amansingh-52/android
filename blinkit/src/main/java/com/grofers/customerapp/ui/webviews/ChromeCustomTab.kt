package com.grofers.customerapp.ui.webviews

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsIntent.SHARE_STATE_ON
import com.blinkit.blinkitCommonsKit.common.utils.UrlUtils
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.GrofersToast
import com.grofers.customerapp.core.logger.Log
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.zomato.commons.helpers.ResourceUtils
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 13/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
object ChromeCustomTab {

    val LOG_TAG = ChromeCustomTab.javaClass.simpleName

    @JvmStatic
    fun openCustomTab(
        url: String,
        context: Context,
        tabBuilder: CustomTabsIntent.Builder? = null,
        remoteConfigUtils: RemoteConfigUtils? = null
    ) {
        val decodedUrl = UrlUtils.getDecodedUrl(url)
        if (decodedUrl?.isNotEmpty() == true) {
            val webUri = Uri.parse(decodedUrl)
            if (
                UrlUtils.isUriInJsonArray(webUri, remoteConfigUtils?.webInternalDomains) ||
                UrlUtils.isUriInJsonArray(webUri, remoteConfigUtils?.webWhitelistedDomains)
            ) {
                loadWhitelistedUrl(context, url, tabBuilder)
            } else {
                GrofersToast(context).showToastMessage(ResourceUtils.getString(R.string.unknown_url))
                Log.e(LOG_TAG, IllegalStateException(url), CommonLib.Priority.HIGH)
            }
        }
    }

    private fun loadWhitelistedUrl(
        context: Context,
        url: String,
        tabBuilder: CustomTabsIntent.Builder? = null
    ) {
        try {
            val builder: CustomTabsIntent.Builder = tabBuilder ?: CustomTabsIntent.Builder()
            builder.apply {
                setDefaultColorSchemeParams(CustomTabColorSchemeParams.Builder().apply {
                    setToolbarColor(ResourceUtils.getColor(R.color.white))
                }.build())

                setShareState(SHARE_STATE_ON)

                setStartAnimations(
                    context,
                    R.anim.slide_in_from_right,
                    R.anim.slide_out_to_left
                )
                setExitAnimations(
                    context,
                    R.anim.slide_in_from_left,
                    R.anim.slide_out_to_right
                )
            }
            builder.build().launchUrl(context, Uri.parse(url))
        } catch (a: ActivityNotFoundException) {
            openURLInBrowser(url, context)
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    @JvmStatic
    fun openURLInBrowser(url: String, context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Timber.e(e)
        }
    }

    fun getWebModel(queryParameter: Map<String, Any>? = null): QDCustomTabModel {
        return QDCustomTabModel(
            queryParameter?.get("web_url") as String?,
            queryParameter?.get("remote_config") as RemoteConfigUtils?
        )
    }

    fun getWebPageModel(queryParameter: Map<String, Any>? = null): QDCustomTabModel {
        return QDCustomTabModel(
            queryParameter?.get("url") as String?,
            queryParameter?.get("remote_config") as RemoteConfigUtils?
        )
    }
}