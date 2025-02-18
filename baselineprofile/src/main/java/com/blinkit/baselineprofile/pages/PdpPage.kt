package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.MEDIA_CONTAINER_RES_ID
import com.blinkit.baselineprofile.swipeUpFromCenter

fun MacrobenchmarkScope.openPdpPage() {
	with(device) {
		findObject(By.res(packageName, MEDIA_CONTAINER_RES_ID)).also {
			it.click()
			waitForWindowUpdate(packageName, 30)
			waitForIdle()

			UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
				if (!recyclerView.scrollForward(10)) {
					swipeUpFromCenter(10)
				}
				waitForIdle()
			}
			pressBack()
			pressBack()
			pressBack()
			waitForIdle()
		}
	}
}
