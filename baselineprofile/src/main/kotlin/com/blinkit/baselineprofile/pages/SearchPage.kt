package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_RES_ID
import com.blinkit.baselineprofile.constants.CART_STRIP_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.constants.SEARCH_BAR_EDIT_TEXT_RES_ID
import com.blinkit.baselineprofile.constants.SEARCH_BAR_RES_ID
import com.blinkit.baselineprofile.constants.STEPPER_RES_ID
import com.blinkit.baselineprofile.constants.TOGGLE_BUTTON_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.clickOuterIcon
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.isKeyboardOpen
import com.blinkit.baselineprofile.utils.swipeUpFromCenter
import com.blinkit.baselineprofile.utils.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.openSearchPage() {
	Log.d(LOG_TAG, "openSearchPage called")
	with(device) {
		waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS / 2)
		Log.d(LOG_TAG, "openSearchPage logging view hierarchy")
		val search = findAndReturnObject(SEARCH_BAR_RES_ID)
		Assert.assertNotNull("Search bar not found", search)
		search?.click()
		waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)

		Log.d(LOG_TAG, "search edit text setting text")
		searchAndAddToCart("knife")
	}
	Log.d(LOG_TAG, "openSearchPage finished")
}

fun MacrobenchmarkScope.searchAndAddToCart(searchQuery: String) {
	with(device) {
		val searchEditText =
			findAndReturnObject(SEARCH_BAR_EDIT_TEXT_RES_ID, 10) ?: findObject(By.focused(true))
		Assert.assertNotNull("Search edit text not focused", searchEditText)
		searchEditText.text = searchQuery

		if (isKeyboardOpen()) {
			pressEnter()
			waitForIdle()
			pressBack()
		}

		val isSearchLoaded = waitAndFind(CW_RECYCLER_RES_ID)
		Assert.assertTrue("Search not loaded", isSearchLoaded)

		UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
			if (!recyclerView.scrollForward(10)) {
				swipeUpFromCenter(10)
			}
			waitForIdle()
			clickOnStepperRecursively()
			waitForIdle()

			if (isBMSMPresent()) {
				Log.d(LOG_TAG, "BMSM present")
				handleBMSM()
			}
		}
	}
}

fun MacrobenchmarkScope.clickOnStepperRecursively(): Boolean {
	val screenHeight = device.displayHeight
	val maxScrolls = 10
	var scrollAttempts = 0

	while (scrollAttempts < maxScrolls) {
		val root = device.findObject(By.pkg(packageName).depth(0)) ?: return false

		val stepper = findStepperRecursively(root, screenHeight)
		if (stepper != null) {
			val bounds = stepper.visibleBounds
			val safeX = bounds.centerX().coerceIn(bounds.left + 10, bounds.right - 10)
			val safeY = bounds.centerY().coerceIn(bounds.top + 10, bounds.bottom - 10)

			if (bounds.contains(safeX, safeY)) {
				device.click(safeX, safeY)
				return true
			}
		}

		device.swipeUpFromCenter(10)
		scrollAttempts++
	}

	return false
}

fun findStepperRecursively(root: UiObject2, screenHeight: Int): UiObject2? {
	val bounds = root.visibleBounds
	val centerY = bounds.centerY()

	// Avoid header/footer strip clicks
	val inVisibleRegion = centerY in (screenHeight * 0.15).toInt()..(screenHeight * 0.85).toInt()

	if (root.resourceName == "$PACKAGE_NAME:id/$STEPPER_RES_ID" && inVisibleRegion) {
		return root
	}

	for (child in root.children) {
		val result = findStepperRecursively(child, screenHeight)
		if (result != null) return result
	}

	return null
}



fun MacrobenchmarkScope.multipleOfferStripPresent(): Boolean = device.hasObject(By.res(packageName, "strip_animation_container"))

fun MacrobenchmarkScope.isBMSMPresent(): Boolean = device.hasObject(By.res(packageName, "design_bottom_sheet"))

fun MacrobenchmarkScope.isCartStripPresent(): Boolean = device.hasObject(By.res(packageName, CART_STRIP_RES_ID))

fun MacrobenchmarkScope.handleBMSM() {
	try {
		val bmsmSheet = waitAndFind(BOTTOM_SHEET_RES_ID)
		Assert.assertTrue("BMSM sheet did not open", bmsmSheet)
		clickOnStepperRecursively()
		device.waitForIdle()

		// click on view size chart
		val viewSizeChart = device.findObject(By.text("View size chart"))
		if (viewSizeChart != null) {
			viewSizeChart.click()
			device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS / 2)
			findAndReturnObject(TOGGLE_BUTTON_RES_ID)?.click()

			// close size chart
			clickOuterIcon()
			device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS / 2)
		}

		// close bmsm bottomsheet
		clickOuterIcon()
		device.waitForIdle()
	} catch (e: StaleObjectException) {
		Log.e(LOG_TAG, "StaleObjectException in handleBMSM: ${e.message}")
		// Try a simplified approach using back press as fallback
		device.pressBack()
		device.waitForIdle()
	} catch (e: Exception) {
		Log.e(LOG_TAG, "Error in handleBMSM: ${e.message}")
	}
}
