package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.MEDIA_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.scrollCw
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openPdpPage() {
	Log.d(LOG_TAG, "Open PDP Page called")
	with(device) {
		waitAndFind(MEDIA_CONTAINER_RES_ID)
		findObject(By.res(packageName, MEDIA_CONTAINER_RES_ID))?.also {
			Log.d(LOG_TAG, "click on media container")
			it.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitForIdle()
			scrollCw()
			pressBack()
			pressBack()
			pressBack()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitForIdle()
		}
	}
	Log.d(LOG_TAG, "openPdpPage completed")
}
