package com.grofers.customerapp.ui.webviews

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsIntent.SHARE_STATE_ON
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 13/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
object ChromeCustomTab {
    @JvmStatic
    fun openCustomTab(
        url: String,
        activity: Activity,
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
                    activity,
                    R.anim.slide_in_from_right,
                    R.anim.slide_out_to_left
                )
                setExitAnimations(
                    activity,
                    R.anim.slide_in_from_left,
                    R.anim.slide_out_to_right
                )
            }
            builder.build().launchUrl(activity, Uri.parse(url))
        } catch (a: ActivityNotFoundException) {
            openURLInBrowser(url, activity)
        } catch (e: Exception) {
            Timber.e(e)
        }
    }
    
    @JvmStatic
    fun openURLInBrowser(url: String, activity: Activity) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            activity.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Timber.e(e)
        }
    }
}