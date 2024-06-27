package com.grofers.customerapp.ui.aerobar.common.indicator

import android.database.DataSetObserver
import androidx.core.view.isVisible
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.blinkit.blinkitCommonsKit.ui.customviews.ThreeDotIndicator

internal class ThreeDotsIndicatorHelper(private val indicator: ThreeDotIndicator) {

	private var viewPager: ViewPager? = null
	private var totalCount = 0

	private val pageChangeListener: OnPageChangeListener = object: OnPageChangeListener {
		override fun onPageScrolled(
			position: Int, positionOffset: Float, positionOffsetPixels: Int
		) {
		}

		override fun onPageSelected(position: Int) {
			if ((viewPager?.adapter?.count ?: 0) <= 0) return
			internalPageSelected(position)
		}

		override fun onPageScrollStateChanged(state: Int) {}
	}

	private fun internalPageSelected(position: Int) {
		indicator.updateDotStatus(position, totalCount)
	}

	val dataSetObserver: DataSetObserver = object: DataSetObserver() {
		override fun onChanged() {
			super.onChanged()
			if (viewPager != null) {
				setViewPager(viewPager)
			}
		}
	}

	fun setViewPager(pager: ViewPager?) {
		viewPager = pager ?: return
		val totalCount = viewPager?.adapter?.count ?: 0
		this.totalCount = totalCount
		indicator.isVisible = true
		indicator.setupTotalIndicatorCount(totalCount, showPositionText = true)
		viewPager?.removeOnPageChangeListener(pageChangeListener)
		viewPager?.addOnPageChangeListener(pageChangeListener)
		viewPager?.currentItem?.let { internalPageSelected(it) }
	}
}
