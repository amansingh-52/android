package com.grofers.customerapp.ui.aerobar.v2

import android.animation.Animator
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.viewpager.widget.ViewPager
import com.blinkit.blinkitCommonsKit.ui.customviews.ThreeDotIndicator
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.aerobar.common.AutoTransitionViewPager
import com.grofers.customerapp.ui.aerobar.common.indicator.CircleIndicator
import com.grofers.customerapp.ui.aerobar.common.indicator.ThreeDotsIndicatorHelper
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2.aeroBarDataArrayList
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2.aeroBarHeight
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2.hasInteractedOnce
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2.selectedPage
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2.shouldAutoScrollAeroBar
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarCoolDownHelper.putDataForImpression
import com.zomato.commons.helpers.ResourceUtils
import timber.log.Timber

class AeroBarViewHolderV2(private val root: View) {

	private val verticalViewPager: AutoTransitionViewPager?
	private val indicator: View?
	private val circleIndicator
		get() = indicator as? CircleIndicator
	private val threeDotIndicator get() = indicator as? ThreeDotIndicator
	private val threeDotIndicatorHelper by lazy { threeDotIndicator?.let{ ThreeDotsIndicatorHelper(it) } }
	private val autoPageTransitionRunnable: AutoPageTransitionRunnable
	private var isFirstItemRendered = false
	val listener: ViewPager.OnPageChangeListener
		get() = object: ViewPager.OnPageChangeListener {
			var isScrollDown = false
			var previousPixels = 0
			override fun onPageScrolled(
				position: Int, positionOffset: Float, positionOffsetPixels: Int
			) {
				selectedPage = position
				if (!isFirstItemRendered && positionOffset == 0.0f && positionOffsetPixels == 0) {
					onPageSelected(0)
					isFirstItemRendered = true
				}
				if (positionOffsetPixels != 0) {
					isScrollDown = positionOffsetPixels > previousPixels
					previousPixels = positionOffsetPixels
				}
			}

			override fun onPageSelected(position: Int) {
				try {
					val list = aeroBarDataArrayList
					if (position >= 0 && position < list.size) {
						val data = list[position]
						putDataForImpression(data)
					}
				} catch (e: IndexOutOfBoundsException) {
					Timber.e(e)
				}
			}

			override fun onPageScrollStateChanged(state: Int) {
				when (state) {
					ViewPager.SCROLL_STATE_IDLE -> {
						verticalViewPager?.mShouldTransit = hasInteractedOnce.not()
						if (!hasInteractedOnce) {
							verticalViewPager?.removeCallbacks(autoPageTransitionRunnable)
							verticalViewPager?.postDelayed(
								autoPageTransitionRunnable, AUTO_SLIDING_TIME.toLong()
							)
						}
					}

					ViewPager.SCROLL_STATE_DRAGGING -> {
						verticalViewPager?.mShouldTransit = false
						hasInteractedOnce = true
					}

					else -> verticalViewPager?.mShouldTransit = false
				}
			}
		}

	init {
		verticalViewPager = findVerticalViewPagerById(root)
		indicator = root.findViewById(R.id.indicator_aerobar)
		autoPageTransitionRunnable = AutoPageTransitionRunnable()
		threeDotIndicator?.minimumWidth =
			ResourceUtils.getDimensionPixelSize(com.blinkit.blinkitCommonsKit.R.dimen.size_48)
	}

	private fun findVerticalViewPagerById(root: View): AutoTransitionViewPager? {
		return root.findViewById<View>(R.id.viewpager_aerobar) as? AutoTransitionViewPager
	}

	fun bind(
		context: Context?,
		notShownYet: Boolean,
		aerobarAnimationListener: Animator.AnimatorListener?,
		hasNotified: Boolean,
		addDelayTransition: Boolean
	) {
		setUpListenerToPager()
		setUpAdapterAndDataToPager(context)
		setUpCurrentPageOfPager(notShownYet, hasNotified)
		animateRootIfNotAnimatedYet(notShownYet, aerobarAnimationListener, addDelayTransition)
		setAutoTransition()
	}

	private fun animateRootIfNotAnimatedYet(
		notShownYet: Boolean, aerobarAnimationListener: Animator.AnimatorListener?, addDelayTransition: Boolean
	) {
		if (notShownYet) {
			root.translationY = aeroBarHeight.toFloat()
			root.post {
				root
					.animate()
					.translationY(0f)
					.setStartDelay((if (addDelayTransition) 900 else 0).toLong())
					.setDuration(500)
					.setInterpolator(AnticipateInterpolator())
					.setListener(object: Animator.AnimatorListener {
						override fun onAnimationStart(animation: Animator) {
							aerobarAnimationListener?.onAnimationStart(animation)
						}

						override fun onAnimationEnd(animation: Animator) {
							aerobarAnimationListener?.onAnimationEnd(animation)
						}

						override fun onAnimationCancel(animation: Animator) {
							aerobarAnimationListener?.onAnimationCancel(animation)
						}

						override fun onAnimationRepeat(animation: Animator) {
							aerobarAnimationListener?.onAnimationRepeat(animation)
						}
					})
					.start()
			}
		}
	}

	private fun setUpCurrentPageOfPager(notShownYet: Boolean, notified: Boolean) {
		val selectedPageCount = selectedPage
		if (!shouldAutoScrollAeroBar()) {
			selectedPage = 0
			verticalViewPager?.currentItem = 0
			return
		}
		if (notified && !notShownYet) {
			val childCount = verticalViewPager?.childCount ?: 0
			if (selectedPageCount + 1 < childCount) {
				verticalViewPager?.currentItem = selectedPageCount + 1
			} else {
				verticalViewPager?.currentItem = selectedPageCount
			}
		} else {
			verticalViewPager?.currentItem = selectedPageCount
		}
	}

	private fun setUpAdapterAndDataToPager(context: Context?) {
		val adapter: AeroBarPagerAdapterV2?
		if (verticalViewPager?.adapter == null) {
			adapter = AeroBarPagerAdapterV2(context)
			verticalViewPager?.adapter = adapter
			circleIndicator?.setViewPager(verticalViewPager)
			threeDotIndicatorHelper?.setViewPager(verticalViewPager)
			(circleIndicator?.dataSetObserver
				?: threeDotIndicatorHelper?.dataSetObserver)?.let { adapter.registerDataSetObserver(it) }
		} else {
			adapter = verticalViewPager.adapter as? AeroBarPagerAdapterV2?
		}
		val arrayList = aeroBarDataArrayList
		verticalViewPager?.offscreenPageLimit = 3
		adapter?.setAeroBarDataList(arrayList)
		indicator?.visibility = if (arrayList.size > 1) View.VISIBLE else View.GONE
	}

	private fun setUpListenerToPager() {
		verticalViewPager?.addOnPageChangeListener(listener)
	}

	fun transitionToNextPage(nextPage: Int) {
		if (verticalViewPager?.mShouldTransit == true && !verticalViewPager.mStopTransition && !hasInteractedOnce && shouldAutoScrollAeroBar()) {
			verticalViewPager.setCurrentItem(nextPage, true)
		}
	}

	private fun setAutoTransition() {
		if (!hasInteractedOnce) {
			verticalViewPager?.mStopTransition = false
			verticalViewPager?.removeCallbacks(autoPageTransitionRunnable)
			verticalViewPager?.postDelayed(
				autoPageTransitionRunnable, AUTO_SLIDING_TIME.toFloat().toInt().toLong()
			)
			verticalViewPager?.setOnTouchListener { _: View?, event: MotionEvent ->
				when (event.action) {
					MotionEvent.ACTION_DOWN -> {
						verticalViewPager?.mStopTransition = true
						hasInteractedOnce = true
					}
				}
				false
			}
		}
	}

	private inner class AutoPageTransitionRunnable: Runnable {

		override fun run() {
			if (verticalViewPager != null) {
				val currentPage = verticalViewPager.currentItem
				val nextPage: Int
				if (currentPage != adapterSize - 1) {
					nextPage = currentPage + 1
					transitionToNextPage(nextPage)
				} else if (currentPage == adapterSize - 1 && adapterSize != 1) {
					nextPage = 0
					transitionToNextPage(nextPage)
				}
			}
		}

		val adapterSize: Int
			get() = verticalViewPager?.adapter?.count ?: 0
	}

	companion object {

		private const val AUTO_SLIDING_TIME = 3500
	}
}
