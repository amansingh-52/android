package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.TAB_LAYOUT_RES_ID
import com.blinkit.baselineprofile.utils.swipeUpFromCenter
import com.blinkit.baselineprofile.utils.waitAndFind
import java.util.concurrent.TimeUnit

fun MacrobenchmarkScope.doTabChange() {
	Log.d(LOG_TAG, "doTabChange: called")
	with(device) {
		val topTabs = findObject(By.res(packageName, TAB_LAYOUT_RES_ID))?.children?.getOrNull(0)
		val lastTopTabIndex = topTabs?.children?.lastIndex ?: return
		(1..lastTopTabIndex).forEach { childIndex ->
			try {
				val child = topTabs.children.getOrNull(childIndex)
				child?.click() ?: return@forEach
				waitForWindowUpdate(packageName, TimeUnit.SECONDS.toMillis(5))
				if (waitAndFind(CW_RECYCLER_RES_ID, 5_000)) {
					UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
						repeat(4) {
							if (recyclerView.exists() && !recyclerView.scrollForward(10)) {
								swipeUpFromCenter(10)
							}
						}
						waitForIdle()
					}
				}
			} catch (e: Exception) {
				Log.e(LOG_TAG, "Error while changing tab: ${e.message}")
			}
		}
	}
	Log.d("TAG", "doTabChange: finished")
}
