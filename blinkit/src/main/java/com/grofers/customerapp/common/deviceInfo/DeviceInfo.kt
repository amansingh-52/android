package com.grofers.customerapp.common.deviceInfo

import android.accounts.Account
import android.accounts.AccountManager
import android.provider.Settings
import android.text.TextUtils
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.google.firebase.messaging.FirebaseMessaging
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.UserAttributeConstants.IS_DEVICE_ID_NEW
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.UserAttributes
import com.grofers.customerapp.service.api.Constants
import timber.log.Timber
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.*

object DeviceInfo {
    const val DEFAULT = "-NA-"

    private const val ANDROID_ID = "android_id"
    private const val PLAY_STORE_USER_EMAIL = "play_store_user_email"
    private const val ADV_ID = "adv_id"
    private const val IP_ADDRESS = "ip_address"
    private const val IS_LIMIT_ENABLED = "adv_track"
    const val REGISTRATION_ID = "registration_id"
    private const val APP_VERSION = "app_version"
    private val currentDeviceInfoParams: HashMap<String, String>? = null

    private var isDeviceInfoToBeUpdated = false
    private val TOPICS = arrayOf("global")

    fun getRegistrationId(): String {
        return PreferencesManager.get(REGISTRATION_ID, DEFAULT)
    }

    fun getIsTokenSentToServer(): Boolean {
        return PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, false)
    }

    private fun getStoredAppVersion(): String {
        return PreferencesManager.get(APP_VERSION, DEFAULT)
    }

    fun storeIsTokenSentToServer(isSent: Boolean) {
        PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.SENT_TOKEN_TO_SERVER, isSent)
    }

    fun storeRegistrationId(regId: String): Boolean {
        if (getRegistrationId() != regId) {
            PreferencesManager.putString(REGISTRATION_ID, regId)
            return true
        }
        return false
    }

    fun storeAppVersion(appVersionString: String): Boolean {
        if (getStoredAppVersion() != appVersionString) {
            PreferencesManager.putString(APP_VERSION, appVersionString)
            return true
        }
        return false
    }

    fun getAdvertisingId(): String {
        return PreferencesManager.get(ADV_ID, DEFAULT)
    }

    fun setAdvertisingId(advId: String?) {
        PreferencesManager.putString(ADV_ID, advId)
    }

    fun setIsLimitTrackingEnabled(isLimitTrackingEnabled: Boolean) {
        PreferencesManager.putBoolean(IS_LIMIT_ENABLED, isLimitTrackingEnabled)
    }

    private fun getIsLimitTrackingEnabled(): Boolean {
        return PreferencesManager.getBoolean(IS_LIMIT_ENABLED, false)
    }

    fun setIsDeviceInfoToBeUpdated(isDeviceInfoToBeUpdated: Boolean) {
        DeviceInfo.isDeviceInfoToBeUpdated = isDeviceInfoToBeUpdated
    }

    /**
     * Subscribe to any FCM topics of interest, as defined by the TOPICS constant.
     *
     * @throws Exception if unable to reach the FCM PubSub service
     */
    fun subscribeTopics() {
        try {
            for (topic in TOPICS) {
                FirebaseMessaging.getInstance().subscribeToTopic("/topics/$topic")
            }
        } catch (e: Exception) {
        }
    }

    private fun getDeviceIpAddress(): String {
        try {
            val interfaces: List<NetworkInterface> =
                Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addresses: List<InetAddress> = Collections.list(intf.inetAddresses)
                for (address in addresses) {
                    if (!address.isLoopbackAddress) {
                        val addressString = address.hostAddress
                        val isIPv4 = (addressString?.indexOf(':') ?: 0) < 0
                        if (isIPv4) return addressString ?: ""
                    }
                }
            }
        } catch (exception: java.lang.Exception) {
            Timber.d(exception.message)
        }
        return ""
    }

    private fun getPlayStoreEmailId(): String {
        var playStoreEmailId = PreferencesManager.get(PLAY_STORE_USER_EMAIL, DEFAULT)
        try {
            if (DEFAULT == playStoreEmailId) {
                val account: Account? = getAccount()
                playStoreEmailId = account?.name ?: ""
                PreferencesManager.putString(PLAY_STORE_USER_EMAIL, playStoreEmailId)
            }
        } catch (e: Exception) {
            Timber.d(e)
        }
        return playStoreEmailId
    }

    private fun getAccount(): Account? {
        var account: Account? = null
        try {
            val accounts = AccountManager.get(BlinkitApplication.applicationContext())
                .getAccountsByType("com.google")
            if (accounts.isNotEmpty()) account = accounts[0]
        } catch (e: Exception) {
            Timber.d(e)
        }
        return account
    }

    fun getAndroidId(): String {
        var androidId = PreferencesManager.get(
            com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.DeviceInfoConstants.ANDROID_ID,
            DEFAULT
        )
        if (androidId == DEFAULT) {
            try {
                androidId =
                    Settings.Secure.getString(BlinkitApplication.applicationContext()?.contentResolver,
                        Settings.Secure.ANDROID_ID)
                if (TextUtils.isEmpty(androidId)) {
                    androidId = DEFAULT
                }
                PreferencesManager.putString(
                    com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.DeviceInfoConstants.ANDROID_ID,
                    androidId
                )
            } catch (e: java.lang.Exception) {
                Timber.d(e)
            }
        }
        return androidId
    }

    fun setUserAttributes(userAttributes: UserAttributes?) {
        if (userAttributes == null) return
        PreferencesManager.putInt(CommonLib.UserAttributeConstants.CART_COUNT,
            userAttributes.cartCount)
        PreferencesManager.putBoolean(CommonLib.UserAttributeConstants.IS_FIRST_ORDER_PLACED,
            userAttributes.isFirstOrderPlaced)
        PreferencesManager.putBoolean(CommonLib.UserAttributeConstants.IS_FIRST_ORDER_DELIVERED,
            userAttributes.isFirstOrderDelivered)
        PreferencesManager.putBoolean(CommonLib.UserAttributeConstants.IS_UNDELIVERED_ORDER_PRESENT,
            userAttributes.isUndeliveredOrderPresent)
    }

    fun setNewSessionFlag(deviceInfoResponse: DeviceInfoResponse) {
        if (isDeviceInfoToBeUpdated && deviceInfoResponse.userAttributes != null) {
            PreferencesManager.putBoolean(CommonLib.SharedPrefsKeys.IS_SESSION_START, false)
            PreferencesManager.putBoolean(IS_DEVICE_ID_NEW,
                deviceInfoResponse.userAttributes.isDeviceIdNew)
            isDeviceInfoToBeUpdated = false
        }
    }

    fun getParams(): HashMap<String, String> {
        val params = HashMap<String, String>()

        val registrationId = getRegistrationId()
        val androidId: String = getAndroidId()
        val playStoreEmailId: String = getPlayStoreEmailId()
        val advertisingId = getAdvertisingId()
        val lat: String = LocationHelper.getCurrentLat()
        val lon: String = LocationHelper.getCurrentLong()
        val deviceIpAddress: String = getDeviceIpAddress()

        if (!TextUtils.isEmpty(registrationId)) params[REGISTRATION_ID] = registrationId
        if (!TextUtils.isEmpty(androidId)) params[ANDROID_ID] = androidId
        if (!TextUtils.isEmpty(playStoreEmailId)) params[PLAY_STORE_USER_EMAIL] = playStoreEmailId
        if (advertisingId.isNotEmpty()) params[ADV_ID] =
            advertisingId
        if (!TextUtils.isEmpty(lat)) params[Constants.GrofersApi.QUERY_PARAM_LATITUDE] = lat
        if (!TextUtils.isEmpty(lon)) params[Constants.GrofersApi.QUERY_PARAM_LONGITUDE] = lon
        if (!TextUtils.isEmpty(deviceIpAddress)) params[IP_ADDRESS] = deviceIpAddress
        params[IS_LIMIT_ENABLED] = getIsLimitTrackingEnabled().not().toString()

        return params
    }

    fun hasDeviceInfoParamsChanged(newDeviceInfoParams: Map<String, String>): Boolean {
        return currentDeviceInfoParams == null || currentDeviceInfoParams != newDeviceInfoParams
    }
}