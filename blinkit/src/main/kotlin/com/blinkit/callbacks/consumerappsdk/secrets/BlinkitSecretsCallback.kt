package com.blinkit.callbacks.consumerappsdk.secrets

import android.content.Context
import com.blinkit.BuildConfig
import com.blinkit.R
import com.blinkit.consumerappsdk.init.callbacks.secrets.SecretsCallback

class BlinkitSecretsCallback(private val context: Context): SecretsCallback {

	override fun getAppsflyerSdkKey(): String = BuildConfig.APPS_FLYER_KEY
	override fun getMicrosoftClaritySdkProjectId(): String = BuildConfig.CLARITY_SDK_PROJECT_ID
	override fun getGoogleMapsAPIKey(): String = context.resources.getString(R.string.maps_api_key)

	override fun getRemoteConfigDefaults(): Int = R.xml.remote_config_defaults
}
