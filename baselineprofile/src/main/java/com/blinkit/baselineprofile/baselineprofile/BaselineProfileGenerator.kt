package com.blinkit.baselineprofile.baselineprofile

import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.blinkit.baselineprofile.constants.MOCK_LATITUDE
import com.blinkit.baselineprofile.constants.MOCK_LONGITUDE
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.utils.extensions.allowLocationIfPresent
import com.blinkit.baselineprofile.utils.extensions.grantNotificationPermission
import com.blinkit.baselineprofile.utils.extensions.assertIfFeedShown
import com.blinkit.baselineprofile.utils.extensions.grantPermissions
import com.blinkit.baselineprofile.utils.extensions.scrollCWScreen
import com.blinkit.baselineprofile.utils.extensions.setMockLocation
import com.blinkit.baselineprofile.utils.extensions.skipLoginIfOnLoginScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * This test class generates a basic startup baseline profile for the target package.
 *
 * We recommend you start with this but add important user flows to the profile to improve their performance.
 * Refer to the [baseline profile documentation](https://d.android.com/topic/performance/baselineprofiles)
 * for more information.
 *
 * You can run the generator with the "Generate Baseline Profile" run configuration in Android Studio or
 * the equivalent `generateBaselineProfile` gradle task:
 * ```
 * ./gradlew :blinkit:generateReleaseBaselineProfile
 * ```
 * The run configuration runs the Gradle task and applies filtering to run only the generators.
 *
 * Check [documentation](https://d.android.com/topic/performance/benchmarking/macrobenchmark-instrumentation-args)
 * for more information about available instrumentation arguments.
 *
 * After you run the generator, you can verify the improvements running the [StartupBenchmarks] benchmark.
 *
 * When using this class to generate a baseline profile, only API 33+ or rooted API 28+ are supported.
 *
 * The minimum required version of androidx.benchmark to generate a baseline profile is 1.2.0.
 *
 *
 *
 *
 *
 * # In order to generate baseline profile, do the following steps :
 * * in `gradle.properties` file add
 *          `android.experimental.lint.version=8.3.1
 *           org.gradle.configuration-cache=true
 *           android.enableJetifier=true`
 *
 * * Update `AGP` version  to `8.3.1` in `libs.versions.toml` of ***`/droid-libs` module.***
 * * in gradle-wrapper.properties update: `distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip`
 * * uncomment below line in build.gradle (Module : blinkit)
 *      	`baselineProfile {
 *          	dexLayoutOptimization = true
 *          }`
 *
 * ***NOTE:*** Make Sure you are using `libs.version.toml` at `/Android/quick-delivery-sdk/`**`droid-libs`**`/dependency-management/libs.version.toml`
 * **NOT** at `/Android/quick-delivery-sdk/`**`android-libs`**`/dependency-management`
 **/
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

	@RequiresApi(VERSION_CODES.P)
	@get:Rule
	val rule = BaselineProfileRule()

	@RequiresApi(VERSION_CODES.P)
	@Test
	fun generate() {
		rule.collect(
			packageName = PACKAGE_NAME, includeInStartupProfile = true
		) {

			pressHome()
			setMockLocation(MOCK_LATITUDE, MOCK_LONGITUDE)
			startActivityAndWait()
			grantPermissions()
			grantNotificationPermission()
			device.allowLocationIfPresent()

			skipLoginIfOnLoginScreen()
			assertIfFeedShown()
			scrollCWScreen()
		}
	}
}
