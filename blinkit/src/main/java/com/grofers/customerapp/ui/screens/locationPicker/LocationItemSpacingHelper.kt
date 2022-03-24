package com.grofers.customerapp.ui.screens.locationPicker

import com.grofers.customerapp.R
import com.grofers.datakit.baseinterface.baserv.SpacingHelper
import com.grofers.datakit.data.snippet.blocationitemview.BLocationItemViewRendererData
import com.grofers.datakit.data.snippet.ztextview.ZTextViewItemRendererData
import com.grofers.quickdelivery.base.SpacingHelper
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter

class LocationItemSpacingHelper(val adapter: UniversalAdapter) : SpacingHelper() {
    private val baseSpacing = AtomicUiKit.getDimensionPixelOffset(R.dimen.dimen_16)
    override fun getBetweenSpacing(position: Int): Int {
        return baseSpacing
    }

    override fun shouldApplyOffset(position: Int): Boolean {
        return true
    }

    override fun shouldApplyTopPadding(position: Int): Boolean {
       return true
    }

    override fun shouldApplyBottomPadding(position: Int): Boolean {
        return false
    }

    override fun getConditionalBottomSpacing(position: Int): Int {
        return 0
    }

    override fun getConditionalTopSpacing(position: Int): Int {
        return when (position) {
            0 ->  AtomicUiKit.getDimensionPixelOffset(R.dimen.margin_18)
            else -> AtomicUiKit.getDimensionPixelOffset(R.dimen.margin_8)
        }
    }
}