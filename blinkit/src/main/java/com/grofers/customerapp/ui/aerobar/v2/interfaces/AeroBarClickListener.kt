package com.grofers.customerapp.ui.aerobar.v2.interfaces

import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData

interface AeroBarClickListener {
    fun onAeroBarClick(aeroBarData: AeroBarData?)
    fun onAeroBarLeftActionClick(aeroBarData: AeroBarData?)
    fun onAeroBarRightActionClick(aeroBarData: AeroBarData?)
    fun onAeroBarRatingClick(aeroBarData: AeroBarData?, rating: Int)
    fun onAeroBarCompoundActionClick(aeroBarData: AeroBarData?)
	fun onAeroBarInit(aeroBarData: AeroBarData?)
}
