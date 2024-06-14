package com.grofers.customerapp.ui.screens.home.helpers

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.devlogging.DevLoggingEvent
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.blinkit.commonWidgetizedUiKit.constants.CwConstants.Api
import com.blinkit.commonWidgetizedUiKit.ui.view.fragment.CwFragment
import com.grofers.blinkitanalytics.events.models.EventConstants.Value
import com.grofers.customerapp.ui.screens.home.HomeActivity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class FeedSetupHelper(private val homeActivity: FragmentActivity, private val containerId: Int) {

	var feedSetupJob: CompletableDeferred<Unit>? = null
		private set
	private val lifecycle: Lifecycle
		get() = homeActivity.lifecycle

	fun setupFeed(
		forceSetup: Boolean = false, configCallHelper: ConfigCallHelper, getProcessedDeeplink: () -> String?
	) {
		if (feedSetupJob?.isCompleted == true) return

		feedSetupJob = (feedSetupJob ?: CompletableDeferred()).also { it.start() }

		//  setup feed if non degraded session or no deeplink to process and return
		if (DegradedModeUtil.isDisabled(homeActivity, getProcessedDeeplink) || forceSetup) {
			openFeed(configCallHelper, containerId)
			return
		}

		Analytics.JUMBO.trackEvent { DevLoggingEvent.newBuilder(Value.FEED_SETUP_DELAYED).build() }

		//  add observer to setUpFeed on next resume event
		addObserverToOpenFeedOnResume(configCallHelper, getProcessedDeeplink)
	}

	fun resetSetupJob() {
		feedSetupJob?.cancel()
		feedSetupJob = null
	}

	private fun addObserverToOpenFeedOnResume(configCallHelper: ConfigCallHelper, processedDeeplink: () -> String?) {
		// set up fallback that checks after a delay if activity is still in resumed state then call setup feed
		val fallBackJob = feedSetupFallback(configCallHelper, containerId)

		val observer = object: LifecycleEventObserver {
			override fun onStateChanged(owner: LifecycleOwner, event: Lifecycle.Event) {
				if (DegradedModeUtil.isDisabled(
						homeActivity, processedDeeplink
					) && event == Lifecycle.Event.ON_RESUME
				) {
					fallBackJob.cancel()

					openFeed(configCallHelper, containerId)
					lifecycle.removeObserver(this)
				}
			}
		}

		// remove observers
		feedSetupJob?.invokeOnCompletion { lifecycle.removeObserver(observer) }
		homeActivity.lifecycle.addObserver(observer)
	}

	private fun openFeed(configCallHelper: ConfigCallHelper, containerId: Int) {
		if (feedSetupJob?.isCompleted == true) return

		configCallHelper.makePrefetchPagesCallsIfAppLaunchedInDegradedMode()
		openFeedFragment(containerId)
		feedSetupJob?.complete(Unit)

		Analytics.JUMBO.trackEvent { DevLoggingEvent.newBuilder(Value.FEED_SETUP_CALLED).build() }
	}

	private fun openFeedFragment(containerId: Int) {
		homeActivity.lifecycleScope.launchWhenResumed {
			homeActivity.supportFragmentManager.openFragment(
				CwFragment.newInstance(
					CwFragment.getModel(apiParams = ApiParams(url = Api.FEED_PATH, showLoader = false)), false
				), containerId, tag = HomeActivity.TAG_FEED_FRAGMENT
			)
		}
	}

	private fun feedSetupFallback(configCallHelper: ConfigCallHelper, containerId: Int) =
		homeActivity.lifecycleScope.launch {
			delay(DegradedModeUtil.DEGRADED_MODE_FALLBACK_INTERVAL)

			if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
				Analytics.JUMBO.trackEvent {
					DevLoggingEvent.newBuilder(Value.FEED_SETUP_CALLED_FROM_FALLBACK).build()
				}
				openFeed(configCallHelper, containerId)
			}
		}
}
