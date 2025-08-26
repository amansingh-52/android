package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until.findObject
import com.blinkit.baselineprofile.constants.BOTTOM_SHEET_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.OUTER_ICON_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.findByTextAndReturnObject
import com.blinkit.baselineprofile.utils.findViewWithTextIteratively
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
	var isFeedLoaded = isCwVisible()
	if (!isFeedLoaded) {
		Log.d("BASELINE_PROFILE)", "CW not launched")
		selectLocationIfLocationChooserDialogVisible()
		isFeedLoaded = isCwVisible()
	}
	Assert.assertTrue("CW not launched", isFeedLoaded)
}

fun MacrobenchmarkScope.selectLocationIfLocationChooserDialogVisible() {
	Log.d("BASELINE_PROFILE)", "selectLocationIfLocationChooserDialogVisible called")
	val rootView: UiObject2? = device.findObject(
		By.pkg(packageName).depth(0)
	)
	val dialogRootView: UiObject2? = device.findObject(
		By.res("root_showcase_layout")
	)

	val enableDeviceLocationPopup = findViewWithTextIteratively(rootView, "Select location manually") ?: findViewWithTextIteratively(
		dialogRootView,
		"Select location manually"
	) ?: findByTextAndReturnObject("Select location manually")

	if (enableDeviceLocationPopup != null) {
		enableDeviceLocationPopup.click()
		device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
		Log.d("BASELINE_PROFILE)", "Enable location button is clicked")
	}


	if (ifLocationChooserDialogVisible()) {
		Log.d("BASELINE_PROFILE)", "LocationChooserDialog is visible")
		clickOnLocationTile("Zomato office")
		if (ifLocationChooserDialogVisible()) {
			clickOnLocationTile("Work")
		}
		Log.d("BASELINE_PROFILE)", "Enable location button is clicked")
	}
	Log.d("BASELINE_PROFILE)", "selectLocationIfLocationChooserDialogVisible COMPLETED")
}

fun MacrobenchmarkScope.ifLocationChooserDialogVisible() = device.findObject(By.res(packageName, "rvSearchAddress")) != null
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
			clickOnLocationTile("Zomato office")

			if (ifLocationChooserDialogVisible()) {
				clickOnLocationTile("Work")
			}
		}
	}
}

fun MacrobenchmarkScope.clickOnLocationTile(locationName: String) {
	Log.d("BASELINE_PROFILE)", "clickOnLocationTitle called")
	val locationTile = device.findObject(By.textContains(locationName))
	if (locationTile != null) {
		Log.d("BASELINE_PROFILE)", "clicking On Location Title ")
		locationTile.click()
		device.waitForIdle()
	} else {
		Log.d("BASELINE_PROFILE)", "finding  rvSearchAddress")
		val rv = findAndReturnObject("rvSearchAddress")
		Log.d("BASELINE_PROFILE)", "found  rvSearchAddress = $rv")
		val workLocation = findViewWithTextIteratively(rv, "Work")
		workLocation?.click()
	}
	Log.d("BASELINE_PROFILE)", "clickOnLocationTitle COMPLETED")
}

fun MacrobenchmarkScope.closeOnboardingViewIfPresent() {
	Log.d("BASELINE_PROFILE)", "close onboarding view called")
	val crossIcon = findAndReturnObject("on_boarding_cross_icon")
	if (crossIcon != null) {
		Log.d("BASELINE_PROFILE)", "onboarding view visible closing")
		crossIcon.click()
	}
	device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
	device.waitForIdle()
	Log.d("BASELINE_PROFILE)", "exiting onboarding view check")
}
