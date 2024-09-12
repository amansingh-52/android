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
		"$REQUEST_KEY_PART_1${REQUEST_KEY_PART_2.reversed()}" + "$REQUEST_KEY_PART_3${REQUEST_KEY_PART_4.reversed()}",
		BuildConfig.VERSION_NAME,
		BuildConfig.VERSION_CODE,
		BuildConfig.VERSION_CODE_API
	)

	override fun initConsumerAppSdk() {
		ConsumerAppSdkInit.init(BlinkitConsumerAppSdkCallback(this))
	}

	private fun initPluto() {
		if (HostAppHelper.isLoggingEnabled()) {
			if (BuildConfig.DEBUG) {
				Pluto
					.Installer(this)
					.addPlugin(PlutoExceptionsPlugin("exceptions"))
					.addPlugin(PlutoLayoutInspectorPlugin("layout-inspector"))
					.install()
			} else {
				Pluto.Installer(this).addPlugin(PlutoExceptionsPlugin("exceptions")).install()
			}
		}
	}

	companion object {

		private const val REQUEST_KEY_PART_1 = "4e9f0f83-"
		private const val REQUEST_KEY_PART_2 = "b674-dee4"
		private const val REQUEST_KEY_PART_3 = "-9027-"
		private const val REQUEST_KEY_PART_4 = "33b046cbf6f0"

		private lateinit var instance: BaseConsumerApplication

		fun getApplicationContext(): Context = instance.applicationContext
	}
}
