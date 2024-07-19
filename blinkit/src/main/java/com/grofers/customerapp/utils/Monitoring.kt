package com.grofers.customerapp.utils

import android.app.Activity
import android.app.Application
import androidx.fragment.app.Fragment
import com.blinkit.analytics.jumbo.tables.metrics.AppMetricEvent.Gauge
import com.blinkit.analytics.jumbo.tables.metrics.constants.AppMetricEventConstants
import com.blinkit.analytics.jumbo.tables.metrics.constants.Unit
import com.blinkit.analytics.jumbo.tables.metrics.helper.AppMetricEventHelper
import com.blinkit.base.core.analytics.ScreenTracker
import com.blinkit.base.utility.callbacks.interfaces.IExcludedForStackObserver
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType.CommonWidgetized
import com.blinkit.blinkitCommonsKit.utils.extensions.camelToSnakeCase
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplink
import com.blinkit.crashmonitoring.constants.UIEvent
import com.blinkit.crashmonitoring.metrics.base.interfaces.IMetricListener
import com.blinkit.crashmonitoring.metrics.memory.appMemory.ActivityKilledOnLowMemoryListener
import com.blinkit.crashmonitoring.metrics.memory.fragmentMemoryTracer.FragmentMemoryMetricTracer
import com.blinkit.crashmonitoring.metrics.memory.interfaces.IActivityKilledOnLowMemoryListener
import com.blinkit.crashmonitoring.metrics.memory.models.MemoryReading
import com.grofers.blinkitanalytics.screen.ScreenMeta
import com.grofers.customerapp.utils.Utils.isMonitoringEnabled

object Monitoring: IActivityKilledOnLowMemoryListener, IMetricListener<Fragment, MemoryReading> {

	internal fun init(application: Application, remoteConfigUtils: RemoteConfigUtils) {
		BMemoryPressureListener.init()
		ActivityKilledOnLowMemoryListener.registerListener(this)
		initializeFragmentTracking(application, remoteConfigUtils)
	}

	override fun onActivityKilled(activity: Activity, remainingMemoryPercentage: Float, activityStackCount: Int) {

		val name = activity::class.java.simpleName
		val url = activity.intent?.getDeeplink().orEmpty()

		Utils.dropBreadCrumb(
			UIEvent.ACTIVITY_KILLED, "$name | $url"
		)

		val gaugeData = mapOf(
			AppMetricEventConstants.ACTIVITY_STACK_COUNT to Gauge(activityStackCount.toDouble(), Unit.COUNT),
			AppMetricEventConstants.REMAINING_MEMORY to Gauge(remainingMemoryPercentage.toDouble(), Unit.PERCENT)
		)

		AppMetricEventHelper.trackActivityKilled(gaugeData, url, name.camelToSnakeCase())
	}

	override fun onMetricReceived(component: Fragment, metric: MemoryReading) {
		if (component is IExcludedForStackObserver) return

		val screenTrackerData = component as? ScreenTracker
		val screenMeta = (component as? ScreenMeta)?.getScreenAttributesModel()
		val screenTrackerName = screenTrackerData?.getScreenName()

		val pageName = screenTrackerName.takeIf { it != CommonWidgetized.type } ?: screenMeta?.pageMeta?.name
		?: screenTrackerData?.getScreenName() ?: component::class.java.simpleName

		val gaugeData = mapOf(
			AppMetricEventConstants.PEAK_MEMORY_CONSUMPTION to Gauge(
				value = metric.peakMemoryConsumption.toDouble(), unit = Unit.PERCENT
			),

			AppMetricEventConstants.NET_MEMORY_CONSUMPTION to Gauge(
				value = metric.netMemoryConsumption.toDouble(), unit = Unit.PERCENT
			)
		)

		AppMetricEventHelper.trackFragmentMemoryReading(
			gaugeData, screenTrackerData?.getScreenUrl().orEmpty(), pageName.camelToSnakeCase()
		)
	}

	private fun initializeFragmentTracking(application: Application, remoteConfigUtils: RemoteConfigUtils) {
		if (isMonitoringEnabled(remoteConfigUtils, RemoteConfigUtils.IS_MEMORY_METRIC_TRACER_ENABLED)) {
			FragmentMemoryMetricTracer.init(application)
			FragmentMemoryMetricTracer.registerListener(this)
		}
	}
}
