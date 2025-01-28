package com.blinkit.baselineprofile

import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.blinkit.baselineprofile.constants.MOCK_LATITUDE
import com.blinkit.baselineprofile.constants.MOCK_LONGITUDE
import com.blinkit.baselineprofile.constants.PACKAGE_NAME
import com.blinkit.baselineprofile.pages.assertIfFeedShown
import com.blinkit.baselineprofile.pages.doTabChange
import com.blinkit.baselineprofile.pages.loginIfOnLoginScreen
import com.blinkit.baselineprofile.pages.openBottomSheet
import com.blinkit.baselineprofile.pages.openCartPage
import com.blinkit.baselineprofile.pages.openListingPage
import com.blinkit.baselineprofile.pages.openPdpPage
import com.blinkit.baselineprofile.pages.openSearchPage
import com.blinkit.baselineprofile.pages.openProfilePage
import com.blinkit.baselineprofile.pages.scrollFeedPage
import com.blinkit.baselineprofile.pages.skipLoginIfOnLoginScreen
import okio.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

	private var isLogin = false

	@RequiresApi(VERSION_CODES.P)
	@get:Rule
	val rule = BaselineProfileRule()

	@RequiresApi(VERSION_CODES.P)
	@Test
	fun generate() {
		maxIterate(3) {
			rule.collect(
				packageName = PACKAGE_NAME, stableIterations = 1, maxIterations = 1, includeInStartupProfile = true
			) {

				pressHome()
				setMockLocation(MOCK_LATITUDE, MOCK_LONGITUDE)
				startActivityAndWait()
				grantPermissions()
				grantNotificationPermission()
				device.allowLocationIfPresent()

				skipLoginIfOnLoginScreen()
				assertIfFeedShown()
				openBottomSheet()
				openListingPage()
				openPdpPage()
				openSearchPage()
				openCartPage()
				openProfilePage(isLogin) { newLoginStatus ->
					isLogin = newLoginStatus
				}
				loginIfOnLoginScreen()
				scrollFeedPage()
				doTabChange()
			}
		}
	}

	private fun <T> maxIterate(attempts: Int, test: () -> T): T {
		(1..attempts).forEach {
			try {
				return test()
			} catch (e: Throwable) {
				if (it == attempts) throw e
			}
		}
		throw IOException("Invalid attempts")
	}
}
