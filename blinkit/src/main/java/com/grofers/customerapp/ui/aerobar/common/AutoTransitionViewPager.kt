package com.grofers.customerapp.ui.aerobar.common

import android.content.Context
import android.util.AttributeSet
import androidx.viewpager.widget.ViewPager

class AutoTransitionViewPager: ViewPager {

	var mShouldTransit = true
	var mStopTransition = false

	constructor(context: Context): super(context)
	constructor(context: Context, attrs: AttributeSet?): super(context, attrs)
}
