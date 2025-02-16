package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.TAB_LAYOUT_RES_ID
import com.blinkit.baselineprofile.swipeUpFromCenter

fun MacrobenchmarkScope.doTabChange() {
	with(device) {

		findObject(By.res(packageName, TAB_LAYOUT_RES_ID)).children.getOrNull(0)?.children?.getOrNull(2)?.also {
			it.click()
			waitForWindowUpdate(packageName, 30)

			UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
				repeat(2) {
					if (!recyclerView.scrollForward(10)) {
						swipeUpFromCenter(10)
					}
				}
				waitForIdle()
			}
		}
	}
}
