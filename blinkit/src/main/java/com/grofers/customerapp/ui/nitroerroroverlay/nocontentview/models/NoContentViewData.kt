package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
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
    var imageDrawableId: Int = INVALID_INT,
    
    var titleText: String? = null,
    
    var subtitleText: String? = null,

    var buttonText: String? = null,

    var buttonVisibility: Boolean = false,
) {
    @StringRes
    var titleTextId: Int = INVALID_INT
        set(value) {
            if (value != INVALID_INT) {
                field = value
                titleText = AtomicUiKit.getString(value)
            }
        }
    
    @StringRes
    var subtitleTextId: Int = INVALID_INT
        set(value) {
            if (value != INVALID_INT) {
                field = value
                subtitleText = AtomicUiKit.getString(value)
            }
        }
    
    @StringRes
    var buttonTextId: Int = INVALID_INT
        set(value) {
            if (value != INVALID_INT) {
                field = value
                buttonText = AtomicUiKit.getString(value)
            }
        }
}
