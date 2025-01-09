package com.blinkit

import android.content.Context
import com.blinkit.analytics.init.interfaces.AnalyticsCallback
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppType
import com.blinkit.blinkitCommonsKit.utils.hostapp.models.HostAppConstants
import com.blinkit.callbacks.BlinkitAnalyticsCallback
import com.blinkit.callbacks.BlinkitConsumerAppSdkCallback
import com.blinkit.callbacks.BlinkitMonitoringCallback
import com.blinkit.consumerappsdk.BaseConsumerApplication
import com.blinkit.consumerappsdk.init.ConsumerAppSdkInit
import com.blinkit.monitoring.init.interfaces.MonitoringCallback
import com.pluto.Pluto
import com.pluto.plugins.exceptions.PlutoExceptionsPlugin
import com.pluto.plugins.layoutinspector.PlutoLayoutInspectorPlugin

class BlinkitApplication: BaseConsumerApplication() {

	init {
		instance = this
	}

	override fun onCreate() {
		super.onCreate()
		initPluto()
	}

	override fun getMonitoringCallback(): MonitoringCallback = BlinkitMonitoringCallback()

	override fun getAnalyticsCallback(context: Context): AnalyticsCallback = BlinkitAnalyticsCallback(context)

	override fun getHostAppConstants(): HostAppConstants = HostAppConstants(
		HostAppType.BLINKIT,
		BuildConfig.FLAVOR,
		BuildConfig.VERSION_NAME,
		BuildConfig.VERSION_CODE,
		BuildConfig.VERSION_CODE_API,
		BuildConfig.AUTH_KEY
	)

	override fun initConsumerAppSdk() {
		ConsumerAppSdkInit.init(BlinkitConsumerAppSdkCallback(this))
	}

	private fun initPluto() {
		if (HostAppHelper.isLoggingEnabled()) {
			if (BuildConfig.DEBUG) {
				Pluto
					.Installer(this)
					.addPlugin(PlutoExceptionsPlugin())
					.addPlugin(PlutoLayoutInspectorPlugin())
					.install()
			} else {
				Pluto.Installer(this).addPlugin(PlutoExceptionsPlugin()).install()
			}
		}
	}

	companion object {

		private lateinit var instance: BaseConsumerApplication

		fun getApplicationContext(): Context = instance.applicationContext
	}
}
