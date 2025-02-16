package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.IMAGE_CONTAINER_RES_ID
import com.blinkit.baselineprofile.constants.LOGIN_BUTTON_RES_ID

fun MacrobenchmarkScope.openProfilePage(isLogin: Boolean, updateLoginStatus: (Boolean) -> Unit) {
	with(device) {
		findObject(By.res(packageName, IMAGE_CONTAINER_RES_ID)).also {
			it.click()
			waitForWindowUpdate(packageName, 20)

			if (isLogin.not()) {
				findObject(By.res(packageName, LOGIN_BUTTON_RES_ID)).click()
				waitForWindowUpdate(packageName, 20)
				updateLoginStatus(true)
			} else {
				pressBack()
				waitForIdle()
			}
		}
	}
}
