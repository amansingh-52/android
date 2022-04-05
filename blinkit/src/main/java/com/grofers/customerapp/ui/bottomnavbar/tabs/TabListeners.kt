package com.grofers.customerapp.ui.bottomnavbar.tabs

import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData

/**
 * Created by Karan Gourisaria on 05/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */

interface OnTabClickedListener {
    fun onTabClicked(tabData: BottomTabData?)
}

interface OnTabSelectedListener {
    fun onTabSelected(tabData: BottomTabData?)
}

interface OnTabUnSelectedListener {
    fun onTabUnSelected(tabData: BottomTabData?)
}

interface OnTabReselectedListener {
    fun onTabReselected(tabData: BottomTabData?)
}