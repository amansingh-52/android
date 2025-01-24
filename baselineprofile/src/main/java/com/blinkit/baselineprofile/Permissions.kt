package com.blinkit.baselineprofile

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
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import org.junit.Assert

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

fun UiDevice.allowLocationIfPresent() {
	val locationDialogOkButton = findObject(UiSelector().text("OK"))
	if (locationDialogOkButton.exists())
		locationDialogOkButton.click()
}
