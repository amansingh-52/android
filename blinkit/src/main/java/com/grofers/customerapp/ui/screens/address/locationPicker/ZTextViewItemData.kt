package com.grofers.customerapp.ui.screens.address.locationPicker

import android.widget.FrameLayout
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.UNSET
import java.io.Serializable

/*
    Data item model for ZTextView and contains the following parameters
    @textColorAttr - attr color for ZTextView
    @staticColor - static color for text
    @drawableLeft - drawableStart for ZTextView
    @drawableRight - drawableEnd for text
    @widthType - width type for ZTextView
    @heightType - height type for text
    @layoutConfigData - Layout config data includes margin and padding data.

    The priority of color is defined as follows, highest will always override the the lower priority defined values
    HIGHEST - textColorAttr
    HIGH - staticColor
    LOW - resolvedColor
    LOWEST - color inside text
 */

data class ZTextItemData(
    var textData: ZTextData? = null,
    var text: TextData? = null,
    @AttrRes var textColorAttr: Int = UNSET,
    @ColorRes var staticColor: Int = UNSET,
    var drawableLeft: IconData? = null,
    var drawableRight: IconData? = null,
    var itemClickIdentifier: String? = null,
    var action: ActionItemData? = null,
    var widthType: Int? = FrameLayout.LayoutParams.WRAP_CONTENT,
    var heightType: Int? = FrameLayout.LayoutParams.WRAP_CONTENT,
    var layoutConfigData: LayoutConfigData = LayoutConfigData(),
    @ColorInt var resolvedColor: Int = UNSET,
    val startIconSize: Int? = null,
    val endIconSize: Int? = null,
    val spacingEnd : Int = 2
) : Serializable
