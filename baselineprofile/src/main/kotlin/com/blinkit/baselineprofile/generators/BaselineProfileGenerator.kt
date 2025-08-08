package com.blinkit.baselineprofile.generators

import android.os.Build.VERSION_CODES
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.MOCK_LATITUDE
import com.blinkit.baselineprofile.constants.MOCK_LONGITUDE
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import com.blinkit.baselineprofile.pages.assertIfFeedShown
import com.blinkit.baselineprofile.pages.closeOnboardingViewIfPresent
import com.blinkit.baselineprofile.pages.doTabChange
import com.blinkit.baselineprofile.pages.handleNonServiceableLocation
import com.blinkit.baselineprofile.pages.loginIfOnLoginScreen
import com.blinkit.baselineprofile.pages.openBlinkItMoney
import com.blinkit.baselineprofile.pages.openBottomSheet
import com.blinkit.baselineprofile.pages.openBottomTabsPages
import com.blinkit.baselineprofile.pages.openCartPage
import com.blinkit.baselineprofile.pages.openListingPage
import com.blinkit.baselineprofile.pages.openPdpPage
import com.blinkit.baselineprofile.pages.openProfilePage
import com.blinkit.baselineprofile.pages.openSearchPage
import com.blinkit.baselineprofile.pages.scrollFeedPage
import com.blinkit.baselineprofile.pages.selectLocationIfLocationChooserDialogVisible
import com.blinkit.baselineprofile.utils.allowLocationDialogIfPresent
import com.blinkit.baselineprofile.utils.allowLocationIfPresent
import com.blinkit.baselineprofile.utils.grantLocationPermissions
import com.blinkit.baselineprofile.utils.grantNotificationPermission
import com.blinkit.baselineprofile.utils.setMockLocation
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4ClassRunner::class)
class BaselineProfileGenerator {

	@RequiresApi(VERSION_CODES.P)
	@get:Rule
	val rule = BaselineProfileRule()

	@RequiresApi(VERSION_CODES.P)
	@Before
	fun setUp() {
		grantLocationPermissions()
		grantNotificationPermission()
		setMockLocation(MOCK_LATITUDE, MOCK_LONGITUDE)
	}

	@RequiresApi(VERSION_CODES.P)
	@Test
	fun generateBaselineProfile() {
		Log.i(LOG_TAG, "==== STARTING BASELINE PROFILE GENERATION ====")
		rule.collect(
			packageName = PACKAGE_NAME, stableIterations = 2, maxIterations = 2
		) {
			pressHome(1500)
			try {
				startActivityAndWait()
			} catch (e: Exception) {
				Log.e(LOG_TAG, "Exception in startActivityAndWait: ${e.message}")
				return@collect
			}
			device.waitForWindowUpdate(packageName, WINDOW_UPDATE_TIMEOUT_IN_MILLIS)
			device.allowLocationIfPresent()
			loginIfOnLoginScreen()
			device.allowLocationDialogIfPresent()
			handleNonServiceableLocation()
			selectLocationIfLocationChooserDialogVisible()
			assertIfFeedShown()
			closeOnboardingViewIfPresent()
			openBottomSheet()
			openBottomTabsPages()
			openListingPage()
			openPdpPage()
			openSearchPage()
			openCartPage()
			openProfilePage()
			openBlinkItMoney()
			scrollFeedPage()
			doTabChange()
		}

		Log.i(LOG_TAG, "==== COMPLETED BASELINE PROFILE GENERATION ====")
	}
}
