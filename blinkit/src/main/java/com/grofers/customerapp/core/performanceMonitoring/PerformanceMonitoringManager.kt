package com.grofers.customerapp.core.performanceMonitoring

import com.google.android.gms.common.util.concurrent.NamedThreadFactory
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace
import java.util.concurrent.Executors

object PerformanceMonitoringManager {
    private val THREAD_NAME = "PerformanceMonitoringWorker"
//    Couldn't use from ThreadExecutor because this class gets called before Dagger gets initialized
    val threadExecutor = Executors.newSingleThreadExecutor(NamedThreadFactory(THREAD_NAME))

    private val mTraces = HashMap<String, Trace>()

    fun startTrace(traceName: String) {
        threadExecutor.execute {
            val trace = FirebasePerformance.getInstance().newTrace(traceName)
            mTraces[traceName] = trace
            trace.start()
        }
    }

    fun putAttribute(traceName: String, attribute: String, value: String) {
        threadExecutor.execute {
            mTraces[traceName]?.putAttribute(attribute, value)
        }
    }

    fun stopTrace(traceName: String) {
        threadExecutor.execute {
            val trace = mTraces.remove(traceName)
            trace?.let {
                trace.stop()
            }
        }
    }
}
