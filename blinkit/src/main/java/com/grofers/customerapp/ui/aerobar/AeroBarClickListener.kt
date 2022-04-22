package com.grofers.customerapp.ui.aerobar

import com.zomato.ui.atomiclib.data.action.ActionItemData

/**
 * Created by ekansh on 23/03/17.
 */
interface AeroBarClickListener {
    fun onAeroBarClick(aeroBarData: AeroBarData?, actionItemData: ActionItemData?)
    fun onAeroBarRightIconClick(aeroBarData: AeroBarData?, rating: Int?)
}