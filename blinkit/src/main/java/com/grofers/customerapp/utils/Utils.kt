package com.grofers.customerapp.utils

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTraceAttributes
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.views.CustomDialogBox

object Utils {
    const val PACKAGE = "package"

    fun launchSystemSettingsDialog(activity: BaseActivity<*>,requestCode: Int) {
        val dialogBox: CustomDialogBox = activity.supportFragmentManager
            .findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as CustomDialogBox
        dialogBox.dismiss()
        val intent = Intent()
        intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        val uri = Uri.fromParts(
            PACKAGE,
            activity.packageName,
            null
        )
        intent.data = uri
        activity.startActivityForResult(
            intent,
            requestCode
        )
    }

    fun putAttributeInAppLaunchTraces(attribute: String, value: String) {
        PerformanceMonitoringManager.putAttribute(
            PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER,
            attribute,
            value
        )
        PerformanceMonitoringManager.putAttribute(
            PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE,
            attribute,
            value
        )
        PerformanceMonitoringManager.putAttribute(
            PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE,
            attribute,
            value
        )
    }
}