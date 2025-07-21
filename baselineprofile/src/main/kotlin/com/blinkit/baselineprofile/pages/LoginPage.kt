package com.blinkit.baselineprofile.pages

import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import com.blinkit.baselineprofile.constants.LOGIN_CONTAINER
import com.blinkit.baselineprofile.constants.LOGIN_CONTINUE_BUTTON_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.MOCK_OTP
import com.blinkit.baselineprofile.constants.MOCK_PHONE_NUMBER
import com.blinkit.baselineprofile.constants.OTP_EDIT_TEXT_RES_ID
import com.blinkit.baselineprofile.constants.PHONE_NUMBER_EDIT_TEXT_RES_ID
import com.blinkit.baselineprofile.constants.PHONE_NUMBER_LAYOUT_RES_ID
import com.blinkit.baselineprofile.constants.SKIP_LOGIN_RES_ID
import com.blinkit.baselineprofile.constants.VIEW_SEARCHING_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.utils.isCwVisible
import com.blinkit.baselineprofile.utils.waitAndFind
import org.junit.Assert

fun MacrobenchmarkScope.skipLoginIfOnLoginScreen() {
	// check whether `LOGIN_CONTAINER` is being shown on screen
	val isOnLoginPage = waitAndFind(LOGIN_CONTAINER)

	// if login page is being shown then we will click `skip_login`
	if (isOnLoginPage) {
		val skipButtonPresent = waitAndFind(SKIP_LOGIN_RES_ID)
		// check if skip button is available or not
		Assert.assertTrue("Didn't Find Skip Button", skipButtonPresent)
		device.findObject(By.res(packageName, SKIP_LOGIN_RES_ID)).click()
		device.waitForIdle()
	}
}

fun MacrobenchmarkScope.loginIfOnLoginScreen(onLoginCompleted: (() -> Unit)? = null) {
	if (isCwVisible()) return
	val isOnLoginPage = waitAndFind(LOGIN_CONTAINER)

	if (isOnLoginPage) {
		with(device) {
			val clPhone = findObject(By.res(packageName, PHONE_NUMBER_LAYOUT_RES_ID))
			Assert.assertNotNull("Phone container not found", clPhone)
			clPhone.click()
			waitForIdle() // Good practice after a click

			// Find phone input, using a more stable selector if focus is flaky
			val inputPhone = wait(Until.findObject(By.focused(true)), VIEW_SEARCHING_TIMEOUT_IN_MILLIS)
				?: wait(Until.findObject(By.res(packageName, PHONE_NUMBER_EDIT_TEXT_RES_ID)), VIEW_SEARCHING_TIMEOUT_IN_MILLIS) // Replace with actual ID if available
			Assert.assertNotNull("Phone input field not found", inputPhone)
			inputPhone.text = MOCK_PHONE_NUMBER
			waitForIdle()

			val continueButton = findObject(By.res(packageName, LOGIN_CONTINUE_BUTTON_RES_ID))
			Assert.assertNotNull("Continue button not found", continueButton)
			continueButton.click()

			val otpEditText = wait(
				Until.findObject(By.res(packageName, OTP_EDIT_TEXT_RES_ID).enabled(true)), // Wait for it to be present AND enabled
				VIEW_SEARCHING_TIMEOUT_IN_MILLIS
			)
			Assert.assertNotNull("OTP EditText not found or not enabled after wait", otpEditText)
			otpEditText.text = MOCK_OTP
			Log.d(LOG_TAG, "OTP entered ")
			waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS) // Good practice after setting text
			Log.d(LOG_TAG, "login completed ")
			onLoginCompleted?.invoke()
		}
	}
}
