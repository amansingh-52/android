package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations

import androidx.annotation.IntDef

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
@IntDef(
    NoContentViewType.DEFAULT,
    NoContentViewType.TYPE_NO_INTERNET,
    NoContentViewType.TYPE_SOMETHING_WRONG,
    NoContentViewType.TYPE_NO_CONTENT,
    NoContentViewType.TYPE_NO_LOCATION,
    NoContentViewType.TYPE_NON_SERVICEABLE,
    NoContentViewType.TYPE_CUSTOM,
)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class NoContentViewType {
    companion object {
        const val DEFAULT = -1
        const val TYPE_NO_INTERNET = 0
        const val TYPE_SOMETHING_WRONG = 1
        const val TYPE_NO_CONTENT = 2
        const val TYPE_NO_LOCATION = 3
        const val TYPE_NON_SERVICEABLE = 4
        const val TYPE_CUSTOM = 5
    }
}
