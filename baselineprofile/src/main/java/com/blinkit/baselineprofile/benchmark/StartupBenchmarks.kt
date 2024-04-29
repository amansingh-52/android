package com.blinkit.baselineprofile.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.MOCK_LATITUDE
import com.blinkit.baselineprofile.constants.MOCK_LONGITUDE
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.utils.extensions.allowLocationIfPresent
import com.blinkit.baselineprofile.utils.extensions.grantNotificationPermission
import com.blinkit.baselineprofile.utils.extensions.grantPermissions
import com.blinkit.baselineprofile.utils.extensions.setMockLocation
import com.blinkit.baselineprofile.utils.extensions.skipLoginIfOnLoginScreen
import com.blinkit.baselineprofile.utils.extensions.waitAndFind
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * This test class benchmarks the speed of app startup.
 * Run this benchmark to verify how effective a Baseline Profile is.
 * It does this by comparing [CompilationMode.None], which represents the app with no Baseline
 * Profiles optimizations, and [CompilationMode.Partial], which uses Baseline Profiles.
 *
 * Run this benchmark to see startup measurements and captured system traces for verifying
 * the effectiveness of your Baseline Profiles. You can run it directly from Android
 * Studio as an instrumentation test, or run all benchmarks for a variant, for example benchmarkRelease,
 * with this Gradle task:
 * ```
 * ./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest
 * ```
 *
 * You should run the benchmarks on a physical device, not an Android emulator, because the
 * emulator doesn't represent real world performance and shares system resources with its host.
 *
 * For more information, see the [Macrobenchmark documentation](https://d.android.com/macrobenchmark#create-macrobenchmark)
 * and the [instrumentation arguments documentation](https://d.android.com/topic/performance/benchmarking/macrobenchmark-instrumentation-args).
 **/

@RunWith(AndroidJUnit4::class)
@LargeTest
class StartupBenchmarks {

	private var setupCompleted = false

	@get:Rule
	val rule = MacrobenchmarkRule()

	@Test
	fun startupNoCompilation() = startBenchmarking(CompilationMode.None())

	@Test
	fun startupPartialWithBaselineProfiles() =
		startBenchmarking(CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require))

	private fun startBenchmarking(compilationMode: CompilationMode, startupMode: StartupMode = StartupMode.COLD) {
		rule.measureRepeated(
			packageName = PACKAGE_NAME,
			metrics = listOf(StartupTimingMetric()),
			compilationMode = compilationMode,
			startupMode = startupMode,
			iterations = 10,
			setupBlock = getSetupBlock(),
			measureBlock = getMeasuringBlock()
		)
	}

	private fun getMeasuringBlock(): MacrobenchmarkScope.() -> Unit = {
		startActivityAndWait()
		if (waitAndFind(CW_RECYCLER_RES_ID).not()) {
			Assert.fail("Timeout: Could not find Home Fragment")
		}
	}

	private fun getSetupBlock(): MacrobenchmarkScope.() -> Unit = {
		pressHome()
		setMockLocation(MOCK_LATITUDE, MOCK_LONGITUDE)

		if (setupCompleted.not()) {
			startActivityAndWait()
			grantPermissions()
			grantNotificationPermission()

			skipLoginIfOnLoginScreen()
			setupCompleted = true
		}
		device.allowLocationIfPresent()
	}
}
