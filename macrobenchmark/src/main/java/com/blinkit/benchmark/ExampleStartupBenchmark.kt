package com.blinkit.benchmark

import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Navigates to the device's home screen, and launches the default activity (login page).
 * Tester is expected to move to feed once (login / skip login).
 *
 * This test records the app startup time for existing users.
 *
 * Before running this benchmark, switch your app's active
 * build variant to productionBenchmark (for both :blinkit, :macrobenchmark)
 */
@RunWith(AndroidJUnit4::class)
class ExampleStartupBenchmark {

	@get:Rule
	val benchmarkRule = MacrobenchmarkRule()

	companion object {

		const val blinkitProdAppId = "com.grofers.customerapp"
		const val targetResId = "cw_recycler_view"
	}

	private var setupCompleted = false

	@Test
	fun startup() = benchmarkRule.measureRepeated(packageName = blinkitProdAppId,
		metrics = listOf(StartupTimingMetric()),
		iterations = 5,
		startupMode = StartupMode.COLD,
		setupBlock = {
			if (!setupCompleted) {
				pressHome()
				startActivityAndWait()
				val isFeedLoaded = device.wait(
					Until.hasObject(
						By.res(packageName, targetResId)
					), TimeUnit.SECONDS.toMillis(30)
				)
				if (!isFeedLoaded) {
					Assert.fail("Please do login / skip login to visit feed")
				}
				setupCompleted = true
				killProcess()
			}
		}) {
		pressHome()
		startActivityAndWait()

		val isFeedLoaded = device.wait(
			Until.hasObject(
				By.res(packageName, targetResId)
			), TimeUnit.SECONDS.toMillis(30)
		)
		if (!isFeedLoaded) {
			Assert.fail("Couldn't load feed")
		}
	}
}
