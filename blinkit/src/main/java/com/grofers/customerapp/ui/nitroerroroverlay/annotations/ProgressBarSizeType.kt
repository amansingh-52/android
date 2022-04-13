package com.grofers.customerapp.ui.nitroerroroverlay.annotations

import androidx.annotation.IntDef

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
@IntDef(ProgressBarSizeType.MINI, ProgressBarSizeType.DEFAULT)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class ProgressBarSizeType {
    companion object {
        const val MINI = 0
        const val DEFAULT = 1
    }
}