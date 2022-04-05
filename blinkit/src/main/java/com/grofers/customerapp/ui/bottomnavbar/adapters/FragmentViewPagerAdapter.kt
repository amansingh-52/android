package com.grofers.customerapp.ui.bottomnavbar.adapters

import androidx.fragment.app.Fragment
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData

/**
 * Created by Karan Gourisaria on 04/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
interface FragmentViewPagerAdapter {
    fun getFragmentAt(position: Int): Fragment?
    
    fun setItems(items: List<BottomTabData>)
}