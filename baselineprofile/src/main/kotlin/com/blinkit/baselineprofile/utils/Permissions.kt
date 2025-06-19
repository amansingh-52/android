package com.blinkit.baselineprofile.utils

import android.Manifest
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import androidx.test.platform.app.InstrumentationRegistry
import com.blinkit.baselineprofile.constants.PACKAGE_NAME

@RequiresApi(VERSION_CODES.P)
fun grantLocationPermissions() {
	InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
		PACKAGE_NAME,
		Manifest.permission.ACCESS_FINE_LOCATION
	)
	InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
		PACKAGE_NAME,
		Manifest.permission.ACCESS_COARSE_LOCATION
	)
}

@RequiresApi(VERSION_CODES.P)
fun grantNotificationPermission() {
	if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) {
		InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
			PACKAGE_NAME, Manifest.permission.POST_NOTIFICATIONS
		)
	}
}

