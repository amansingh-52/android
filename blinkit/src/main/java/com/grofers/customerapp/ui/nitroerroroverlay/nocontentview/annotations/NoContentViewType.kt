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
    NoContentViewType.TYPE_EMPTY_CONTENT,
    NoContentViewType.TYPE_NO_LOCATION,
    NoContentViewType.TYPE_NON_SERVICEABLE,
    NoContentViewType.TYPE_CUSTOM,
    NoContentViewType.TYPE_EMPTY_ADDRESS,
    NoContentViewType.TYPE_EMPTY_FILTER,
    NoContentViewType.TYPE_EMPTY_ORDER,
    NoContentViewType.TYPE_EMPTY_WALLET
)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class NoContentViewType {
    companion object {
        const val DEFAULT = -1
        const val TYPE_CUSTOM = 0
        const val TYPE_NO_INTERNET = 1
        const val TYPE_SOMETHING_WRONG = 2
        const val TYPE_EMPTY_CONTENT = 3
        const val TYPE_NO_LOCATION = 4
        const val TYPE_NON_SERVICEABLE = 5
        const val TYPE_EMPTY_ADDRESS = 6
        const val TYPE_EMPTY_ORDER = 7
        const val TYPE_EMPTY_WALLET = 8
        const val TYPE_EMPTY_FILTER = 9
    }
}
