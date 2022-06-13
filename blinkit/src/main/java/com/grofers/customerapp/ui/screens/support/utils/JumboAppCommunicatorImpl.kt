package  com.grofers.customerapp.ui.screens.support.utils

import android.content.Context
import android.content.SharedPreferences
import com.blinkit.blinkitCommonsKit.base.preferences.Constants.DeviceInfoConstants.ADV_ID
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.CITY_ID
import com.grofers.customerapp.common.CommonLib.EMPTY_STRING
import com.blinkit.blinkitCommonsKit.base.preferences.Constants.DeviceInfoConstants.ADV_ID
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CHAT_USER_ID
import com.grofers.customerapp.utils.NetworkUtils
import com.library.zomato.jumbo2.JumboAppCommunicator
import com.zomato.commons.helpers.BasePreferencesManager
import java.util.*

class JumboAppCommunicatorImpl(private val context: Context): JumboAppCommunicator {
    override fun getApplicationContext(): Context {
        return context
    }

    override fun getAppVersion(): String {
        return BuildConfig.VERSION_NAME
    }

    override fun getAppType(): String {
        return BuildConfig.BUILD_TYPE
    }

    override fun getDeviceId(): String {
        return PreferencesManager.get(ADV_ID, UUID.randomUUID().toString())
    }

    override fun getUserId(): String {
        return PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, -1).toString()
    }

    override fun getVersionString(): String {
        return BuildConfig.VERSION_NAME
    }

    override fun getCityId(): Int {
        return PreferencesManager.getLong(CITY_ID, 0).toInt()
    }

    override fun getExtraHeaders(): HashMap<String?, String?> {
        return hashMapOf(
            Pair(Constants.IP_ADDRESS, NetworkUtils.getIpAddress())
        )
    }

    override fun getOldSharedPreferences(): SharedPreferences? {
        return BasePreferencesManager.getPrefs()
    }

    override fun logAndPrintException(throwable: Throwable?) {}

    override fun log(s: String?, s1: String?) {}

    override fun isLogEnabled(): Boolean {
        return BuildConfig.DEBUG
    }

    override fun getSource(): String {
        return Constants.JUMBO_SOURCE
    }

    override fun getMarketType(): String {
        return Constants.JUMBO_MARKET_TYPE
    }

    override fun getNetworkType(): String {
        return NetworkUtils.getNetworkType(context)
    }

    override fun getJumboUrl(): String {
        return Constants.JUMBO_URL
    }
}