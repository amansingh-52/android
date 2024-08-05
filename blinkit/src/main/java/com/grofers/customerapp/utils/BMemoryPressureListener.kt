package com.grofers.customerapp.utils

import android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.metrics.AppMetricEvent
import com.blinkit.analytics.jumbo.tables.metrics.AppMetricEvent.EventName
import com.blinkit.analytics.jumbo.tables.metrics.constants.AppMetricEventConstants
import com.blinkit.base.core.utils.memory.AppMemoryCoolDownHelper
import com.blinkit.base.utility.activitystackmanager.ActivityStackManager
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.actions.CwCacheAction.RemoveAll
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.actions.CwCacheAction.RemoveVolatileCache
import com.blinkit.crashmonitoring.constants.UIEvent
import com.blinkit.crashmonitoring.metrics.memory.appMemory.MemoryPressureDetector
import com.blinkit.crashmonitoring.metrics.memory.interfaces.IMemoryPressureCallback
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.utils.Utils.dropBreadCrumb
import com.zomato.zimageloader.GlideApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object BMemoryPressureListener: IMemoryPressureCallback {

	fun init() {
		MemoryPressureDetector.addListener(this)
	}

	override fun onMemoryPressureDetected(level: Int) {
		trackMemoryPressureDetected(level.toString())
		releaseMemoryOnLevelBased(level)
	}

	private fun releaseMemoryOnLevelBased(level: Int) {
		if (ActivityStackManager.isAppLaunched()) {
			ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.Main) {
				GlideApp.get(BlinkitApplication.getApplicationContext()).onTrimMemory(level)
			}
		}

		if (AppMemoryCoolDownHelper.isInCoolDownState()) {
			globalStore.dispatch(RemoveAll())
		} else {
			globalStore.dispatch(RemoveVolatileCache())
		}

		when (level) {
			TRIM_MEMORY_RUNNING_CRITICAL -> onLowMemory()
			else -> {}
		}
	}

	private fun onLowMemory() {
		dropBreadCrumb(UIEvent.ON_LOW_MEMORY)

		ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.Main) {
			GlideApp.get(BlinkitApplication.getApplicationContext()).onLowMemory()
		}
	}

	private fun trackMemoryPressureDetected(level: String) {
		dropBreadCrumb(UIEvent.ON_TRIM_MEMORY, level)

		val pageName = Utils.getCurrentPageName()

		Analytics.JUMBO.trackEvent {
			AppMetricEvent
				.newBuilder(EventName.MEMORY_PRESSURE_DETECTED)
				.setScreenId(pageName)
				.addMetaData(mapOf(AppMetricEventConstants.LEVEL to level))
				.build()
		}
	}
}
