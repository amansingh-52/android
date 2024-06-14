package com.grofers.customerapp.ui.aerobar.common.indicator

import android.content.Context
import android.database.DataSetObserver
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.LayoutThreeDotsWithCountBinding
import com.zomato.commons.helpers.ResourceUtils

internal class ThreeDotsWithCountIndicator @JvmOverloads constructor(
	context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
): LinearLayout(context, attrs, defStyleAttr) {

	private var viewPager: ViewPager? = null
	private var totalCount = 0
	private val binding by lazy { LayoutThreeDotsWithCountBinding.inflate(LayoutInflater.from(context), this) }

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

	init {
	    orientation = VERTICAL
	}

	private fun internalPageSelected(position: Int) {
		binding.countText.text = ResourceUtils.getString(R.string.indicator_position_text, position + 1, totalCount)
		binding.threeDotsIndicator.updateDotStatus(position, totalCount)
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
		isVisible = true
		binding.threeDotsIndicator.setupTotalIndicatorCount(totalCount, null)
		viewPager?.removeOnPageChangeListener(pageChangeListener)
		viewPager?.addOnPageChangeListener(pageChangeListener)
		viewPager?.currentItem?.let { internalPageSelected(it) }
	}
}
