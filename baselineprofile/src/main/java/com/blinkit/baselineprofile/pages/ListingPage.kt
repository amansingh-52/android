package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.BOTTOM_NAV_BAR_RES_ID
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.FL_DETAIL_RES_ID
import com.blinkit.baselineprofile.constants.IMAGE_BACKGROUND_RES_ID
import com.blinkit.baselineprofile.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.openListingPage() {
	with(device) {
		findObject(By.res(packageName, BOTTOM_NAV_BAR_RES_ID)).children.getOrNull(2)?.also {
			it.click()
			waitForWindowUpdate(packageName, 30)

			val categoryPageOpened = waitAndFind(CW_RECYCLER_RES_ID)
			Assert.assertTrue("Category Page didn't open!", categoryPageOpened)

			val card = findObject(By.res(packageName, IMAGE_BACKGROUND_RES_ID))
			Assert.assertNotNull("Category card not found", card)

			card.click()
			waitForWindowUpdate(packageName, 30)

			val plpPageOpened = waitAndFind(FL_DETAIL_RES_ID)
			Assert.assertTrue("PLP didn't open!", plpPageOpened)
		}
	}
}
