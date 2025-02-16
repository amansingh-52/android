package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.GROUP_IMAGE_GRID_RES_ID
import com.blinkit.baselineprofile.waitAndFind

fun MacrobenchmarkScope.openBottomSheet() {
	if (waitAndFind(GROUP_IMAGE_GRID_RES_ID)) {
		with(device) {
			findObject(By.res(packageName, GROUP_IMAGE_GRID_RES_ID)).click()
			waitForWindowUpdate(packageName, 30)

			pressBack()
			waitForIdle()
		}
	}
}
