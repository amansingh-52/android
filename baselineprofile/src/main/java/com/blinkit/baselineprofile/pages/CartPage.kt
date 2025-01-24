package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.CART_STRIP_RES_ID
import com.blinkit.baselineprofile.constants.CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.STRIP_CONTAINER_RES_ID
import com.blinkit.baselineprofile.swipeUpFromCenter
import com.blinkit.baselineprofile.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.openCartPage() {
	with(device) {
		val cartStripPresent = waitAndFind(CART_STRIP_RES_ID)
		Assert.assertTrue("Not able to find cart strip", cartStripPresent)

		findObject(By.res(packageName, STRIP_CONTAINER_RES_ID)).findObject(By.res(packageName, CONTAINER_RES_ID)).also {
			it.click()
			waitForWindowUpdate(packageName, 30)
			waitForIdle()

			val hasOpenedCartPage = waitAndFind(CW_RECYCLER_RES_ID)
			Assert.assertTrue("Didn't find cart page", hasOpenedCartPage)

			repeat(2) {
				swipeUpFromCenter()
			}
			waitForIdle()

			pressBack()
			pressBack()
			waitForIdle()
		}
	}
}
