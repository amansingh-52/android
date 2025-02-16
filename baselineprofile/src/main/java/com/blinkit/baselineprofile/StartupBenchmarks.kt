package com.blinkit.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.blinkit.baselineprofile.constants.MOCK_LATITUDE
import com.blinkit.baselineprofile.constants.MOCK_LONGITUDE
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.pages.assertIfFeedShown
import com.blinkit.baselineprofile.pages.skipLoginIfOnLoginScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class StartupBenchmarks {

	@get:Rule
	val rule = MacrobenchmarkRule()

	@Test
	fun startupNoCompilation() = startBenchmarking(CompilationMode.None())

	@Test
	fun startupPartialWithBaselineProfiles() =
		startBenchmarking(CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require))

	private fun startBenchmarking(compilationMode: CompilationMode) {
		rule.measureRepeated(
			packageName = PACKAGE_NAME,
			metrics = listOf(StartupTimingMetric()),
			compilationMode = compilationMode,
			startupMode = StartupMode.COLD,
			iterations = 10,
			setupBlock = getSetupBlock(),
			measureBlock = getMeasuringBlock()
		)
	}

	private fun getMeasuringBlock(): MacrobenchmarkScope.() -> Unit = {
		setMockLocation(MOCK_LATITUDE, MOCK_LONGITUDE)
		startActivityAndWait()
		grantPermissions()
		grantNotificationPermission()
		device.allowLocationIfPresent()

		skipLoginIfOnLoginScreen()
		assertIfFeedShown()
	}

	private fun getSetupBlock(): MacrobenchmarkScope.() -> Unit = {
		device.executeShellCommand("pm clear $PACKAGE_NAME")
		pressHome()
	}
}
