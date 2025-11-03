package com.blinkit.callbacks.consumerappsdk

import android.content.Context
import com.blinkit.BuildConfig
import com.blinkit.analytics.core.constants.AppType
import com.blinkit.blink.elements.ui.init.callbacks.BlinkElementsUICallback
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
import com.blinkit.callbacks.consumerappsdk.theme.BlinkitThemeCallback
import com.blinkit.constants.Constants
import com.blinkit.consumerapp.init.callbacks.ConsumerAppSdkCallback
import com.blinkit.consumerapp.init.callbacks.ageconsentstatus.AgeConsentStatusCallback
import com.blinkit.consumerapp.init.callbacks.analytics.AnalyticsCallback
import com.blinkit.consumerapp.init.callbacks.appicon.AppIconCallback
import com.blinkit.consumerapp.init.callbacks.assets.AssetsCallback
import com.blinkit.consumerapp.init.callbacks.crystal.CrystalCallback
import com.blinkit.consumerapp.init.callbacks.deleteaccount.DeleteAccountCallback
import com.blinkit.consumerapp.init.callbacks.features.FeaturesCallback
import com.blinkit.consumerapp.init.callbacks.inappupdate.InAppUpdateCallback
import com.blinkit.consumerapp.init.callbacks.launcher.AppLaunchCallback
import com.blinkit.consumerapp.init.callbacks.loader.LoaderCallback
import com.blinkit.consumerapp.init.callbacks.location.LocationCallback
import com.blinkit.consumerapp.init.callbacks.logging.LoggingCallback
import com.blinkit.consumerapp.init.callbacks.login.LoginCallback
import com.blinkit.consumerapp.init.callbacks.network.NetworkCallback
import com.blinkit.consumerapp.init.callbacks.notification.NotificationCallback
import com.blinkit.consumerapp.init.callbacks.payments.PaymentsCallback
import com.blinkit.consumerapp.init.callbacks.performance.PerformanceCallback
import com.blinkit.consumerapp.init.callbacks.prefetch.PrefetchCallback
import com.blinkit.consumerapp.init.callbacks.profile.ProfileCallback
import com.blinkit.consumerapp.init.callbacks.search.SearchCallback
import com.blinkit.consumerapp.init.callbacks.secrets.SecretsCallback
import com.blinkit.consumerapp.init.callbacks.theme.ThemeCallback
import com.blinkit.quickdelivery.init.callbacks.BlinkElementsCallbackImpl

class BlinkitConsumerAppSdkCallback(private val context: Context) :
	ConsumerAppSdkCallback,
	AgeConsentStatusCallback by BlinkitAgeConsentStatusCallback(),
	AnalyticsCallback by BlinkitAnalyticsCallback(),
	AppIconCallback by BlinkitAppIconCallback(),
	AssetsCallback by BlinkitAssetsCallback(),
	CrystalCallback by BlinkitCrystalCallback(),
	DeleteAccountCallback by BlinkitDeleteAccountCallback(),
	FeaturesCallback by BlinkitFeaturesCallback(),
	InAppUpdateCallback by BlinkitInAppUpdateCallback(),
	AppLaunchCallback by BlinkitAppLaunchCallback(),
	LoaderCallback by BlinkitLoaderCallback(),
	LocationCallback by BlinkitLocationCallback(),
	LoggingCallback by BlinkitLoggingCallback(),
	LoginCallback by BlinkitLoginCallback(),
	NetworkCallback by BlinkitNetworkCallback(context),
	NotificationCallback by BlinkitNotificationCallback(context),
	PaymentsCallback by BlinkitPaymentsCallback(),
	PerformanceCallback by BlinkitPerformanceCallback(),
	PrefetchCallback by BlinkitPrefetchCallback(),
	ProfileCallback by BlinkitProfileCallback(),
	SearchCallback by BlinkitSearchCallback(),
	SecretsCallback by BlinkitSecretsCallback(context),
	BlinkElementsUICallback by BlinkElementsCallbackImpl(),
	ThemeCallback by BlinkitThemeCallback() {

	override fun getApplicationContext(): Context = context

	override fun getPlayStorePackageName(): String = Constants.PLAY_STORE_PACKAGE_NAME

	override fun getGitBranches(): List<String> = listOf(
		BuildConfig.GIT_BRANCH_ANDROID, BuildConfig.GIT_BRANCH_QD
	)

	override fun getAppType(): String = AppType.BLINKIT_ANDROID
}
