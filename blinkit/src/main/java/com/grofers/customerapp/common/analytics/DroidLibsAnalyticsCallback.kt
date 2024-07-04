package com.grofers.customerapp.common.analytics

import android.content.Context
import com.blinkit.analytics.constants.AppType
import com.blinkit.base.core.analytics.BaseAnalyticsCallback
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.devicedetails.DeviceDetails
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants.CITY_ID
import com.grofers.customerapp.common.deviceInfo.DeviceInfo.PREF_KEY_JUMBO_ADV_ID
import com.grofers.quickdelivery.common.helpers.AppConfigHelper

class DroidLibsAnalyticsCallback(context: Context): BaseAnalyticsCallback(context) {

	override fun getAppType(): String = AppType.BLINKIT_ANDROID
	override fun getAppVersionName(): String = BuildConfig.VERSION_NAME
	override fun getAppVersionCode(): Int = BuildConfig.VERSION_CODE
	override fun getAppFlavor(): String = BuildConfig.FLAVOR

	override fun getUserId(): String = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, -1).toString()
	override fun getDeviceIdentifier(): String = PreferencesManager.get(PREF_KEY_JUMBO_ADV_ID, "")

	override fun getCityId(): Int = PreferencesManager.getLong(CITY_ID, 0).toInt()

	override fun getUserDefinedLatitude(): Double = AddressAndLocationHelper.getSelectedAppLocation().latitude
	override fun getUserDefinedLongitude(): Double = AddressAndLocationHelper.getSelectedAppLocation().longitude

	override fun getCurrentLatitude(): Double? = AddressAndLocationHelper.currentDeviceLocation?.latitude
	override fun getCurrentLongitude(): Double? = AddressAndLocationHelper.currentDeviceLocation?.longitude

	override fun getJumboNodeSize(): Int = AppConfigHelper.getRemoteConfig().getJumboNodeSizeForSync()

	override fun getRemainingMemoryPercentage(): Int = DeviceDetails.getRemainingMemoryPercentage()
}
