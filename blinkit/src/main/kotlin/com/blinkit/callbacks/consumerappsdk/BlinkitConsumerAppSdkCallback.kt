package com.blinkit.callbacks.consumerappsdk

import android.content.Context
import com.blinkit.analytics.core.constants.AppType
import com.blinkit.callbacks.consumerappsdk.ageconsentstatus.BlinkitAgeConsentStatusCallback
import com.blinkit.callbacks.consumerappsdk.analytics.BlinkitAnalyticsCallback
import com.blinkit.callbacks.consumerappsdk.appicon.BlinkitAppIconCallback
import com.blinkit.callbacks.consumerappsdk.assets.BlinkitAssetsCallback
import com.blinkit.callbacks.consumerappsdk.crystal.BlinkitCrystalCallback
import com.blinkit.callbacks.consumerappsdk.deleteaccount.BlinkitDeleteAccountCallback
import com.blinkit.callbacks.consumerappsdk.features.BlinkitFeaturesCallback
import com.blinkit.callbacks.consumerappsdk.inappupdate.BlinkitInAppUpdateCallback
import com.blinkit.callbacks.consumerappsdk.launcher.BlinkitAppLaunchCallback
import com.blinkit.callbacks.consumerappsdk.loader.BlinkitLoaderCallback
import com.blinkit.callbacks.consumerappsdk.location.BlinkitLocationCallback
import com.blinkit.callbacks.consumerappsdk.logging.BlinkitLoggingCallback
import com.blinkit.callbacks.consumerappsdk.login.BlinkitLoginCallback
import com.blinkit.callbacks.consumerappsdk.network.BlinkitNetworkCallback
import com.blinkit.callbacks.consumerappsdk.notification.BlinkitNotificationCallback
import com.blinkit.callbacks.consumerappsdk.payments.BlinkitPaymentsCallback
import com.blinkit.callbacks.consumerappsdk.performance.BlinkitPerformanceCallback
import com.blinkit.callbacks.consumerappsdk.prefetch.BlinkitPrefetchCallback
import com.blinkit.callbacks.consumerappsdk.profile.BlinkitProfileCallback
import com.blinkit.callbacks.consumerappsdk.search.BlinkitSearchCallback
import com.blinkit.callbacks.consumerappsdk.secrets.BlinkitSecretsCallback
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.ConsumerAppSdkCallback
import com.blinkit.consumerappsdk.init.callbacks.ageconsentstatus.AgeConsentStatusCallback
import com.blinkit.consumerappsdk.init.callbacks.analytics.AnalyticsCallback
import com.blinkit.consumerappsdk.init.callbacks.appicon.AppIconCallback
import com.blinkit.consumerappsdk.init.callbacks.assets.AssetsCallback
import com.blinkit.consumerappsdk.init.callbacks.crystal.CrystalCallback
import com.blinkit.consumerappsdk.init.callbacks.deleteaccount.DeleteAccountCallback
import com.blinkit.consumerappsdk.init.callbacks.features.FeaturesCallback
import com.blinkit.consumerappsdk.init.callbacks.inappupdate.InAppUpdateCallback
import com.blinkit.consumerappsdk.init.callbacks.launcher.AppLaunchCallback
import com.blinkit.consumerappsdk.init.callbacks.loader.LoaderCallback
import com.blinkit.consumerappsdk.init.callbacks.location.LocationCallback
import com.blinkit.consumerappsdk.init.callbacks.logging.LoggingCallback
import com.blinkit.consumerappsdk.init.callbacks.login.LoginCallback
import com.blinkit.consumerappsdk.init.callbacks.network.NetworkCallback
import com.blinkit.consumerappsdk.init.callbacks.notification.NotificationCallback
import com.blinkit.consumerappsdk.init.callbacks.payments.PaymentsCallback
import com.blinkit.consumerappsdk.init.callbacks.performance.PerformanceCallback
import com.blinkit.consumerappsdk.init.callbacks.prefetch.PrefetchCallback
import com.blinkit.consumerappsdk.init.callbacks.profile.ProfileCallback
import com.blinkit.consumerappsdk.init.callbacks.search.SearchCallback
import com.blinkit.consumerappsdk.init.callbacks.secrets.SecretsCallback
import com.blinkit.BuildConfig

class BlinkitConsumerAppSdkCallback(private val context: Context): ConsumerAppSdkCallback,
	AgeConsentStatusCallback by BlinkitAgeConsentStatusCallback(), AnalyticsCallback by BlinkitAnalyticsCallback(),
	AppIconCallback by BlinkitAppIconCallback(), AssetsCallback by BlinkitAssetsCallback(),
	CrystalCallback by BlinkitCrystalCallback(), DeleteAccountCallback by BlinkitDeleteAccountCallback(),
	FeaturesCallback by BlinkitFeaturesCallback(), InAppUpdateCallback by BlinkitInAppUpdateCallback(),
	AppLaunchCallback by BlinkitAppLaunchCallback(), LoaderCallback by BlinkitLoaderCallback(),
	LocationCallback by BlinkitLocationCallback(), LoggingCallback by BlinkitLoggingCallback(),
	LoginCallback by BlinkitLoginCallback(), NetworkCallback by BlinkitNetworkCallback(context),
	NotificationCallback by BlinkitNotificationCallback(context), PaymentsCallback by BlinkitPaymentsCallback(),
	PerformanceCallback by BlinkitPerformanceCallback(), PrefetchCallback by BlinkitPrefetchCallback(),
	ProfileCallback by BlinkitProfileCallback(), SearchCallback by BlinkitSearchCallback(),
	SecretsCallback by BlinkitSecretsCallback(context) {

	override fun getApplicationContext(): Context = context

	override fun getPlayStorePackageName(): String = Constants.PLAY_STORE_PACKAGE_NAME

	override fun getGitBranches(): List<String> {
		return listOf(
			BuildConfig.GIT_BRANCH_ANDROID,
			BuildConfig.GIT_BRANCH_QD
		)
	}

	override fun getAppType(): String = AppType.BLINKIT_ANDROID
}
