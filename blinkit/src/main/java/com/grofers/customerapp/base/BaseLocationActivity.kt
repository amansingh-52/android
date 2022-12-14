package com.grofers.customerapp.base

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.viewbinding.ViewBinding
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.grofers.blinkitanalytics.PermissionAnalytics
import com.grofers.blinkitanalytics.PermissionStatus
import com.grofers.blinkitanalytics.PermissionType
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.location.DeviceLocation
import com.grofers.customerapp.common.location.models.LocationConfigs
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.common.views.CustomDialogBox
import com.grofers.customerapp.common.views.clickhandler.NoticeDialogListener
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.Utils
import javax.inject.Inject

/**
 * Created by Vishu on 14/02/22.
 */

abstract class BaseLocationActivity<VB : ViewBinding>: BaseActivity<VB>(), NoticeDialogListener {

    enum class LocationPermissionState {
        RESET,
        GRANTED,
        DENIED
    }

    private enum class LocationPermissionPopupType {
        SYSTEM,
        CUSTOM
    }

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private var locationPermissionState: LocationPermissionState = LocationPermissionState.RESET
    private var deviceLocationResultCallback: DeviceLocationResultCallback? = null
    private var locationUpdateType: LocationUpdateType = LocationUpdateType.ONE_SHOT
    private var locationConfigs: LocationConfigs? = null
    private var lastShowRprStatus: Boolean = false

    override fun onStart() {
        if (mGoogleApiClient != null) {
            mGoogleApiClient?.connect()
        }
        super.onStart()
    }

    override fun onStop() {
        if (mGoogleApiClient != null && mGoogleApiClient?.isConnected == true) {
            mGoogleApiClient?.disconnect()
        }
        super.onStop()
    }

    override fun onPostResume() {
        super.onPostResume()
        when (locationPermissionState) {
            LocationPermissionState.GRANTED -> {
                requestLocation()
                locationPermissionState = LocationPermissionState.RESET
            }
            LocationPermissionState.DENIED -> {
                showGrofersToast("Please provide location permission for hassle free delivery")
                locationPermissionState = LocationPermissionState.RESET
            }
            else -> {}
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            LOCATION_SETTINGS -> {
                deviceLocationResultCallback?.hideLoader()
                if (resultCode == RESULT_OK) {
                    requestLocation()
                } else {
                    val currentShowRprStatus = PermissionUtils.shouldShowRPR(
                        PermissionUtils.requestCodeMap[PermissionUtils.REQUEST_LOCATION],
                        this
                    )
                    if (lastShowRprStatus == currentShowRprStatus && this::remoteConfigUtils.isInitialized) {
                        showGrofersToast(remoteConfigUtils.fetchEnableDeviceLocationRequestMessage())
                    } else {
                        lastShowRprStatus = currentShowRprStatus
                        this.deviceLocationResultCallback?.let {
                            detectLocation(
                                it,
                                this.locationUpdateType,
                                this.locationConfigs
                            )
                        }
                    }
                }
            }
        }
    }

    fun detectLocation(
        deviceLocationResultCallback: DeviceLocationResultCallback,
        locationUpdateType: LocationUpdateType,
        locationConfigs: LocationConfigs? = null
    ) {
        this.deviceLocationResultCallback = deviceLocationResultCallback
        this.locationUpdateType = locationUpdateType
        this.locationConfigs = locationConfigs
        if (PermissionUtils.hasPermission(
                PermissionUtils.REQUEST_LOCATION, this)) {
            requestLocation()
        } else {
            val properties = HashMap<String, String?>()
            lastShowRprStatus = PermissionUtils.shouldShowRPR(
                PermissionUtils.requestCodeMap[PermissionUtils.REQUEST_LOCATION],
                this
            )
            if (lastShowRprStatus) {
                properties[EventConstants.Key.POPUP_TYPE] = LocationPermissionPopupType.CUSTOM.name
                showLaunchSystemSettingDialog()
            } else {
                properties[EventConstants.Key.POPUP_TYPE] = LocationPermissionPopupType.SYSTEM.name
                PermissionUtils.requestPermissions(
                    intArrayOf(PermissionUtils.REQUEST_LOCATION),
                    this,
                    PermissionUtils.REQUEST_LOCATION
                )
            }
            PermissionAnalytics.appPermissionShown(PermissionType.LOCATION, properties)
        }
    }

    override fun permissionGranted(requestCode: Int) {
        super.permissionGranted(requestCode)
        when (requestCode) {
            PermissionUtils.REQUEST_LOCATION -> {
                PermissionAnalytics.appPermissionClicked(PermissionType.LOCATION, PermissionStatus.GRANTED)
                locationPermissionState = LocationPermissionState.GRANTED
            }
        }
    }

    override fun permissionDenied(requestCode: Int) {
        when (requestCode) {
            PermissionUtils.REQUEST_LOCATION -> {
                PermissionAnalytics.appPermissionClicked(PermissionType.LOCATION, PermissionStatus.REFUSED)
                locationPermissionState = LocationPermissionState.DENIED
            }
        }
    }

    override fun permissionDeniedNeverAskAgain(requestCode: Int) {
        when (requestCode) {
            PermissionUtils.REQUEST_LOCATION -> {
                PermissionAnalytics.appPermissionClicked(PermissionType.LOCATION, PermissionStatus.REFUSED)
                locationPermissionState = LocationPermissionState.DENIED
            }
        }
    }

    private fun showLaunchSystemSettingDialog() {
        AddressUtils.openLaunchLocationSettingsDialog(this,this)
    }

    private fun requestLocation() {
        deviceLocationResultCallback?.showLoader()
        DeviceLocation.fetchDeviceLocation(
            this,
            deviceLocationResultCallback,
            locationUpdateType,
            locationConfigs,
            isSkipCachedLocationUsage()
        )
    }

    protected open fun isSkipCachedLocationUsage() = true

    fun setDeviceLocationResultCallback(deviceLocationResultCallback: DeviceLocationResultCallback) {
        this.deviceLocationResultCallback = deviceLocationResultCallback
        DeviceLocation.locationResultCallback = deviceLocationResultCallback

    }

    override fun onDialogPositiveClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
        if (id == CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN) {
            Utils.launchSystemSettingsDialog(this,LOCATION_SETTINGS)
        }
    }

    override fun onDialogNegativeClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {
        val settingsDialog =
            supportFragmentManager.findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS) as? CustomDialogBox
        settingsDialog?.dismiss()
    }

    override fun onDialogNeutralClick(dialog: DialogFragment, bundle: Bundle?, id: Int) {}
    override fun onDialogDismiss(dialog: DialogFragment, bundle: Bundle?, id: Int) {}

    companion object {
        const val LOCATION_SETTINGS = 111
    }
}