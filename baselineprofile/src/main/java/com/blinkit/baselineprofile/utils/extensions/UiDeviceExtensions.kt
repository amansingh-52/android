package com.blinkit.baselineprofile.utils.extensions

import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector

fun UiDevice.allowLocationIfPresent() {
    val locationDialogOkButton = findObject(UiSelector().text("OK"))
    if (locationDialogOkButton.exists())
        locationDialogOkButton.click()
}

fun UiDevice.swipeUpFromCenter(steps: Int = 50) {
	val startX = displayWidth / 2 // X-coordinate at the center of the screen

	val startY = displayHeight / 2 // Y-coordinate near the bottom of the screen

	val endY = 100 // Y-coordinate near the top of the screen

	swipe(startX, startY, startX, endY, steps)
}
