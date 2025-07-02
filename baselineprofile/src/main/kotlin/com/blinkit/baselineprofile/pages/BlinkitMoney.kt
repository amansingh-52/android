package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.BLINK_IT_ADD_MONEY_PAGE_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.BLINK_IT_ADD_MONEY_RES_ID
import com.blinkit.baselineprofile.constants.BLINK_IT_MONEY_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openBlinkItMoney() {
	with(device) {
		findAndReturnObject(BLINK_IT_MONEY_RES_ID)?.also {
			it.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			findAndReturnObject( BLINK_IT_ADD_MONEY_RES_ID)?.click()
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			waitAndFind(BLINK_IT_ADD_MONEY_PAGE_CONTAINER_RES_ID)
			repeat(2) {
				pressBack()
				waitForIdle()
			}
		}
	}
}
