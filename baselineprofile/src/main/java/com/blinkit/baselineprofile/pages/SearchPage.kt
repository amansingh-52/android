package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_RES_ID
import com.blinkit.baselineprofile.constants.CART_STRIP_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.OUTER_ICON_RES_ID
import com.blinkit.baselineprofile.constants.SEARCH_BAR_RES_ID
import com.blinkit.baselineprofile.constants.STEPPER_RES_ID
import com.blinkit.baselineprofile.swipeUpFromCenter
import com.blinkit.baselineprofile.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.openSearchPage() {
	with(device) {
		val search = findObject(By.res(packageName, SEARCH_BAR_RES_ID))
		Assert.assertNotNull("Search bar not found", search)
		search.click()
		waitForWindowUpdate(packageName, 30)

		val searchEditText = findObject(By.focused(true))
		Assert.assertNotNull("Search edit text not focused", searchEditText)
		searchEditText.text = "milk"
		pressEnter()
		waitForIdle()

		pressBack()

		val isSearchLoaded = waitAndFind(CW_RECYCLER_RES_ID)
		Assert.assertTrue("Search not loaded", isSearchLoaded)

		UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
			if (!recyclerView.scrollForward(10)) {
				swipeUpFromCenter(10)
			}
			waitForIdle()

			val stepper = findObjects(By.res(packageName, STEPPER_RES_ID))
			stepper.getOrNull(stepper.size / 2)?.click()
			waitForIdle()

			if (!isCartStripPresent()) {
				handleBMSM()
			}
		}
	}
}

fun MacrobenchmarkScope.isCartStripPresent(): Boolean {
	return device.hasObject(By.res(packageName, CART_STRIP_RES_ID))
}

fun MacrobenchmarkScope.handleBMSM() {
	val bmsmSheet = waitAndFind(BOTTOM_SHEET_RES_ID)
	Assert.assertTrue("BMSM sheet did not open", bmsmSheet)
	device.findObject(By.res(packageName, STEPPER_RES_ID))?.click()

	device.waitForIdle()

	val outerIcon = device.findObject(By.res(packageName, OUTER_ICON_RES_ID))
	Assert.assertNotNull("Outer icon to close the bottom sheet not found", outerIcon)
	outerIcon.click()

	device.waitForIdle()
}
