package com.grofers.customerapp.base

import android.R
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.ParseException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import androidx.annotation.CallSuper
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.google.android.gms.appindexing.AppIndex
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationServices
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.base.interfaces.PermissionListener
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.zomato.commons.helpers.KeyboardVisibilityListener
import com.zomato.commons.logging.ZLogger

/**
 * Created by Amandeep Anguralla on 3/12/15.
 */
abstract class BaseActivity<VB: ViewBinding> : ViewBindingActivity<VB>(), ChangeFragment, PermissionListener,
    GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {
    private var DEFAULT_REFRESH_TIME = 15 * 60

    private var onGlobalLayoutListener: OnGlobalLayoutListener? = null
    /**
     * Function to check that if Activity has already called on stop or not
     *
     * @return true if activity is stopped
     */
    /**
     * Sets activity stopped.
     *
     * @param isActivityStopped the is activity stopped
     */
    var notShownYet: Boolean = true

    var isActivityStopped = false
        protected set
    private var activityDestroyed = false
    var isInstanceStateRestored = false
        private set
    private var screenEntrySource: String? = null
    protected var fromNotification = false
    protected var isBackToBeHandledByParent = true
    protected var isExitAnimation = true
    protected var userClickedToDismiss = false
    protected var fragmentContainerID = 0
    protected var mGoogleApiClient: GoogleApiClient? = null
    protected var uriBuilder: Uri.Builder? = null
    protected var mTitle: String? = null
    protected var mDescription: String? = null
    private var lastRefreshTimestamp: Long = 0
    protected var interfaceMap: MutableMap<String, Any>? = null
    private var uniqueId: String? = null
    private val cartProductAnimationView: ImageView? = null
    private val cartIconToolbar: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        var savedState = savedInstanceState
        setupCallbacks()
        super.onCreate(savedInstanceState)
        initializeIndexingParams()
        if (savedState == null) savedState = intent.extras else {
            lastRefreshTimestamp =
                savedState.getLong(CommonLib.BundleConstants.LAST_REFRESH_TIMESTAMP, 0)
        }
        populateAttrsFromBundle(savedState)
        isInstanceStateRestored = true
        copyCouponCode()
    }

    protected fun setupCallbacks() {
        initializeInterfaceMapIfRequired()
    }

    private fun initializeInterfaceMapIfRequired() {
        if (interfaceMap == null) {
            interfaceMap = HashMap()
        }
    }

    protected fun addInterfaceToMap(callbackKey: String, interfaceObject: Any?) {
        initializeInterfaceMapIfRequired()
        if (interfaceObject != null) {
            interfaceMap!![callbackKey] = interfaceObject
        }
    }

    private fun copyCouponCode() {
        val coupon = intent.getStringExtra(CommonLib.BundleConstants.COUPON_CODE)
        if (!TextUtils.isEmpty(coupon)) {
            intent.removeExtra(CommonLib.BundleConstants.COUPON_CODE)
        }
    }

    private fun populateAttrsFromBundle(savedInstanceState: Bundle?) {
        if (savedInstanceState != null) {
            // source
            if (savedInstanceState.containsKey(CommonLib.BundleConstants.DEEPLINK)) {
                val deeplink = savedInstanceState.getString(CommonLib.BundleConstants.DEEPLINK)
                if (deeplink != null) {
                    val parsedDeeplink = Uri.parse(deeplink)
                    screenEntrySource =
                        parsedDeeplink.getQueryParameter(CommonLib.BundleConstants.ENTRY_SOURCE)
                }
            } else if (savedInstanceState.containsKey(CommonLib.BundleConstants.ENTRY_SOURCE)) {
                screenEntrySource =
                    savedInstanceState.getString(CommonLib.BundleConstants.ENTRY_SOURCE)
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

    override fun onResume() {
        super.onResume()
        userClickedToDismiss = false
        if (toRefresh()) {
            if (lastRefreshTimestamp == 0L) lastRefreshTimestamp =
                System.currentTimeMillis() else if (lastRefreshTimestamp + refreshTime < System.currentTimeMillis()) {
                lastRefreshTimestamp = System.currentTimeMillis()
                refreshPage()
            }
        }
    }

    open fun getContainerIdForAeroBar(): Int {
        return R.id.content
    }


    open fun removeGlobalLayoutListener() {
        if (onGlobalLayoutListener != null) {
            val decorView = window.decorView
            if (decorView != null) {
                decorView.viewTreeObserver.removeOnGlobalLayoutListener(onGlobalLayoutListener)
            }
            onGlobalLayoutListener = null
        }
    }

    open fun setKeyboardListener(keyboardListener: KeyboardVisibilityListener?) {
        if (keyboardListener == null) {
            removeGlobalLayoutListener()
            return
        }
        val decorView = window.decorView ?: return
        onGlobalLayoutListener = OnGlobalLayoutListener {
            val r = Rect()
            //r will be populated with the coordinates of your view that area still visible.
            decorView.getWindowVisibleDisplayFrame(r)

            //get screen height and calculate the difference with the useable area from the r
            val height = decorView.context.resources.displayMetrics.heightPixels
            val diff = height - r.height()

            //if it could be a ke1yboard add the padding to the view
            ZLogger.log("test_key", "diff = $diff")
            if (diff > 0.15 * height) {
                // if the use-able screen height differs from the total screen height we assume that it shows a keyboard
                keyboardListener.onKeyboardShown()
            } else {
                keyboardListener.onKeyboardHidden()
            }
        }
        decorView.viewTreeObserver.addOnGlobalLayoutListener(onGlobalLayoutListener)
    }

    /**
     * Override this method if custom refresh time is required. Default is DEFAULT_REFRESH_TIME seconds ( [.DEFAULT_REFRESH_TIME] )
     *
     * @return the refresh time in milliseconds
     */
    protected val refreshTime: Long
        protected get() = (DEFAULT_REFRESH_TIME * 1000).toLong()

    /**
     * This method is called if page is resumed after expiration of refresh time
     * Override this to have custom implementation of page refresh
     */
    protected fun refreshPage() {
        finish()
        overridePendingTransition(0, 0)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }

    fun setRefreshTime(time: Int) {
        DEFAULT_REFRESH_TIME = time
    }

    /**
     * Override this method to return true if you want to refresh the page
     *
     * @return whether to refresh this page or not on expiration of refresh time
     */
    protected fun toRefresh(): Boolean {
        return false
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
        outState.putLong(CommonLib.BundleConstants.LAST_REFRESH_TIMESTAMP, lastRefreshTimestamp)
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

    fun showAToast(toastMessage: String?) {
//        grofersToast.showToastMessage(toastMessage);
    }

    fun showAToast(toastMessage: String?, gravity: Int, xoffset: Int, yoffset: Int) {
//        grofersToast.showToastMessage(toastMessage, gravity, xoffset, yoffset);
    }

    fun showDialog(dialogFragment: DialogFragment, tag: String?) {
        if (!isActivityDestroyed() && !isFinishing && isInstanceStateRestored && !dialogFragment.isAdded) dialogFragment.show(
            supportFragmentManager, tag
        )
    }

    val currentFragment: Fragment?
        get() {
            val backStackCount = supportFragmentManager.backStackEntryCount
            if (backStackCount > 0) {
                val fragmentTag =
                    supportFragmentManager.getBackStackEntryAt(backStackCount - 1).name
                return supportFragmentManager.findFragmentByTag(fragmentTag)
            }
            return null
        }

    protected fun initializeIndexingParams() {
        mGoogleApiClient = GoogleApiClient.Builder(this.applicationContext)
            .addApi(AppIndex.API)
            .addApi(LocationServices.API)
            .build()
        mTitle = "Online Grocery"
        mDescription = "Hyperlocal e-commerce"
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
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val hasAskedBefore: MutableMap<Int, Boolean> = PermissionUtils.getHasAskedBeforeMap()
        when (requestCode) {
            PermissionUtils.REQUEST_CAMERA, PermissionUtils.REQUEST_STORAGE, PermissionUtils.REQUEST_LOCATION, PermissionUtils.REQUEST_EMAIL, PermissionUtils.REQUEST_CONTACT -> {
                hasAskedBefore[requestCode] = true
                 PreferencesManager.putObject(CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore);
                if (verifyPermissions(grantResults)) {
                    permissionGranted(requestCode)
                } else {
                    if (PermissionUtils.hasAskedBefore(requestCode) && !PermissionUtils.shouldShowRPR(
                            permissions,
                            this@BaseActivity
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
                PreferencesManager.putObject(CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore)
                if (verifyPermissions(grantResults)) {
                    permissionGranted(requestCode)
                } else {
                    for (code in permsCodes) {
                        if (PermissionUtils.hasAskedBefore(code) && !PermissionUtils.shouldShowRPR(
                                permissions,
                                this@BaseActivity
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

    fun launchSystemSettings(context: Context) {
        val parentActivity: BaseActivity<*> = context as BaseActivity<*>
        val dialogBox: CustomDialogBox = parentActivity.supportFragmentManager
            .findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as CustomDialogBox
        dialogBox.dismiss()
        val intent = Intent()
        intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        val uri = Uri.fromParts(
            "package",
            context.packageName,
            null
        )
        intent.data = uri
        parentActivity.startActivityForResult(
            intent,
            LOCATION_SETTINGS
        )
    }

    @CallSuper
    override fun permissionGranted(requestCode: Int) {
    }

    override fun permissionDenied(requestCode: Int) {}
    override fun permissionDeniedNeverAskAgain(requestCode: Int) {}
    override fun onConnected(bundle: Bundle?) {}
    override fun onConnectionSuspended(i: Int) {}
    override fun onConnectionFailed(connectionResult: ConnectionResult) {}

    companion object {
        const val FROM_DEEPLINK = "fromDeepLink"
        const val ID_DEEPLINK_NOT_VALID = 199
        const val LOCATION_SETTINGS = 111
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