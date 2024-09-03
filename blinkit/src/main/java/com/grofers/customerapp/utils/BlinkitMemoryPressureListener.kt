package com.grofers.customerapp.utils

import android.app.Application
import com.blinkit.base.core.performance.DroidLibsMemoryPressureListener
import com.blinkit.base.core.utils.memory.AppMemoryCoolDownHelper
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.commonWidgetizedUiKit.ui.repository.cache.actions.CwCacheAction

object BlinkitMemoryPressureListener: DroidLibsMemoryPressureListener() {

	override fun onMemoryPressureDetected(application: Application, level: Int) {
		super.onMemoryPressureDetected(application, level)

		if (AppMemoryCoolDownHelper.isInCoolDownState()) globalStore.dispatch(CwCacheAction.RemoveAll())
		else globalStore.dispatch(CwCacheAction.RemoveVolatileCache())
	}
}
