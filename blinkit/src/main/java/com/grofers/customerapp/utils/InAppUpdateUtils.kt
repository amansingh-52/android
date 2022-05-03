package com.grofers.customerapp.utils

import android.app.Activity.RESULT_CANCELED
import android.app.Activity.RESULT_OK
import android.content.IntentSender
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.google.android.material.snackbar.Snackbar
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult.RESULT_IN_APP_UPDATE_FAILED
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.GrofersToast
import com.grofers.customerapp.core.logger.Log
import dagger.hilt.android.AndroidEntryPoint
//import com.grofers.customerapp.analyticsv2.AnalyticsManager
//import com.grofers.customerapp.analyticsv2.events.core.TrackPayload
//import com.grofers.customerapp.analyticsv2.events.models.EventConstants

import java.lang.ref.WeakReference
import javax.inject.Inject

@AndroidEntryPoint
class InAppUpdateUtils {
    companion object {
        const val IN_APP_UPDATE_REQUEST_CODE = 352
    }

    @Inject
    lateinit var applicationContext: BlinkitApplication

    @Inject
    lateinit var grofersToast: GrofersToast

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private val LOG_TAG = InAppUpdateUtils::class.java.simpleName
    private var isImmediateUpdate = false
    private var isChecked = false
    private var appUpdateManager: AppUpdateManager
    private lateinit var activityContext: WeakReference<FragmentActivity>
    private var installStateUpdatedListener: InstallStateUpdatedListener? = null

    init {
        appUpdateManager = AppUpdateManagerFactory.create(applicationContext)
    }

    fun init(lifecycle: Lifecycle, activity: FragmentActivity) {
        activityContext = WeakReference(activity)
        lifecycle.addObserver(object : LifecycleObserver {

            @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
            fun resume() {
                appUpdateManager
                        .appUpdateInfo
                        .addOnCompleteListener {
                            Log.d(LOG_TAG, "On inAppUpdate Completed")
                        }
                        .addOnFailureListener {
                            Log.d(LOG_TAG, "On inAppUpdate Failed")
                        }
                        .addOnSuccessListener { appUpdateInfo ->
                            Log.d(LOG_TAG, "On inAppUpdate Succeed")
                            handleAppUpdateDownload(appUpdateInfo)
                        }
            }

            @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            fun onDestroy() {
                lifecycle.removeObserver(this)
            }

        })
    }

    private fun startUpdateFlow(@AppUpdateType type: Int, info: AppUpdateInfo) {
        try {
            activityContext.get()?.let {
                appUpdateManager.startUpdateFlowForResult(
                        info,
                        type,
                        it,
                        IN_APP_UPDATE_REQUEST_CODE)
            }
        } catch (ignore: IntentSender.SendIntentException) {
            Log.d(LOG_TAG, "Starting app updates failed : ${ignore.message}")
        }
    }


    private fun handleAppUpdateDownload(appUpdateInfo: AppUpdateInfo) {
        if (isImmediateUpdate && appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
            // If an in-app update is already running, resume the update.
            startUpdateFlow(AppUpdateType.IMMEDIATE, appUpdateInfo)
        } else {
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                appUpdateManager.completeUpdate()
            }
        }
    }

    private fun checkForUpdates() {
        checkForUpdates(isImmediateUpdate)
    }

    fun checkForUpdates(isImmediateUpdate: Boolean) {
        this.isImmediateUpdate = isImmediateUpdate
        // Create a listener to track request state updates.
        installStateUpdatedListener = InstallStateUpdatedListener { installState ->
            if (installState.installStatus() == InstallStatus.DOWNLOADED)
                popupSnackbarForCompleteUpdate()
        }

        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        val updateType: Int = if (isImmediateUpdate) {
            AppUpdateType.IMMEDIATE
        } else {
            AppUpdateType.FLEXIBLE
        }

        Log.d(LOG_TAG, "Checking for in app updates : $updateType")

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                if (updateType == AppUpdateType.IMMEDIATE || !isChecked && updateType == AppUpdateType.FLEXIBLE) {
                    isChecked = true
                    installStateUpdatedListener?.let { appUpdateManager.registerListener(it) }
                    startUpdateFlow(updateType, appUpdateInfo)
                }
            }
        }
    }

    /* Displays the snackbar notification and call to action. */
    fun popupSnackbarForCompleteUpdate() {
        activityContext.get()?.let {
            Snackbar.make(
                    it.findViewById(android.R.id.content),
                    applicationContext.getString(R.string.inapp_update_download),
                    Snackbar.LENGTH_INDEFINITE
            ).apply {
                setAction("RESTART") { appUpdateManager.completeUpdate() }
                setActionTextColor(view.context.resources.getColor(R.color.grofers_green))
                show()
            }
        }
    }

    fun handleActivityResult(resultCode: Int) {
        when (resultCode) {
            RESULT_OK -> {
                Log.d(LOG_TAG, "In app update accepted!", CommonLib.Priority.HIGH)
//                AnalyticsManager.track(TrackPayload(EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK, getTrackPayload(EventConstants.Value.DialogClickSource.POSITIVE_BUTTON).toMutableMap()))
            }
            RESULT_IN_APP_UPDATE_FAILED -> {
                Log.d(LOG_TAG, "In app update flow failed!", CommonLib.Priority.HIGH)
//                AnalyticsManager.track(TrackPayload(EventConstants.Name.IN_APP_UPDATE_FAILED))
                checkForUpdates()
            }
            RESULT_CANCELED -> {
                Log.d(LOG_TAG, "In app update cancelled!", CommonLib.Priority.HIGH)
                grofersToast.showToastMessage(remoteConfigUtils.message)
//                AnalyticsManager.track(TrackPayload(EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK, getTrackPayload(EventConstants.Value.DialogClickSource.NEGATIVE_BUTTON).toMutableMap()))
                checkForUpdates()
            }
        }
    }

//    fun getTrackPayload(clickSource: String): Map<String, String> {
//        val map = HashMap<String, String>()
//        map[EventConstants.Key.CLICK_SOURCE] = clickSource
//        return map
//    }

}