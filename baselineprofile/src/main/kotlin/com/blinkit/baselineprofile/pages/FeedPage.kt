package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.OUTER_ICON_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.isCwVisible
import com.blinkit.baselineprofile.utils.scrollCw
import com.blinkit.baselineprofile.utils.waitAndFind
import org.junit.Assert

/**
 * Scrolls recycler view with id `cw_recycler_view`
 */
fun MacrobenchmarkScope.scrollFeedPage() {
	Log.d(LOG_TAG, "scrollFeedPage called")
	val isBottomSheetPresent = waitAndFind(BOTTOM_SHEET_RES_ID, 5)
	if (isBottomSheetPresent) {
		device.findObject(By.res(packageName, OUTER_ICON_RES_ID)).click()
	}

	assertIfFeedShown()
	repeat(2) {
		scrollCw(10)
	}
	Log.d(LOG_TAG, "scrollFeedPage finished")
}

fun MacrobenchmarkScope.assertIfFeedShown() {
	Log.d("BASELINE_PROFILE)", "assertIfFeedShown")
	// check if feed on CW page is loaded or not
	val isFeedLoaded = waitAndFind(CW_RECYCLER_RES_ID)
	Assert.assertTrue("CW not launched", isFeedLoaded)
}

fun MacrobenchmarkScope.selectLocationIfLocationChooserDialogVisible() {
	Log.d("BASELINE_PROFILE)", "selectLocationIfLocationChooserDialogVisible called")

	val enableDeviceLocationPopup = device.findObject(By.text("Select location manually"))
	if (enableDeviceLocationPopup != null) {
		enableDeviceLocationPopup.click()
		device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
		Log.d("BASELINE_PROFILE)", "Enable location button is clicked")
	}
	val locationChooserDialog = device.findObject(By.res(packageName, "rvSearchAddress"))

	if (locationChooserDialog != null) {
		Log.d("BASELINE_PROFILE)", "LocationChooserDialog is visible")
		clickOnLocationTile("Zomato corporate office")
		Log.d("BASELINE_PROFILE)", "Enable location button is clicked")
	}
}

fun MacrobenchmarkScope.handleNonServiceableLocation() {
	with(device) {
		// when location is selected one time then from next time
		// select location flow is not shown hence adding check
		if (isCwVisible()) return
		waitAndFind("select_location")
		val buttonPresent = findObject(By.res(packageName, "select_location"))
		if (buttonPresent != null) {
			buttonPresent.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			clickOnLocationTile("Zomato corporate office")
		}
	}
}
fun MacrobenchmarkScope.clickOnLocationTile(locationName: String) {
	val locationTile = device.findObject(By.textContains(locationName))
	if (locationTile != null) {
		locationTile.click()
		device.waitForIdle()
	} else {
		val locationRv = UiScrollable(UiSelector().resourceId("rvSearchAddress").scrollable(true))
		locationRv.scrollIntoView(UiSelector().textContains(locationName))
		device.findObject(By.textContains(locationName))?.click()
	}
}
