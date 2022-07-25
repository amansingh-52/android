package com.grofers.customerapp.common.deviceInfo

import android.os.Build
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.library.zomato.jumbo2.tables.JEvent
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.logging.ZCrashLogger
import com.zomato.karma.KarmaSdkBridge
import com.zomato.karma.deviceInfo.KarmaInfoResponse
import retrofit2.Callback

class KarmaSdkBridgeImpl : KarmaSdkBridge {
    override fun getAppDirectory(): String =
        ResourceUtils.getContext().applicationInfo.dataDir + "/files"


    override fun getAppName(): String = ResourceUtils.getString(R.string.app_name)

    override fun getAppPackageName() = BuildConfig.APPLICATION_ID

    override fun getAppVersion() = BuildConfig.VERSION_NAME

    override fun getContext() = ResourceUtils.getContext()

    override fun getKarmaNetworkCallback(): Callback<KarmaInfoResponse>? = null

    override fun getScreenHeightInPixels() =
        ResourceUtils.getContext().resources.displayMetrics.heightPixels

    override fun getScreenWidthInPixels() =
        ResourceUtils.getContext().resources.displayMetrics.widthPixels

    override fun getTenant() = "blinkit"

    override fun getUserId() = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0)

    override fun getUuid() = DeviceInfo.getAdvertisingId()

    override fun logAndPrintException(exception: Exception) {
        ZCrashLogger.logAndPrintException(exception)
    }

    override fun notifyKarmaNetworkCallFailed(message: String) {
        // no op
    }

    override fun notifyKarmaNetworkCallSuccess(body: KarmaInfoResponse?) {
        // no op
    }

    override fun sendErrorStates(name: String, message: String?) {
        JEvent.newBuilder().withEname(name)
            .withVar1(Build.MANUFACTURER)
            .withVar2(Build.DEVICE)
            .withVar2(Build.MODEL)
            .withVar3(message)
            .sendToJumbo()
    }

}