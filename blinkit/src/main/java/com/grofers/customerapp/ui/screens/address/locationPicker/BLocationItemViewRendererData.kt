package com.grofers.customerapp.ui.screens.address.locationPicker

import android.view.View
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfigurationHolder
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import java.io.Serializable

open class BLocationItemViewRendererData (
        val titleTextViewItemData: ZTextItemData,
        var subtitleTextViewItemData: ZTextItemData,
        var iconTextViewItemData: BIconItemData,
        var visiblity: Int? = View.VISIBLE,
        var action: ActionItemData? = null,
        override var spacingConfiguration: SpacingConfiguration? = null,
) : UniversalRvData, Serializable, SpacingConfigurationHolder