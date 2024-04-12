package com.grofers.customerapp.ui.screens

import android.content.Intent
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.blinkit.blinkitCommonsKit.utils.extensions.hideStatusAndNavigationBars
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.utils.Utils

const val INTENT_RECEIVER_SOURCE = "INTENT_RECEIVER_SOURCE"

class IntentReceiverActivity: AppCompatActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		hideStatusAndNavigationBars()
		Utils.startAppLaunchTraces()
		onSplashCompleted()
	}

	private fun onSplashCompleted() {
		DeeplinkAnalytics.init(this)

		val oldIntent = intent
		val newIntent = Intent(
			oldIntent.action, oldIntent.data, this, HomeActivity::class.java
		).apply {
			flags = (Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
			putExtras(oldIntent)
			putExtra(CommonLib.BundleConstants.SOURCE, INTENT_RECEIVER_SOURCE)
			if (VERSION.SDK_INT >= VERSION_CODES.LOLLIPOP_MR1) {
				putExtra(Intent.EXTRA_REFERRER, referrer)
			}
		}
		startActivity(newIntent)
		finish()
	}
}
