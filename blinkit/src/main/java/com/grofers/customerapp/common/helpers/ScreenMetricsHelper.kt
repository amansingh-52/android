package com.grofers.customerapp.common.helpers

import android.content.Context
import android.util.DisplayMetrics
import com.grofers.customerapp.service.executor.BackgroundThreadExecutor
import com.grofers.customerapp.service.executor.ThreadExecutor
import kotlin.math.pow
import kotlin.math.sqrt

object ScreenMetricsHelper {
    private var threadExecutor: ThreadExecutor? = BackgroundThreadExecutor()

    private var screenHeight = 0
    private var screenWidth = 0
    private var dpHeight = 0f
    var dpWidth = 0f
    private var screenHeightInInch = 0f
    var screenDensity = 0f
    private var screenDensityDpi = 0
    var density: String? = null

    fun calculateScreenMetrics(context: Context) {
        threadExecutor?.execute {
            val displayMetrics: DisplayMetrics = context.resources.displayMetrics
            screenDensity = displayMetrics.density
            screenHeight = displayMetrics.heightPixels
            screenWidth = displayMetrics.widthPixels
            screenDensityDpi = displayMetrics.densityDpi

            dpHeight = screenHeight / displayMetrics.density
            dpWidth = screenWidth / displayMetrics.density

            val x =
                (displayMetrics.widthPixels.toDouble() / displayMetrics.densityDpi.toDouble()).pow(
                    2.0
                )
            val y =
                (displayMetrics.heightPixels.toDouble() / displayMetrics.densityDpi.toDouble()).pow(
                    2.0
                )
            screenHeightInInch = sqrt(x + y).toFloat()

            density = when {
                screenWidth <= 480 -> "480px"
                screenWidth <= 580 -> "580px"
                screenWidth <= 650 -> "650px"
                screenWidth <= 700 -> "700px"
                screenWidth <= 750 -> "750px"
                screenWidth <= 800 -> "800px"
                screenWidth <= 920 -> "920px"
                screenWidth <= 1000 -> "1000px"
                else -> "1080px"
            }
        }
    }
}