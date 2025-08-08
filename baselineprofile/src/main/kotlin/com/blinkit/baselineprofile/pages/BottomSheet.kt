package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.GROUP_IMAGE_GRID_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openBottomSheet() {
	Log.d(LOG_TAG, "openBottomSheet() called")
	val isGroupImageGridVisible = waitAndFind(GROUP_IMAGE_GRID_RES_ID, 5)

	if (isGroupImageGridVisible) {
		Log.d(LOG_TAG, "performBottomSheetClick() called")
		performBottomSheetClick()
		device.pressBack()
	}
	Log.d(LOG_TAG, "openBottomSheet() finished")
}

fun MacrobenchmarkScope.performBottomSheetClick() {
	with(device) {
		findObject(
			By.res(
				packageName, GROUP_IMAGE_GRID_RES_ID
			)
		)?.let {
			it.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitAndFind(CW_RECYCLER_RES_ID, 10)
		}
	}
}
