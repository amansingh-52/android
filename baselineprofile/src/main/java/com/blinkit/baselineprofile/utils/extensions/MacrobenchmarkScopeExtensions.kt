package com.blinkit.baselineprofile.utils.extensions

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.location.provider.ProviderProperties
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOGIN_CONTAINER
import com.blinkit.baselineprofile.constants.SKIP_LOGIN_RES_ID
import com.blinkit.baselineprofile.constants.VIEW_SEARCHING_TIMEOUT_IN_MILLIS
import org.junit.Assert
import java.util.concurrent.TimeUnit

fun MacrobenchmarkScope.grantPermissions() {
	InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
		"pm grant $packageName android.permission.ACCESS_FINE_LOCATION"
	)
	InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
		"pm grant $packageName android.permission.ACCESS_COARSE_LOCATION"
	)
}

fun MacrobenchmarkScope.grantNotificationPermission() {
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		val command = "pm grant $packageName ${Manifest.permission.POST_NOTIFICATIONS}"
		val output = device.executeShellCommand(command)
		Assert.assertEquals("", output)
	}
}

fun MacrobenchmarkScope.setMockLocation(latitude: Double, longitude: Double) {
	device.executeShellCommand("appops set com.blinkit.baselineprofile android:mock_location allow")

	val handler = Handler(Looper.getMainLooper())

	handler.post(object: Runnable {
		override fun run() {
			val locationManager =
				InstrumentationRegistry.getInstrumentation().context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

			// Create a mock location object
			val mockLocation = Location(LocationManager.GPS_PROVIDER)
			mockLocation.latitude = latitude
			mockLocation.longitude = longitude
			mockLocation.altitude = 0.0 // Set altitude if needed
			mockLocation.time = System.currentTimeMillis() // Set current time
			mockLocation.accuracy = 1f // Set accuracy if needed
			mockLocation.elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()

			try {
				// @throws IllegalArgumentException if a provider with the given name already exists
				locationManager.addTestProvider(
					LocationManager.GPS_PROVIDER,
					false,
					false,
					false,
					false,
					false,
					true,
					true,
					ProviderProperties.POWER_USAGE_MEDIUM,
					ProviderProperties.ACCURACY_FINE
				)
			} catch (ignored: IllegalArgumentException) {
			}

			try {
				// @throws IllegalArgumentException if no provider with the given name exists
				locationManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)
			} catch (ignored: IllegalArgumentException) {
				locationManager.addTestProvider(
					LocationManager.GPS_PROVIDER,
					false,
					false,
					false,
					false,
					false,
					true,
					true,
					ProviderProperties.POWER_USAGE_MEDIUM,
					ProviderProperties.ACCURACY_FINE
				)
			}

			try {
				// @throws IllegalArgumentException if no provider with the given name exists
				locationManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, mockLocation)
			} catch (ignored: IllegalArgumentException) {
				locationManager.addTestProvider(
					LocationManager.GPS_PROVIDER,
					false,
					false,
					false,
					false,
					false,
					true,
					true,
					ProviderProperties.POWER_USAGE_MEDIUM,
					ProviderProperties.ACCURACY_FINE
				)
				locationManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)
				locationManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, mockLocation)
			}

			handler.postDelayed(this, 1000)
		}
	})
}

fun MacrobenchmarkScope.waitAndFind(resourceId: String, timeoutInSeconds: Long = 50): Boolean {
	return device.wait(
		Until.hasObject(
			By.res(packageName, resourceId)
		), TimeUnit.SECONDS.toMillis(timeoutInSeconds)
	)
}

fun MacrobenchmarkScope.findById(resourceId: String, timeout: Long = 50): UiObject2? {
	return device.findObject(By.res(packageName, resourceId))
}

fun MacrobenchmarkScope.findResCard(resourceId: String): UiObject2? {
	return device.findObject(By.res(packageName, resourceId)).children.find { item ->
		item.visibleBounds.bottom >= device.displayWidth * 0.6
	}
}

fun MacrobenchmarkScope.openDeepLink(deeplink: String) {
	device.executeShellCommand("am start -a android.intent.action.VIEW -d $deeplink $packageName")
}

/**
 * Scrolls recycler view with id `cw_recycler_view`
 */
fun MacrobenchmarkScope.scrollCWScreen() {
	with(device) {
		UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
			repeat(3) {
				if (!recyclerView.scrollForward(10)) {
					swipeUpFromCenter(10)
				}
			}
			waitForIdle()
		}
	}
}

fun MacrobenchmarkScope.skipLoginIfOnLoginScreen() {
	//check whether `LOGIN_CONTAINER` is being shown on screen
	val isOnLoginPage = waitAndFind(LOGIN_CONTAINER)

	// if login page is being shown then we will click `skip_login`
	if (isOnLoginPage) {
		val skipButtonPresent = waitAndFind(SKIP_LOGIN_RES_ID)
		//check if skip button is available or not
		Assert.assertTrue("Didn't Find Skip Button", skipButtonPresent)
		device.findObject(By.res(packageName, SKIP_LOGIN_RES_ID)).click()
		device.waitForWindowUpdate(packageName, VIEW_SEARCHING_TIMEOUT_IN_MILLIS)
	}
}

fun MacrobenchmarkScope.assertIfFeedShown() {
	//check if feed on CW page is loaded or not
	val isFeedLoaded = waitAndFind(CW_RECYCLER_RES_ID)
	Assert.assertTrue("CW not launched", isFeedLoaded)
	// now scrolling home feed
}
