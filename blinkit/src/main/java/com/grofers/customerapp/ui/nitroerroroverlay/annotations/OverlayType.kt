package com.grofers.customerapp.ui.nitroerroroverlay.annotations

import androidx.annotation.IntDef

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
@IntDef(
    OverlayType.NONE,
    OverlayType.NO_CONTENT_VIEW,
    OverlayType.PROGRESS_VIEW,
    OverlayType.SHIMMER_VIEW
)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class OverlayType {
    companion object {
        const val NONE = 0
        const val NO_CONTENT_VIEW = 1
        const val PROGRESS_VIEW = 2
        const val SHIMMER_VIEW = 3
    }
}