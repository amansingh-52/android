package com.blinkit.baselineprofile.generators

import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4ClassRunner::class)
class StartupProfileGenerator {
	@RequiresApi(VERSION_CODES.P)
	@get:Rule
	val rule = BaselineProfileRule()

	@RequiresApi(VERSION_CODES.P)
	@Test
	fun generateStartupProfile() {
		rule.collect(
			packageName = PACKAGE_NAME,
			maxIterations = 7,
			stableIterations = 2,
			includeInStartupProfile = true
		) {
			startActivityAndWait()
		}
	}
}
