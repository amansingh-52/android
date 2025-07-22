package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import com.blinkit.baselineprofile.constants.BOTTOM_NAV_BAR_RES_ID
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_ROOT_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.FL_DETAIL_RES_ID
import com.blinkit.baselineprofile.constants.IMAGE_BACKGROUND_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.MAX_RETRY_COUNT
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.openListingPage() {
	Log.d(LOG_TAG, "openListingPage: called ")
	with(device) {
		var bottomTab: UiObject2? = findAndReturnObject(BOTTOM_NAV_BAR_RES_ID)?.children?.getOrNull(1)
		var tries = 0
		while (bottomTab == null && tries < MAX_RETRY_COUNT) {
			bottomTab = findAndReturnObject(BOTTOM_NAV_BAR_RES_ID, 2)?.children?.getOrNull(1)
			tries++
		}
		bottomTab?.also {
			it.click()
			Log.d(LOG_TAG, "bottomTab: clicked ")
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)

			val categoryPageOpened = waitAndFind(CW_RECYCLER_RES_ID)
			Assert.assertTrue("Category Page didn't open!", categoryPageOpened)

			val card = findObject(By.res(packageName, IMAGE_BACKGROUND_RES_ID))
			Assert.assertNotNull("Category card not found", card)

			card.click()

			val plpPageOpened = waitAndFind(FL_DETAIL_RES_ID)
			Assert.assertTrue("PLP didn't open!", plpPageOpened)
			waitForIdle()

			val filters = findObject(By.text("Filters"))
			filters?.click()
			waitAndFind(BOTTOM_SHEET_ROOT_RES_ID)
			pressBack()
			waitForIdle()
			Log.d(LOG_TAG, "openListingPage: completed ")
		}
	}
}
