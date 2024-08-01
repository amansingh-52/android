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
import com.blinkit.crashmonitoring.metrics.frame.Constants
import com.blinkit.crashmonitoring.metrics.frame.FragmentFrameMetricTracer
import com.blinkit.crashmonitoring.metrics.frame.models.FrameDataWrapper
import com.blinkit.crashmonitoring.metrics.memory.appMemory.ActivityKilledOnLowMemoryListener
import com.blinkit.crashmonitoring.metrics.memory.fragmentMemoryTracer.FragmentMemoryMetricTracer
import com.blinkit.crashmonitoring.metrics.memory.interfaces.IActivityKilledOnLowMemoryListener
import com.blinkit.crashmonitoring.metrics.memory.models.MemoryReading
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenMeta
import com.grofers.customerapp.utils.Utils.isMonitoringEnabled
import java.lang.ref.WeakReference

object Monitoring: IActivityKilledOnLowMemoryListener {

	private data class PageInfo(
		val pageName: String,
		val pageUrl: String,
	)

	internal fun init(application: Application, remoteConfigUtils: RemoteConfigUtils) {
		BMemoryPressureListener.init()
		initializeActivityKilledListener(application, remoteConfigUtils)
		initializeFragmentTracking(application, remoteConfigUtils)
	}

	private val memoryMonitoring by lazy {
		IMetricListener { fragmentRef: WeakReference<Fragment>, metric: MemoryReading ->

			val pageInfo = getPageInfo(fragmentRef)
			val gaugeData = mapOf(
				AppMetricEventConstants.PEAK_MEMORY_CONSUMPTION to Gauge(
					value = metric.peakMemoryConsumption.toDouble(), unit = Unit.PERCENT
				), AppMetricEventConstants.NET_MEMORY_CONSUMPTION to Gauge(
					value = metric.netMemoryConsumption.toDouble(), unit = Unit.PERCENT
				)
			)

			AppMetricEventHelper.trackFragmentMemoryReading(
				gaugeData, pageInfo?.pageUrl.orEmpty(), pageInfo?.pageName?.camelToSnakeCase().orEmpty()
			)
		}
	}

	private val frameMonitoring by lazy {
		IMetricListener { fragmentRef: WeakReference<Fragment>, metric: FrameDataWrapper ->

			val pageInfo = getPageInfo(fragmentRef)
			val gaugeData = hashMapOf(
				getTotalFrameKey(Constants.COUNT_SUFFIX) to Gauge(
					value = metric.count.toDouble(), unit = Unit.COUNT
				), getTotalFrameKey(Constants.DURATION_SUFFIX) to Gauge(
					value = metric.duration.toDouble(), unit = Unit.MS
				)
			)
			metric.metricList.forEach { gaugeData.putAll(it.getGaugeData(Constants.FRAME_PERCENTAGE_DATA)) }
			AppMetricEventHelper.trackPageFrameMetric(
				gaugeData, pageInfo?.pageUrl.orEmpty(), pageInfo?.pageName?.camelToSnakeCase().orEmpty()
			)
		}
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

	private fun initializeFragmentTracking(application: Application, remoteConfigUtils: RemoteConfigUtils) {
		if (isMonitoringEnabled(remoteConfigUtils, RemoteConfigUtils.IS_MEMORY_METRIC_TRACER_ENABLED)) {
			FragmentMemoryMetricTracer.init(application)
			FragmentMemoryMetricTracer.registerListener(memoryMonitoring)
		}

		if (isMonitoringEnabled(remoteConfigUtils, RemoteConfigUtils.IS_FRAME_METRIC_TRACER_ENABLED)) {
			FragmentFrameMetricTracer.init(application)
			FragmentFrameMetricTracer.registerListener(frameMonitoring)
		}
	}

	private fun initializeActivityKilledListener(application: Application, remoteConfigUtils: RemoteConfigUtils) {
		if (isMonitoringEnabled(remoteConfigUtils, RemoteConfigUtils.IS_ACTIVITY_KILLED_LISTENER_ENABLED)) {
			ActivityKilledOnLowMemoryListener.init(application)
			ActivityKilledOnLowMemoryListener.registerListener(this)
		}
	}

	private fun getPageInfo(fragmentRef: WeakReference<Fragment>): PageInfo? {
		val component = fragmentRef.get()

		if (component == null || component is IExcludedForStackObserver) return null

		val screenTrackerData = component as? ScreenTracker
		val screenMeta = (component as? ScreenMeta)?.getScreenAttributesModel()
		val screenTrackerName = screenTrackerData?.getScreenName()

		val pageName = (screenTrackerName.takeIf { it != CommonWidgetized.type } ?: screenMeta?.pageMeta?.name
		?: screenTrackerData?.getScreenName()).takeIf {
			it.isNullOrBlank().not() && it != EventConstants.Value.DEFAULT_STRING
		} ?: component::class.java.simpleName

		return PageInfo(pageName = pageName, pageUrl = screenTrackerData?.getScreenUrl().orEmpty())
	}

	private fun getTotalFrameKey(type: String) = """${AppMetricEventConstants.TOTAL_FRAMES}$type"""
}
