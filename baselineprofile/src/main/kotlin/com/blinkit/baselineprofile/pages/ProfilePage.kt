package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import com.blinkit.baselineprofile.constants.CHAT_WINDOW_RES_ID
import com.blinkit.baselineprofile.constants.HORIZONTAL_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.PROFILE_ACTION_ITEM_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.PROFILE_IMAGE_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.clickAndPerformActions
import com.blinkit.baselineprofile.utils.findAndReturnObject
import com.blinkit.baselineprofile.utils.findByTextAndReturnObject
import com.blinkit.baselineprofile.utils.findViewWithTextIteratively
import com.blinkit.baselineprofile.utils.waitAndFind

fun MacrobenchmarkScope.openProfilePage() {
	with(device) {
		findAndReturnObject(PROFILE_IMAGE_RES_ID)?.also {
			it.clickAndPerformActions(this, this@openProfilePage) {
				waitAndFind(PROFILE_ACTION_ITEM_CONTAINER_RES_ID)
				openSupport()
				openYourOrders()
			}
		}
	}
}

fun MacrobenchmarkScope.openSupport() {
	with(device) {
		(findByTextAndReturnObject("Need help?") ?: findByTextAndReturnObject("Support"))?.also {
			it.clickAndPerformActions(this, this@openSupport) {
				waitAndFind(CHAT_WINDOW_RES_ID)
			}
		} ?: run {
			Log.d(LOG_TAG, "Support not found")
		}
	}
}

fun MacrobenchmarkScope.openYourOrders() {
	with(device) {
		waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
		waitForIdle()
		val rootView: UiObject2? = device.findObject(
			By.pkg(packageName).depth(0)
		)

		val yourOrders = findViewWithTextIteratively(rootView, "Your orders")
		yourOrders?.clickAndPerformActions(this, this@openYourOrders) {
			waitAndFind(HORIZONTAL_RECYCLER_RES_ID)
			openOrderSummary()
		} ?: run {
			Log.d(LOG_TAG, "Your orders not found")
		}
	}
}

fun MacrobenchmarkScope.openOrderSummary() {
	with(device) {
		findAndReturnObject(HORIZONTAL_RECYCLER_RES_ID)?.also {
			it.clickAndPerformActions(this, this@openOrderSummary) {
				findByTextAndReturnObject("Order summary")
				openRating()
			}
		} ?: run {
			Log.d(LOG_TAG, "Order summary not found")
		}
	}
}

fun MacrobenchmarkScope.openRating() {
	with(device) {
		findByTextAndReturnObject("Rate now")?.also {
			it.clickAndPerformActions(this, this@openRating) {
				findByTextAndReturnObject("Ratings and Reviews")
			}
		} ?: run {
			Log.d(LOG_TAG, "Rate now not found")
		}
	}
}
