package  com.grofers.customerapp.ui.screens.support.utils

import android.content.Context
import android.content.SharedPreferences
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.CITY_ID
import com.grofers.customerapp.common.deviceInfo.DeviceInfo.PREF_KEY_JUMBO_ADV_ID
import com.grofers.customerapp.utils.NetworkUtils
import com.library.zomato.jumbo2.JumboAppCommunicator
import com.library.zomato.jumbo2.tables.JumboLocationInfo
import com.zomato.commons.helpers.BasePreferencesManager

class JumboAppCommunicatorImpl(private val context: Context): JumboAppCommunicator {

	override fun getApplicationContext(): Context {
		return context
	}

	override fun getAppVersion(): String {
		return BuildConfig.VERSION_NAME
	}

	override fun getAppType(): String {
		return HeaderValues.CLIENT_ID
	}

	override fun getDeviceId() = PreferencesManager.get(PREF_KEY_JUMBO_ADV_ID, "")

	override fun getUserId(): String {
		return PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, -1).toString()
	}

	override fun getVersionString(): String {
		return BuildConfig.VERSION_NAME
	}

	override fun getCityId(): Int {
		return PreferencesManager.getLong(CITY_ID, 0).toInt()
	}

	override fun getExtraHeaders(): HashMap<String, String> {
		return hashMapOf<String, String>().apply {
			NetworkUtils.getIpAddress()?.let {
				Pair(Constants.IP_ADDRESS, it)
			}
		}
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

	override fun shouldDisableSSLPinningMetrics(): Boolean = true

	override fun getUserDefinedLocation(): JumboLocationInfo = JumboLocationInfo(
		AddressAndLocationHelper.getSelectedAppLocation().latitude,
		AddressAndLocationHelper.getSelectedAppLocation().longitude,
		AddressAndLocationHelper.currentDeviceLocation?.latitude,
		AddressAndLocationHelper.currentDeviceLocation?.longitude
	)

	override fun shouldSendLocationMetadataHeader(): Boolean = true
}
