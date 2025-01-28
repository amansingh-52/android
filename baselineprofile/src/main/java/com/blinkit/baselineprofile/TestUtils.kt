package com.blinkit.baselineprofile

import android.os.Environment
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.blinkit.baselineprofile.constants.BASELINE_SC_DIR
import java.util.concurrent.TimeUnit

fun MacrobenchmarkScope.waitAndFind(resourceId: String, timeoutInSeconds: Long = 50): Boolean {
	return device.wait(
		Until.hasObject(
			By.res(packageName, resourceId)
		), TimeUnit.SECONDS.toMillis(timeoutInSeconds)
	)
}

fun UiDevice.swipeUpFromCenter(steps: Int = 50) {
	val startX = displayWidth / 2 // X-coordinate at the center of the screen

	val startY = displayHeight / 2 // Y-coordinate near the bottom of the screen

	val endY = 100 // Y-coordinate near the top of the screen

	swipe(startX, startY, startX, endY, steps)
}
