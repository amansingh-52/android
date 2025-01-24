package com.blinkit.baselineprofile.pages

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import com.blinkit.baselineprofile.constants.LOGIN_CONTAINER
import com.blinkit.baselineprofile.constants.MOCK_OTP
import com.blinkit.baselineprofile.constants.MOCK_PHONE_NUMBER
import com.blinkit.baselineprofile.constants.SKIP_LOGIN_RES_ID
import com.blinkit.baselineprofile.constants.VIEW_SEARCHING_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.skipLoginIfOnLoginScreen() {
	//check whether `LOGIN_CONTAINER` is being shown on screen
	val isOnLoginPage = waitAndFind(LOGIN_CONTAINER)

	// if login page is being shown then we will click `skip_login`
	if (isOnLoginPage) {
		val skipButtonPresent = waitAndFind(SKIP_LOGIN_RES_ID)
		//check if skip button is available or not
		Assert.assertTrue("Didn't Find Skip Button", skipButtonPresent)
		device.findObject(By.res(packageName, SKIP_LOGIN_RES_ID)).click()
		device.waitForWindowUpdate(packageName, VIEW_SEARCHING_TIMEOUT_IN_MILLIS)
	}
}

fun MacrobenchmarkScope.loginIfOnLoginScreen() {
	val isOnLoginPage = waitAndFind(LOGIN_CONTAINER)

	if (isOnLoginPage) {
		with(device) {
			val clPhone = findObject(By.res(packageName, "cl_phone"))
			Assert.assertNotNull("Phone container not found", clPhone)
			clPhone.click()
			waitForIdle()

			val inputPhone = findObject(By.focused(true))
			inputPhone.text = MOCK_PHONE_NUMBER

			findObject(By.res(packageName, "continue_button")).click()
			waitForWindowUpdate(packageName, VIEW_SEARCHING_TIMEOUT_IN_MILLIS)

			val otpText = findObject(By.focused(true))
			Assert.assertNotNull("Otp text not focused", otpText)
			otpText.text = MOCK_OTP

			waitForWindowUpdate(packageName, VIEW_SEARCHING_TIMEOUT_IN_MILLIS)
		}
	}
}

