package com.grofers.customerapp.base.deeplink

import android.content.Intent
import android.net.Uri
import com.grofers.customerapp.common.CommonLib
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.blinkitanalytics.ImpressionAnalytics
import org.json.JSONObject
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.customerapp.common.EventConstants as AppEventConstants

object DeeplinkSourceManager {
    const val BRANCH_DEEPLINK_PATH = "\$deeplink_path"
    const val DEEPLINK = "deeplink"
    const val BRANCH_FORCE_NEW_SESSION = "branch_force_new_session"

    const val SOURCE = "source"
    const val CAMPAIGN = "campaign"
    const val MEDIUM = "medium"
    private const val BRANCH_SOURCE = "~channel"
    private const val BRANCH_CAMPAIGN = "~campaign"
    private const val BRANCH_FEATURE = "~feature"
    private const val UTM_SOURCE = "utm_source"
    private const val UTM_CAMPAIGN = "utm_campaign"
    private const val UTM_MEDIUM = "utm_medium"

    const val NOTIFICATION_TYPE = "notification_type"
    const val URI = "uri"


    fun handleDeeplink(deeplinkUrl: String) {
        val properties = HashMap<String, String>()
        addDeeplinkSourceParams(Uri.parse(deeplinkUrl), properties)
        properties[DEEPLINK] = deeplinkUrl
        saveSourceParams(properties)
        sendDeeplinkFiredEvent(properties)
    }

    fun addBranchDeeplinkSourceParams(
        referringParams: JSONObject,
        properties: HashMap<String, String>
    ) {
        properties[CAMPAIGN] = referringParams.optString(BRANCH_CAMPAIGN)
        properties[MEDIUM] = referringParams.optString(BRANCH_FEATURE)
        properties[SOURCE] = referringParams.optString(BRANCH_SOURCE)
    }

    fun addDeeplinkSourceParams(deeplinkUri: Uri, properties: HashMap<String, String>) {
        deeplinkUri.getQueryParameter(UTM_CAMPAIGN)?.let { properties[CAMPAIGN] = it }
        deeplinkUri.getQueryParameter(UTM_MEDIUM)?.let { properties[MEDIUM] = it }
        deeplinkUri.getQueryParameter(UTM_SOURCE)?.let { properties[SOURCE] = it }
    }

    fun saveSourceParams(properties: HashMap<String, String>) {
        PreferencesManager.putString(
            CommonLib.SharedPrefsKeys.ACQUIRE_CAMPAIGN,
            properties[CAMPAIGN]
        )
        PreferencesManager.putString(CommonLib.SharedPrefsKeys.ACQUIRE_SOURCE, properties[SOURCE])
        PreferencesManager.putString(CommonLib.SharedPrefsKeys.ACQUIRE_MEDIUM, properties[MEDIUM])
    }

    fun sendDeeplinkFiredEvent(properties: HashMap<String, String>) {
        properties["event_name"] = EventConstants.Name.DEEPLINK_FIRED
        InteractionAnalytics.trackAction(properties as HashMap<String, Any?>)
    }

    fun notificationViewed(properties: HashMap<String, Any?>) {
        properties[NOTIFICATION_TYPE] = AppEventConstants.Value.NotificationType.PUSH
        properties[Constants.EVENT_NAME] = AppEventConstants.Name.NOTIFICATION_VIEWED
        ImpressionAnalytics.viewShown(properties)
    }

    fun notificationClicked(intentDeeplink: String?) {
        val properties = hashMapOf<String, Any?>(
            URI to intentDeeplink,
            NOTIFICATION_TYPE to AppEventConstants.Value.NotificationType.PUSH,
            Constants.EVENT_NAME to AppEventConstants.Name.NOTIFICATION_CLICKED
        )
        InteractionAnalytics.trackClick(properties)
    }

    fun isFromNotification(intent: Intent) =
        intent.getStringExtra(CommonLib.Firebase.TAG_SOURCE) == CommonLib.Firebase.SOURCE_NOTIFICATION


}
