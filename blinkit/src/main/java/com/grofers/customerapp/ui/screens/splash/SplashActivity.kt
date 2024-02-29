package com.grofers.customerapp.ui.screens.splash

import android.content.Intent
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceMonitoringManager
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTraceAttributes
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants
import com.blinkit.blinkitCommonsKit.base.core.performanceMonitoring.PerformanceTracesConstants.ApplicationEndToHomeOnCreate
import com.blinkit.blinkitCommonsKit.utils.extensions.hideStatusAndNavigationBars
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper

class SplashActivity: AppCompatActivity() {

	private val splashSource = "Splash"

	override fun onCreate(savedInstanceState: Bundle?) {
		addAppBackgroundObserver()
		super.onCreate(savedInstanceState)
		hideStatusAndNavigationBars()
		handleSplashSubTraces()
		startAppLaunchTraces()
		onSplashCompleted()
	}

	private fun handleSplashSubTraces() {
		PerformanceMonitoringManager.stopSubTrace(
			ApplicationEndToHomeOnCreate.NAME, ApplicationEndToHomeOnCreate.APPLICATION_TO_SPLASH_ON_CREATE
		)

		PerformanceMonitoringManager.startSubTrace(
			ApplicationEndToHomeOnCreate.NAME, ApplicationEndToHomeOnCreate.SPLASH_ON_CREATE_TO_HOME_ON_CREATE
		)
	}

	private fun startAppLaunchTraces() {
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_SPLASH_COMPLETE)
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_FEED_RENDER)
		PerformanceMonitoringManager.startTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE)
	}

	private fun addAppBackgroundObserver() {
		ProcessLifecycleOwner.get().lifecycle.addObserver(object: DefaultLifecycleObserver {
			override fun onStop(owner: LifecycleOwner) {
				super.onStop(owner)
				Utils.putAttributeInAppLaunchTraces(PerformanceTraceAttributes.APP_LAUNCH_TYPE, APP_BACKGROUND)
			}
		})
	}

	private fun onSplashCompleted() {
		val oldIntent = intent

		val model = HomeActivity.getModel()

		val newIntent = Intent(
			oldIntent.action, oldIntent.data, this, model.clazz
		).apply {
			putExtras(oldIntent)
			putExtra(CommonLib.BundleConstants.SOURCE, splashSource)
			if (VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP_MR1) {
				putExtra(Intent.EXTRA_REFERRER, referrer)
			}
			putExtras(Bundle().apply {
				putSerializable(QDDeeplinkHelper.MODEL, model)
			})
		}
		startActivity(newIntent)
		finish()
	}

	companion object {

		private const val APP_BACKGROUND = "APP_BACKGROUND"
	}
}
