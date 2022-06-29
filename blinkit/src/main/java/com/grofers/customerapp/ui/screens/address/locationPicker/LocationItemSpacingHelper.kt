package com.grofers.customerapp.ui.screens.address.locationPicker

import com.blinkit.blinkitCommonsKit.base.ui.layout.SpacingHelper
import com.grofers.quickdelivery.R
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter

class LocationItemSpacingHelper(val adapter: UniversalAdapter) : SpacingHelper() {
    private val baseSpacing = AtomicUiKit.getDimensionPixelOffset(R.dimen.qd_margin_16)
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
            0 ->  AtomicUiKit.getDimensionPixelOffset(R.dimen.qd_margin_18)
            else -> AtomicUiKit.getDimensionPixelOffset(R.dimen.qd_margin_8)
        }
    }
}