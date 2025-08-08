package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import com.blinkit.baselineprofile.constants.BOTTOM_NAV_BAR_RES_ID
import com.blinkit.baselineprofile.constants.BOTTOM_TAB_STICKER_CLASS_NAME
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.MAX_RETRY_COUNT
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.logViewHierarchy
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openBottomTabsPages() {
	Log.d(LOG_TAG, "openBottomTabsPages called")
	with(device) {
		var bottomTab: UiObject2? = findAndReturnObject(BOTTOM_NAV_BAR_RES_ID)?.children?.getOrNull(1)
		var tries = 0

		while (bottomTab == null && tries < MAX_RETRY_COUNT) {
			bottomTab = findObject(By.res(packageName, BOTTOM_NAV_BAR_RES_ID))
			tries++
			Log.d(LOG_TAG, "bottomTab is null, retrying $tries")
		}
		if (bottomTab == null) {
			Log.e(LOG_TAG, "bottomTab is still null after $tries tries")
			logViewHierarchy()
			return
		}
		var bottomTabsLastIndex = bottomTab?.children?.lastIndex ?: return@with
		val bottomTabsLastChild = bottomTab.children?.getOrNull(bottomTabsLastIndex)

		if (bottomTabsLastChild != null && bottomTabsLastChild.className == BOTTOM_TAB_STICKER_CLASS_NAME) {
			bottomTabsLastIndex -= 1
		}

		// because will be opening listing (index: 1) in next step, hence using 2 as start index
		(2..bottomTabsLastIndex).forEach {
			bottomTab.children.getOrNull(it)?.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			val pageOpened = waitAndFind(CW_RECYCLER_RES_ID)
			waitForIdle(2_000)
			Log.d(LOG_TAG, "bottomTab $it Opened $pageOpened")
		}
	}
	Log.d(LOG_TAG, "exiting openBottomTabsPages")
}
