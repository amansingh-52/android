package com.blinkit.baselineprofile.utils

import android.app.UiAutomation
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.location.provider.ProviderProperties
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.annotation.WorkerThread
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import com.blinkit.baselineprofile.constants.ALLOW_MOCK_LOCATION_COMMAND
import com.blinkit.baselineprofile.constants.CW_RECYCLER_RES_ID
import com.blinkit.baselineprofile.constants.LOG_TAG
import com.blinkit.baselineprofile.constants.OUTER_ICON_RES_ID
import com.blinkit.baselineprofile.constants.WINDOW_UPDATE_TIMEOUT_IN_MILLIS
import org.junit.Assert
import java.io.FileInputStream
import java.util.concurrent.TimeUnit

const val BASELINE_SC_DIR = "Android/media/com.blinkit.baselineprofile/additional_test_output/baseline_screenshots"
fun MacrobenchmarkScope.waitAndFind(resourceId: String, timeoutInSeconds: Long = 20): Boolean = device.wait(
	Until.hasObject(
		By.res(packageName, resourceId)
	),
	TimeUnit.SECONDS.toMillis(timeoutInSeconds)
)

fun MacrobenchmarkScope.findAndReturnObject(resourceId: String, timeoutInSeconds: Long = 20): UiObject2? = device.wait(
	Until.findObject(
		By.res(packageName, resourceId)
	),
	TimeUnit.SECONDS.toMillis(timeoutInSeconds)
)

fun UiDevice.swipeUpFromCenter(steps: Int = 50, isForward: Boolean = true) {
	val startX = displayWidth / 2 // X-coordinate at the center of the screen

	val startY = displayHeight / 2 // Y-coordinate near the bottom of the screen

	val endY = 100.takeIf { isForward } ?: (startY + 100) // Y-coordinate near the top of the screen

	swipe(startX, startY, startX, endY, steps)
}

fun MacrobenchmarkScope.scrollCw(steps: Int = 10, isForward: Boolean = true) {
	with(device) {
		UiScrollable(UiSelector().resourceId("$packageName:id/$CW_RECYCLER_RES_ID")).also { recyclerView ->
			if (!recyclerView.scrollForward(steps)) {
				swipeUpFromCenter(steps, isForward)
			}
			waitForIdle()
		}
	}
}

fun MacrobenchmarkScope.closeBottomSheet() {
	val outerIcon = device.findObject(By.res(packageName, OUTER_ICON_RES_ID))
	Assert.assertNotNull("Outer icon to close the bottom sheet not found", outerIcon)
	outerIcon.click()
}

fun createScreenDirectory() {
	val baselineScreenShotDir = "${Environment.getExternalStorageDirectory().path}/$BASELINE_SC_DIR"
	InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("mkdir -p $baselineScreenShotDir")
}

@WorkerThread
fun captureScreenshot(fileName: String) {
	val baselineScreenShotDir = "${Environment.getExternalStorageDirectory().path}/$BASELINE_SC_DIR/$fileName.png"
	InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("screencap $baselineScreenShotDir")
}

fun UiDevice.clearData(scope: MacrobenchmarkScope) {
	val command = "pm clear ${scope.packageName}"
	val output = executeShellCommand(command)
}

fun UiAutomation.executeShellCommandBlocking(command: String) {
	val pfd = executeShellCommand(command)
	FileInputStream(pfd.fileDescriptor).use {
		Log.i(LOG_TAG, "executeShellCommandBlocking: $command output: " + it.readBytes().toString(Charsets.UTF_8))
	}
}

fun MacrobenchmarkScope.isCwVisible() = device.findObject(By.res(packageName, CW_RECYCLER_RES_ID)) != null

fun MacrobenchmarkScope.clickOuterIcon() {
	val outerIcon = device.findObject(By.res(packageName, OUTER_ICON_RES_ID))
	Assert.assertNotNull("Outer icon not found", outerIcon)
	outerIcon.click()
}

fun isKeyboardOpen(): Boolean {
	val result =
		UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).executeShellCommand("dumpsys input_method | grep mInputShown")
	return result.contains("mInputShown=true", ignoreCase = true)
}

fun UiDevice.allowLocationIfPresent() {
	Log.d(LOG_TAG, " allowLocationIfPresent:")
	val locationDialogOkButton = findObject(UiSelector().text("OK"))
	val locationEnableButton = findObject(UiSelector().text("Turn on"))
	if (locationDialogOkButton.exists()) {
		locationDialogOkButton.click()
		Log.d(LOG_TAG, " allowLocationIfPresent:  clicked")
	}

	if (locationEnableButton.exists()) {
		locationEnableButton.click()
		Log.d(LOG_TAG, " allowLocationIfPresent:  clicked")
	}
}

fun UiDevice.allowLocationDialogIfPresent() {
	Log.d(LOG_TAG, "allowLocationDialogIfPresent: ")
	val locationDialogOkButton = findObject(UiSelector().text("Turn on"))
	if (locationDialogOkButton.exists()) {
		locationDialogOkButton.click()
		Log.d(LOG_TAG, " locationDialogOkButton clicked")
	}
}

fun setMockLocation(latitude: Double, longitude: Double, onLocationSet: () -> Unit = {}) {
	InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommandBlocking(ALLOW_MOCK_LOCATION_COMMAND)
	val handler = Handler(Looper.getMainLooper())

	handler.post {
		val locationManager =
			InstrumentationRegistry.getInstrumentation().context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

		// Create a mock location object
		val mockLocation = Location(LocationManager.GPS_PROVIDER)
		mockLocation.latitude = latitude
		mockLocation.longitude = longitude
		mockLocation.altitude = 0.0 // Set altitude if needed
		mockLocation.time = System.currentTimeMillis() // Set current time
		mockLocation.accuracy = 5.0f // Set accuracy if needed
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
			Log.d(LOG_TAG, "Mock location set successfully")
			onLocationSet()
		} catch (ignored: IllegalArgumentException) {
			Log.e(
				LOG_TAG, "BASELINE_PROFILE to set location - Latitude: $latitude, Longitude: $longitude, Error: ${ignored.message}"
			)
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
			onLocationSet()
		}
	}
}

fun findViewWithTextInRvIteratively(rv: UiObject2?, targetText: String): UiObject2? {
	if (rv == null) {
		Log.d(LOG_TAG, "RecyclerView is null")
		return null
	}

	val queue = ArrayDeque<UiObject2>()
	queue.add(rv)

	while (queue.isNotEmpty()) {
		val current = queue.removeFirst()

		Log.d(
			LOG_TAG,
			"Visiting: class=${current.className}," + "text=${current.text}, " + "resId=${current.resourceName}," + " " + "desc=${current.contentDescription}"
		)

		if (current.text?.equals(targetText) == true || current.contentDescription?.equals(targetText) == true) {
			Log.d(LOG_TAG, "✔️ Found matching view: text='$targetText'")
			return current
		}

		queue.addAll(current.children)
	}

	Log.d(LOG_TAG, "❌ No view with text='$targetText' found in RecyclerView")
	return null
}

fun findViewWithTextIteratively(viewGroup: UiObject2?, targetText: String = "", targetTextRegex: String = ""): UiObject2? {
	if (viewGroup == null) {
		Log.d(LOG_TAG, "viewGroup is null")
		return null
	}

	val queue = ArrayDeque<UiObject2>()
	queue.add(viewGroup)

	while (queue.isNotEmpty()) {
		val current = queue.removeFirst()

		// Cache all values once per node
		val text = current.safeAccess { it.text }
		val desc = current.safeAccess { it.contentDescription }
		val className = current.safeAccess { it.className }
		val resId = current.safeAccess { it.resourceName }

		Log.d(LOG_TAG, "Visiting: class=$className, text=$text, resId=$resId, desc=$desc")

		// Direct match check
		if (targetText.isNotBlank() && (text == targetText || desc == targetText)) {
			Log.d(LOG_TAG, "✔️ Found matching view: text='$targetText'")
			return current
		}

		// Regex match check
		if (targetTextRegex.isNotBlank() && (text?.matches(targetTextRegex.toRegex()) == true || desc?.matches(targetTextRegex.toRegex()) == true)) {
			Log.d(LOG_TAG, "✔️ Found matching view: textRegex='$targetTextRegex'")
			return current
		}

		// Traverse children safely
		try {
			queue.addAll(current.children)
		} catch (_: StaleObjectException) {
			// Node got detached mid-traversal, just skip it
		}
	}

	Log.d(LOG_TAG, "❌ No view with text='$targetText' found in RecyclerView")
	return null
}

// Safe access extension
inline fun <T> UiObject2.safeAccess(block: (UiObject2) -> T): T? = try {
	block(this)
} catch (e: StaleObjectException) {
	null
}

fun UiObject2?.clickAndPerformActions(
	device: UiDevice,
	scope: MacrobenchmarkScope,
	timeout: Long = WINDOW_UPDATE_TIMEOUT_IN_MILLIS,
	action: (UiObject2) -> Unit
) {
	this ?: return
	click()
	with(device) {
		waitForWindowUpdate(scope.packageName, timeout)
		action(this@clickAndPerformActions)
		pressBack()
		waitForIdle()
	}
}

fun MacrobenchmarkScope.findByTextAndReturnObject(text: String, timeoutInSeconds: Long = 20): UiObject2? = device.wait(
	Until.findObject(
		By.text(text)
	),
	TimeUnit.SECONDS.toMillis(timeoutInSeconds)
)

fun logViewHierarchy() {
	val rootObjects = UiDevice
		.getInstance(InstrumentationRegistry.getInstrumentation())
		.findObjects(By.pkg(UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).currentPackageName))

	if (rootObjects.isEmpty()) {
		Log.e(LOG_TAG, "No UI elements found on screen")
		return
	}

	Log.d(LOG_TAG, "Dumping UI hierarchy:")
	rootObjects.forEach { root ->
		logNodeIterative(root)
	}
}

fun logNodeIterative(root: UiObject2) {
	data class NodeWithDepth(val node: UiObject2, val depth: Int)

	val stack = ArrayDeque<NodeWithDepth>()
	stack.add(NodeWithDepth(root, 0))

	while (stack.isNotEmpty()) {
		val (node, depth) = stack.removeLast() // acts like DFS

		val indent = "  ".repeat(depth)
		val desc = buildString {
			append("${node.className}")
			node.resourceName?.let { append(" [resourceId=$it]") }
			node.text?.let { append(" [text=$it]") }
			node.contentDescription?.let { append(" [desc=$it]") }
			if (!node.visibleBounds.isEmpty) append(" [bounds=${node.safeAccess { it.visibleBounds }}]")
		}
		Log.d(LOG_TAG, "$indent↳ $desc")

		// Push children in reverse order so they print in the same order as recursive version
		val children = node.children
		for (i in children.size - 1 downTo 0) {
			stack.add(NodeWithDepth(children[i], depth + 1))
		}
	}
}
