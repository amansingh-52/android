package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.PROFILE_ACTION_ITEM_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.PROFILE_IMAGE_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openProfilePage() {
	with(device) {
		findAndReturnObject( PROFILE_IMAGE_RES_ID)?.also {
			it.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitAndFind(PROFILE_ACTION_ITEM_CONTAINER_RES_ID)
			pressBack()
			waitForIdle()
		}
	}
}
