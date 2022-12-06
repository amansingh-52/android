package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.INVALID_INT

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class NoContentViewData(
    @NoContentViewType
    var ncvType: Int = NoContentViewType.DEFAULT,

    @DrawableRes
    var imageDrawableId: Int? = null,

    var titleText: String? = null,

    var subtitleText: String? = null,

    var solidButtonText: String? = null,

    var textButtonText: String? = null,

    var bgColor : Int? = null,

    var imageUrl: String? = null,

    var textButtonData: ButtonData? = null,
    ) {
    @StringRes
    var titleTextId: Int? = null
        set(value) {
            if (value != null && value != INVALID_INT) {
                field = value
                titleText = AtomicUiKit.getString(value)
            }
        }

    @StringRes
    var subtitleTextId: Int? = null
        set(value) {
            if (value != null && value != INVALID_INT) {
                field = value
                subtitleText = AtomicUiKit.getString(value)
            }
        }

    @StringRes
    var solidButtonTextId: Int? = null
        set(value) {
            if (value != null && value != INVALID_INT) {
                field = value
                solidButtonText = AtomicUiKit.getString(value)
            }
        }

    @StringRes
    var textButtonTextId: Int = INVALID_INT
        set(value) {
            if (value != INVALID_INT) {
                field = value
                textButtonText = AtomicUiKit.getString(value)
            }
        }
}
