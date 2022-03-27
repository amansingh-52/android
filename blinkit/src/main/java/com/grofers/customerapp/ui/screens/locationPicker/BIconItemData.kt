package com.grofers.customerapp.ui.screens.locationPicker

import android.widget.FrameLayout
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.ZIconData
import java.io.Serializable

data class BIconItemData (
        var iconData: ZIconData,
        var widthType: Int? = FrameLayout.LayoutParams.WRAP_CONTENT,
        var heightType: Int? = FrameLayout.LayoutParams.WRAP_CONTENT,
        var layoutConfigData: LayoutConfigData = LayoutConfigData(),
        var bgDrawable: Int? = null,
        var iconColor: Int? = null,
): Serializable