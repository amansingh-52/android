package com.grofers.customerapp.common.monitoring

import android.app.Activity
import androidx.fragment.app.Fragment
import com.blinkit.blinkitCommonsKit.utils.hostapp.constants.HostAppFlavor
import com.blinkit.monitoring.init.interfaces.MonitoringCallback
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.utils.PageNameHelper.getPageName
import com.grofers.customerapp.utils.PageNameHelper.getPageUrl
import com.grofers.customerapp.utils.RemoteConfigUtils
import java.io.Serializable

class DroidLibsMonitoringCallback(private val getRemoteConfigUtils: () -> RemoteConfigUtils): MonitoringCallback {

	private val monitoringConfig: MonitoringConfig?
		get() = getRemoteConfigUtils().getMonitoringConfig()

	override fun isDebugLoggingEnabled(): Boolean = BuildConfig.DEBUG || BuildConfig.FLAVOR == HostAppFlavor.DEV.flavor

	override fun getCurrentPageName(): String = getPageName()

	override fun getPageName(activity: Activity): String = activity.getPageName()
	override fun getPageUrl(activity: Activity): String = activity.getPageUrl()

	override fun getPageName(fragment: Fragment): String = fragment.getPageName()
	override fun getPageUrl(fragment: Fragment): String = fragment.getPageUrl()

	override fun isCrashWatcherEnabled(): Boolean = true

	override fun isAnrWatcherEnabled(): Boolean = monitoringConfig?.anr?.isWatcherEnabled ?: false
	override fun isMemoryWatcherEnabled(): Boolean = monitoringConfig?.memory?.isWatcherEnabled ?: false

	override fun isMemoryPressureMonitoringEnabled(): Boolean =
		monitoringConfig?.memory?.isPressureMonitoringEnabled ?: false

	override fun isMemoryLowActivityKillMonitoringEnabled(): Boolean =
		monitoringConfig?.memory?.isActivityKillMonitoringEnabled ?: false

	override fun isMemoryConsumptionMonitoringEnabled(): Boolean =
		monitoringConfig?.memory?.isConsumptionMonitoringEnabled ?: false

	override fun isFrameMetricMonitoringEnabled(): Boolean =
		monitoringConfig?.rendering?.isFrameMetricMonitoringEnabled ?: false

	data class MonitoringConfig(
		@Expose @SerializedName("anr") val anr: AnrMonitoringConfig? = AnrMonitoringConfig(),
		@Expose @SerializedName("memory") val memory: MemoryMonitoringConfig? = MemoryMonitoringConfig(),
		@Expose @SerializedName("rendering") val rendering: RenderingMonitoringConfig? = RenderingMonitoringConfig()
	): Serializable {

		data class AnrMonitoringConfig(
			@Expose @SerializedName("is_watcher_enabled") val isWatcherEnabled: Boolean? = false
		): Serializable

		data class MemoryMonitoringConfig(
			@Expose @SerializedName("is_watcher_enabled") val isWatcherEnabled: Boolean? = false,

			@Expose @SerializedName("is_pressure_monitoring_enabled") val isPressureMonitoringEnabled: Boolean? = false,

			@Expose @SerializedName("is_activity_kill_monitoring_enabled")
			val isActivityKillMonitoringEnabled: Boolean? = false,

			@Expose @SerializedName("is_consumption_monitoring_enabled")
			val isConsumptionMonitoringEnabled: Boolean? = false
		): Serializable

		data class RenderingMonitoringConfig(
			@Expose @SerializedName("is_frame_metric_monitoring_enabled")
			val isFrameMetricMonitoringEnabled: Boolean? = false
		): Serializable
	}
}
