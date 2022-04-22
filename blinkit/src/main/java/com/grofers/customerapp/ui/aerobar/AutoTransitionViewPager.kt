package com.grofers.customerapp.ui.aerobar

import android.content.Context
import androidx.viewpager.widget.ViewPager
import android.util.AttributeSet

class AutoTransitionViewPager : ViewPager {
    var mShouldTransit = true
    var mStopTransition = false

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
}