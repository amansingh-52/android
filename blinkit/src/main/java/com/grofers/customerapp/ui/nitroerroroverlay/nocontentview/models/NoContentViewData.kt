package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.INVALID_INT

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class NoContentViewData(
	@NoContentViewType var ncvType: Int = NoContentViewType.DEFAULT,

	@DrawableRes var imageDrawableId: Int? = null,

	var titleText: TextData? = null,

	var subtitleText: TextData? = null,

	var solidButtonText: String? = null,

	var textButtonText: String? = null,

	var bgColor: Int? = null,

	var textButtonData: ButtonData? = null,

	var imageData : ImageData? = null,

	var screenType: ScreenType? = null,

	var showDebugInfo : Boolean = false,

	@OverlaySizeType var overlaySizeType: Int? = null,

) {

	@StringRes
	var titleTextId: Int? = null
		set(value) {
			if (value != null && value != INVALID_INT) {
				field = value
				titleText = TextData(text = AtomicUiKit.getString(value))
			}
		}

	@StringRes
	var subtitleTextId: Int? = null
		set(value) {
			if (value != null && value != INVALID_INT) {
				field = value
				subtitleText = TextData(text = AtomicUiKit.getString(value))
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
