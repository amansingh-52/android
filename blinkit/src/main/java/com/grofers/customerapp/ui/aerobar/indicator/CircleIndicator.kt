package com.grofers.customerapp.ui.aerobar.indicator

import android.content.Context
import android.database.DataSetObserver
import android.util.AttributeSet
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener


internal class CircleIndicator : BaseCircleIndicator {
    private var mViewpager: ViewPager? = null

    private val mInternalPageChangeListener: OnPageChangeListener = object : OnPageChangeListener {
        override fun onPageScrolled(
            position: Int, positionOffset: Float,
            positionOffsetPixels: Int
        ) {}

        override fun onPageSelected(position: Int) {
            if (mViewpager!!.adapter != null && mViewpager!!.adapter!!.count > 0) {
                internalPageSelected(position)
                mLastPosition = position
            }
        }

        override fun onPageScrollStateChanged(state: Int) {}
    }
    val dataSetObserver: DataSetObserver = object : DataSetObserver() {
        override fun onChanged() {
            super.onChanged()
            if (mViewpager != null) {
                val adapter = mViewpager!!.adapter
                val newCount = adapter?.count ?: 0
                val currentCount = childCount
                mLastPosition = when {
                    newCount == currentCount -> {
                        return
                    }
                    mLastPosition < newCount -> {
                        mViewpager!!.currentItem
                    }
                    else -> {
                        -1
                    }
                }
                createIndicators()
            }
        }
    }

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes)

    fun setViewPager(viewPager: ViewPager?) {
        mViewpager = viewPager
        if (mViewpager != null && mViewpager!!.adapter != null) {
            mLastPosition = -1
            createIndicators()
            mViewpager!!.removeOnPageChangeListener(mInternalPageChangeListener)
            mViewpager!!.addOnPageChangeListener(mInternalPageChangeListener)
            mInternalPageChangeListener.onPageSelected(mViewpager!!.currentItem)
        }
    }

    private fun createIndicators() {
        removeAllViews()
        val adapter = mViewpager!!.adapter
        val count = adapter!!.count
        if (count <= 0) {
            return
        }
        createIndicators(count, mViewpager!!.currentItem)
    }

    @Deprecated("User ViewPager addOnPageChangeListener")
    fun setOnPageChangeListener(
        onPageChangeListener: OnPageChangeListener?
    ) {
        if (mViewpager == null) {
            throw NullPointerException("can not find Viewpager , setViewPager first")
        }
        mViewpager!!.removeOnPageChangeListener(onPageChangeListener!!)
        mViewpager!!.addOnPageChangeListener(onPageChangeListener)
    }
}