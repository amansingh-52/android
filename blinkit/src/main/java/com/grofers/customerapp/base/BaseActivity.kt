package com.grofers.customerapp.base

import android.content.pm.PackageManager
import android.net.ParseException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.CallSuper
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.R
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.base.interfaces.PermissionListener
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.base.ViewBindingActivity

abstract class BaseActivity<VB: ViewBinding>: ViewBindingActivity<VB>(), ChangeFragment, PermissionListener {

	/**
	 * Function to check that if Activity has already called on stop or not
	 *
	 * @return true if activity is stopped
	 */
	var notShownYet: Boolean = true

	open fun getContainerIdForAeroBar(): Int = R.id.content

	override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
		if (supportFragmentManager.isStateSaved) return
		when (fragmentId) {
			ID_DEEPLINK_NOT_VALID -> {
			}
			else -> {
			}
		}
	}

	val currentFragment: Fragment?
		get() {
			val backStackCount = supportFragmentManager.backStackEntryCount
			if (backStackCount > 0) {
				val fragmentTag = supportFragmentManager.getBackStackEntryAt(backStackCount - 1).name
				return supportFragmentManager.findFragmentByTag(fragmentTag)
			}
			return null
		}

	override fun getReferrer(): Uri? {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
			return super.getReferrer()
		}
		val intent = this.intent
		val referrer = intent.extras!!["android.intent.extra.REFERRER"] as Uri?
		if (referrer != null) {
			return referrer
		}
		val referrer_name = intent.getStringExtra("android.intent.extra.REFERRER_NAME")
		if (referrer_name != null) {
			try {
				return Uri.parse(referrer_name)
			} catch (e: ParseException) {
			}
		}
		return null
	}

	//Dangerous Permissions
	/* calendar, camera, contacts, location, microphone, phone, sensors, sms, storage
	 */
	override fun onRequestPermissionsResult(
		requestCode: Int, permissions: Array<String>, grantResults: IntArray
	) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults)
		val hasAskedBefore: MutableMap<Int, Boolean> = PermissionUtils.getHasAskedBeforeMap()
		when (requestCode) {
			PermissionUtils.REQUEST_CAMERA, PermissionUtils.REQUEST_STORAGE, PermissionUtils.REQUEST_LOCATION, PermissionUtils.REQUEST_EMAIL, PermissionUtils.REQUEST_CONTACT -> {
				hasAskedBefore[requestCode] = true
				PreferencesManager.putObject(
					CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore
				)
				if (verifyPermissions(grantResults)) {
					permissionGranted(requestCode)
				} else {
					if (PermissionUtils.shouldShowRPR(
							permissions, this@BaseActivity
						)
					) {
						permissionDeniedNeverAskAgain(requestCode)
					} else {
						permissionDenied(requestCode)
					}
				}
			}
			PermissionUtils.REQUEST_CAM_STORAGE -> {
				val permsCodes = IntArray(2)
				permsCodes[0] = PermissionUtils.REQUEST_STORAGE
				permsCodes[1] = PermissionUtils.REQUEST_CAMERA
				for (code in permsCodes) hasAskedBefore[code] = true
				PreferencesManager.putObject(
					CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore
				)
				if (verifyPermissions(grantResults)) {
					permissionGranted(requestCode)
				} else {
					for (code in permsCodes) {
						if (PermissionUtils.shouldShowRPR(
								permissions, this@BaseActivity
							)
						) {
							permissionDeniedNeverAskAgain(requestCode)
							break
						}
					}
					permissionDenied(requestCode)
				}
			}
			else -> {
			}
		}
	}

	@CallSuper
	override fun permissionGranted(requestCode: Int) {
	}

	override fun permissionDenied(requestCode: Int) {}
	override fun permissionDeniedNeverAskAgain(requestCode: Int) {}

	companion object {

		const val ID_DEEPLINK_NOT_VALID = 199
		fun verifyPermissions(grantResults: IntArray): Boolean {
			if (grantResults.isEmpty()) {
				return false
			}

			// Verify that each required permission has been granted, otherwise return false.
			for (result in grantResults) {
				if (result != PackageManager.PERMISSION_GRANTED) {
					return false
				}
			}
			return true
		}
	}
}
