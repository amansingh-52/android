package com.grofers.customerapp.utils.appupdateutil

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.grofers.customerapp.BuildConfig
import javax.inject.Inject

open class InAppUpdateHandler @Inject constructor(var applicationContext: Context) :
    AppUpdateInterface {
    companion object {
        const val IN_APP_UPDATE_REQUEST_CODE = 352
        const val LIT_APP_UPDATE_REDIRECTION_URL =
            "grofers://web-browser?url=https://blinkit.com/paan-corner"
    }

    private val inAppUpdateBaseUtil: AppUpdateInterface by lazy {
        when (BuildConfig.FLAVOR) {
            HostAppFlavor.LIT.flavor -> NonPlayStoreInAppUpdate(redirectionUrl = LIT_APP_UPDATE_REDIRECTION_URL)
            else -> InAppUpdateUtils(applicationContext)
        }
    }

    override fun init(lifecycle: Lifecycle, activity: FragmentActivity) {
        inAppUpdateBaseUtil.init(lifecycle, activity)
    }

    override fun checkForUpdate(
        isForceUpdate: Boolean,
        allowMultipleChecks: Boolean,
        entrySource: String?,
        isUpdateAvailable: (() -> Unit)?
    ) {
        inAppUpdateBaseUtil.checkForUpdate(isForceUpdate, allowMultipleChecks, entrySource, isUpdateAvailable)
    }

    override fun handleActivityResult(resultCode: Int) {
        inAppUpdateBaseUtil.handleActivityResult(resultCode)
    }
}