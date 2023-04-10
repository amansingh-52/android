package com.grofers.customerapp.base

import android.R
import android.content.pm.PackageManager
import android.net.ParseException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.CallSuper
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.google.android.gms.appindexing.AppIndex
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationServices
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.base.interfaces.PermissionListener
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.base.ViewBindingActivity

abstract class BaseActivity<VB: ViewBinding>: ViewBindingActivity<VB>(), ChangeFragment, PermissionListener,
	GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {

	/**
	 * Function to check that if Activity has already called on stop or not
	 *
	 * @return true if activity is stopped
	 */
	var notShownYet: Boolean = true

	/**
	 * Sets activity stopped.
	 *
	 * @param isActivityStopped the is activity stopped
	 */
	var isActivityStopped = false
		protected set
	private var activityDestroyed = false
	var isInstanceStateRestored = false
		private set
	private var screenEntrySource: String? = null
	protected var fragmentContainerID = 0
	protected var mGoogleApiClient: GoogleApiClient? = null
	private var uniqueId: String? = null

	override fun onCreate(savedInstanceState: Bundle?) {
		var savedState = savedInstanceState
		super.onCreate(savedInstanceState)
		if (savedState == null) savedState = intent.extras
		populateAttrsFromBundle(savedState)
		isInstanceStateRestored = true
	}

	private fun populateAttrsFromBundle(savedInstanceState: Bundle?) {
		if (savedInstanceState != null) {
			// source
			if (savedInstanceState.containsKey(CommonLib.BundleConstants.DEEPLINK)) {
				val deeplink = savedInstanceState.getString(CommonLib.BundleConstants.DEEPLINK)
				if (deeplink != null) {
					val parsedDeeplink = Uri.parse(deeplink)
					screenEntrySource = parsedDeeplink.getQueryParameter(CommonLib.BundleConstants.ENTRY_SOURCE)
				}
			} else if (savedInstanceState.containsKey(CommonLib.BundleConstants.ENTRY_SOURCE)) {
				screenEntrySource = savedInstanceState.getString(CommonLib.BundleConstants.ENTRY_SOURCE)
			}
			// unique id
			if (savedInstanceState.containsKey(CommonLib.BundleConstants.SCREEN_UUID)) {
				uniqueId = savedInstanceState.getString(CommonLib.BundleConstants.SCREEN_UUID)
			}
		}
	}

	/**
	 * Is activity destroyed.
	 *
	 * @return the boolean
	 */
	fun isActivityDestroyed(): Boolean {
		return isDestroyed
	}

	/**
	 * Sets activity destroyed.
	 *
	 * @param activityDestroyed the activity destroyed
	 */
	protected fun setActivityDestroyed(activityDestroyed: Boolean) {
		this.activityDestroyed = activityDestroyed
	}

	override fun onStart() {
		super.onStart()
		isInstanceStateRestored = true
		activityDestroyed = false
		isActivityStopped = false
	}

	open fun getContainerIdForAeroBar(): Int {
		return R.id.content
	}

	override fun onPostResume() {
		super.onPostResume()
		isInstanceStateRestored = true
	}

	override fun onStop() {
		isActivityStopped = true
		isInstanceStateRestored = false
		super.onStop()
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putString(CommonLib.BundleConstants.SCREEN_UUID, uniqueId)
		outState.putString(CommonLib.BundleConstants.ENTRY_SOURCE, screenEntrySource)
		isInstanceStateRestored = false
	}

	override fun onRestoreInstanceState(savedInstanceState: Bundle) {
		super.onRestoreInstanceState(savedInstanceState)
		isInstanceStateRestored = true
	}

	override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
		if (!isInstanceStateRestored) return
		when (fragmentId) {
			ID_DEEPLINK_NOT_VALID -> {
			}
			else -> {
			}
		}
	}

	fun hideKeyboard(view: View?) {
		Handler().post {
			val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
			if (view != null) imm.hideSoftInputFromWindow(view.windowToken, 0)
		}
	}

	fun showKeyboard(view: View) {
		view.postDelayed({
			view.requestFocus()
			val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
			imm.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN)
		}, 50)
	}

	fun showDialog(dialogFragment: DialogFragment, tag: String?) {
		if (canHandleFragmentTransaction() && !dialogFragment.isAdded) dialogFragment.show(
			supportFragmentManager, tag
		)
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

	protected fun initializeGooogleClient() {
		mGoogleApiClient =
			GoogleApiClient.Builder(this.applicationContext).addApi(AppIndex.API).addApi(LocationServices.API).build()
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
	override fun onConnected(bundle: Bundle?) {}
	override fun onConnectionSuspended(i: Int) {}
	override fun onConnectionFailed(connectionResult: ConnectionResult) {}

	protected fun canHandleFragmentTransaction(): Boolean {
		return !CommonUtils.checkIfActivityIsDestroyed(this) && isInstanceStateRestored
	}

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
