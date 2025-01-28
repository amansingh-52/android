package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.OUTER_ICON_RES_ID
import com.blinkit.baselineprofile.swipeUpFromCenter
import com.blinkit.baselineprofile.waitAndFind
import org.junit.Assert

/**
 * Scrolls recycler view with id `cw_recycler_view`
 */
fun MacrobenchmarkScope.scrollFeedPage() {
	val isBottomSheetPresent = waitAndFind(BOTTOM_SHEET_RES_ID,5)
	if (isBottomSheetPresent) {
		device.findObject(By.res(packageName, OUTER_ICON_RES_ID)).click()
	}
	with(device) {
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

fun MacrobenchmarkScope.assertIfFeedShown() {
	//check if feed on CW page is loaded or not
	val isFeedLoaded = waitAndFind(CW_RECYCLER_RES_ID)
	Assert.assertTrue("CW not launched", isFeedLoaded)
}
