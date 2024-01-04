package com.grofers.customerapp.common

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.work.Constraints
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import com.blinkit.blinkitCommonsKit.models.address.Coordinate
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R

fun FragmentManager.openBottomSheet(
	context: Context?, bottomSheet: BottomSheetDialogFragment, tag: String? = null

) {
	bottomSheet.showSafely(this, tag)
}

fun showGrofersToast(
	message: String?, duration: Int = Toast.LENGTH_SHORT, gravity: Int? = null
) {
	if (message.isNullOrEmpty()) return

	BlinkitApplication.getApplicationContext().let { ctx ->
		GrofersToast(ctx).apply {
			gravity?.let {
				showToastMessage(message, duration, gravity)
			} ?: run {
				showToastMessage(message, duration)
			}
		}
	}
}

fun View.visibleGoneIf(condition: Boolean) {
	when (condition) {
		true -> this.visibility = View.VISIBLE
		else -> this.visibility = View.GONE
	}
}

fun <T> MutableList<T>.addIfNotExists(value: T) {
	if (!contains(value)) {
		add(value)
	}
}

fun Coordinate.toLatLng(): LatLng {
	return LatLng(this.latitude, this.longitude)
}

fun Bundle.toHashMap(): HashMap<String, Any?> {
	val map = hashMapOf<String, Any?>()
	for (key in keySet()) {
		val obj = get(key)
		if (obj is Bundle) {
			map.putAll(obj.toHashMap())
		} else {
			map[key] = get(key) ?: EventConstants.Value.DUMMY_STRING
		}
	}
	return map
}

fun Bundle.toStringMap(): Map<String, String> = this.toHashMap().map { e -> e.key to e.value.toString() }.toMap()

fun builderOneTimeRequest(clazz: Class<out ListenableWorker>): OneTimeWorkRequest {
	return OneTimeWorkRequest.Builder(clazz).setConstraints(requiresInternet()).build()
}

private fun requiresInternet(): Constraints {
	return Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
}

fun String?.isAppFlyersLink(): Boolean {
	if (this == null) return false

	val uri = Uri.parse(this)
	val host = uri.host
	val appsFlyerHostArray = BlinkitApplication.getApplicationContext().resources?.getStringArray(R.array.host_apps_flyer_app_links)
	return appsFlyerHostArray?.contains(host) ?: false
}

fun Long.toHoursFromMillis(): Float {
	return this.toFloat() / (1000 * 60 * 60)
}
