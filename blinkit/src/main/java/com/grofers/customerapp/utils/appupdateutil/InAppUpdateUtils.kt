package com.grofers.customerapp.utils.appupdateutil

import android.app.Activity.RESULT_CANCELED
import android.app.Activity.RESULT_OK
import android.content.Context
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
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.GrofersToast
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.helpers.ResourceUtils
import timber.log.Timber
import java.lang.ref.WeakReference
import javax.inject.Inject

class InAppUpdateUtils @Inject constructor(var applicationContext: Context) :
    AppUpdateInterface {

    private val IN_APP_UPDATE = "in app update"

    @Inject
    lateinit var grofersToast: GrofersToast

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private var isImmediateUpdate = false
    private var isChecked = false
    private var appUpdateManager: AppUpdateManager =
        AppUpdateManagerFactory.create(applicationContext)
    private lateinit var activityContext: WeakReference<FragmentActivity>
    private var installStateUpdatedListener: InstallStateUpdatedListener? = null

    override fun init(lifecycle: Lifecycle, activity: FragmentActivity) {
        activityContext = WeakReference(activity)
        lifecycle.addObserver(object : LifecycleObserver {

            @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
            fun resume() {
                appUpdateManager
                    .appUpdateInfo
                    .addOnCompleteListener {
                        Timber.i("On inAppUpdate Completed")
                    }
                    .addOnFailureListener {
                        Timber.i("On inAppUpdate Failed")
                    }
                    .addOnSuccessListener { appUpdateInfo ->
                        Timber.i("On inAppUpdate Succeed")
                        handleAppUpdateDownload(appUpdateInfo)
                    }
            }

            @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            fun onDestroy() {
                lifecycle.removeObserver(this)
            }

        })
    }

    private fun startUpdateFlow(@AppUpdateType type: Int, info: AppUpdateInfo, entrySource: String?) {
        try {
            activityContext.get()?.let {
                if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    ImpressionAnalytics.shown(
                        hashMapOf(
                            Pair(
                                Constants.EVENT_NAME,
                                EventConstants.Name.IN_APP_UPDATE_DIALOG_SHOWN
                            ),
                            Pair(
                                Constants.EVENT_SOURCE_IDENTIFIER,
                                entrySource ?: IN_APP_UPDATE
                            )
                        )
                    )
                }
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    type,
                    it,
                    InAppUpdateHandler.IN_APP_UPDATE_REQUEST_CODE)
            }
        } catch (ignore: IntentSender.SendIntentException) {
            Timber.i("Starting app updates failed : ${ignore.message}")
        }
    }


    private fun handleAppUpdateDownload(appUpdateInfo: AppUpdateInfo) {
        if (isImmediateUpdate && appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
            // If an in-app update is already running, resume the update.
            startUpdateFlow(AppUpdateType.IMMEDIATE, appUpdateInfo, null)
        } else {
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                appUpdateManager.completeUpdate()
            }
        }
    }

    override fun checkForUpdate(
        isForceUpdate: Boolean,
        allowMultipleChecks: Boolean,
        entrySource: String?,
        isUpdateAvailable: (() -> Unit)?
    ) {
        this.isImmediateUpdate = isForceUpdate
        // Create a listener to track request state updates.
        installStateUpdatedListener = InstallStateUpdatedListener { installState ->
            if (installState.installStatus() == InstallStatus.DOWNLOADED)
                popupSnackbarForCompleteUpdate()
        }

        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        val updateType: Int = if (isForceUpdate) {
            AppUpdateType.IMMEDIATE
        } else {
            AppUpdateType.FLEXIBLE
        }

        Timber.i("Checking for in app updates : $updateType")

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                isUpdateAvailable?.invoke()
                if (updateType == AppUpdateType.IMMEDIATE || (!isChecked || allowMultipleChecks) && updateType == AppUpdateType.FLEXIBLE) {
                    isChecked = true
                    installStateUpdatedListener?.let { appUpdateManager.registerListener(it) }
                    startUpdateFlow(updateType, appUpdateInfo, entrySource)
                }
            }
        }
    }

    /* Displays the snackbar notification and call to action. */
    private fun popupSnackbarForCompleteUpdate() {
        activityContext.get()?.let {
            Snackbar.make(
                it.findViewById(android.R.id.content),
                applicationContext.getString(R.string.inapp_update_download),
                Snackbar.LENGTH_INDEFINITE
            ).apply {
                setAction("RESTART") { appUpdateManager.completeUpdate() }
                setActionTextColor(ResourceUtils.getColor(R.color.grofers_green))
                show()
            }
        }
    }

    override fun handleActivityResult(resultCode: Int) {
        when (resultCode) {
            RESULT_OK -> {
                Timber.i("In app update accepted!")
                InteractionAnalytics.trackAction(hashMapOf(Pair(Constants.EVENT_NAME,
                    EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK),
                    Pair(EventConstants.Key.CLICK_SOURCE,
                        EventConstants.Value.DialogClickSource.POSITIVE_BUTTON)))
            }
            RESULT_IN_APP_UPDATE_FAILED -> {
                Timber.i("In app update flow failed!")
                InteractionAnalytics.trackAction(hashMapOf(Pair(Constants.EVENT_NAME,
                    EventConstants.Name.IN_APP_UPDATE_FAILED)))
                checkForUpdate(isImmediateUpdate)
            }
            RESULT_CANCELED -> {
                Timber.i("In app update cancelled!")
                ConfigCall.getAppPrimaryConfigData?.inAppUpdateMessage?.let {
                    grofersToast.showToastMessage(it)
                }
                InteractionAnalytics.trackAction(hashMapOf(Pair(Constants.EVENT_NAME,
                    EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK),
                    Pair(EventConstants.Key.CLICK_SOURCE,
                        EventConstants.Value.DialogClickSource.NEGATIVE_BUTTON)))
                checkForUpdate(isImmediateUpdate)
            }
        }
    }
}