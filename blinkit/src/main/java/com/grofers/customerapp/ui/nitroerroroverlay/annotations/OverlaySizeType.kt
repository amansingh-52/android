package com.grofers.customerapp.ui.nitroerroroverlay.annotations

import androidx.annotation.IntDef

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
@IntDef(
    OverlaySizeType.FULL_SCREEN,
    OverlaySizeType.RECYCLER_VIEW_ITEM,
    OverlaySizeType.RECYCLER_VIEW_ITEM_FILL,
    OverlaySizeType.MINI,
    OverlaySizeType.FULL_SCREEN_NO_BOUNDS,
    OverlaySizeType.FULL_SCREEN_WITH_PADDING,
    OverlaySizeType.NO_CHANGE,
    OverlaySizeType.FULL_SCREEN_WITH_STATUS_BAR

)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class OverlaySizeType {
    companion object {
        const val FULL_SCREEN = 1
        const val RECYCLER_VIEW_ITEM = 2
        const val RECYCLER_VIEW_ITEM_FILL = 3
        const val MINI = 4
        const val FULL_SCREEN_NO_BOUNDS = 5
        const val FULL_SCREEN_WITH_PADDING = 6
        const val NO_CHANGE = 7
        const val FULL_SCREEN_WITH_STATUS_BAR = 8
    }
}