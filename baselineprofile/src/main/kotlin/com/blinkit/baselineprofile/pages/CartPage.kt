package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.CART_STRIP_RES_ID
import com.blinkit.baselineprofile.constants.CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.SEARCH_BAR_EDIT_TEXT_RES_ID
import com.blinkit.baselineprofile.constants.STRIP_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.swipeUpFromCenter
import com.blinkit.baselineprofile.utils.waitAndFind
import org.junit.Assert

/**
 * will open cart, scrolls the cart page and opens gift page then returns to home page
 */
fun MacrobenchmarkScope.openCartPage() {
	Log.d(LOG_TAG, "openCartPage called")
	with(device) {
		val cartStripPresent = waitAndFind(CART_STRIP_RES_ID)
		Assert.assertTrue("Not able to find cart strip", cartStripPresent)

		findObject(By.res(packageName, STRIP_CONTAINER_RES_ID)).findObject(By.res(packageName, CONTAINER_RES_ID)).also {
			it.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitForIdle()

			val hasOpenedCartPage = waitAndFind(CW_RECYCLER_RES_ID)
			Assert.assertTrue("Didn't find cart page", hasOpenedCartPage)
			repeat(3) {
				openMakeThisAGiftIfVisible()
				swipeUpFromCenter()
			}
			waitForIdle()
			pressBack()
			pressBack()
			val searchEditText = findAndReturnObject(SEARCH_BAR_EDIT_TEXT_RES_ID, 10) ?: findObject(By.focused(true))
			if (searchEditText != null) {
				Log.d(LOG_TAG, "SEARCH EDIT TEXT FOUND pressing back")
				pressBack()
			}
			waitForIdle()
		}
		Log.d(LOG_TAG, "openCartPage finished")
	}
}

fun MacrobenchmarkScope.openMakeThisAGiftIfVisible() {
	with(device) {
		findObject(By.textContains("Make this a gift"))?.run {
			click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			pressBack()
			waitForIdle()
		}
	}
}
