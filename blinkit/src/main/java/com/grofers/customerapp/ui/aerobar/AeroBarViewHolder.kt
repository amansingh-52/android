package com.grofers.customerapp.ui.aerobar

import android.animation.Animator
import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.viewpager.widget.ViewPager
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.aerobar.AeroBar.aeroBarDataArrayList
import com.grofers.customerapp.ui.aerobar.AeroBar.aeroBarHeight
import com.grofers.customerapp.ui.aerobar.AeroBar.hasInteractedOnce
import com.grofers.customerapp.ui.aerobar.AeroBar.selectedPage
import com.grofers.customerapp.ui.aerobar.indicator.CircleIndicator


class AeroBarViewHolder(
    private val root: View,
    private val aeroBarClickListener: AeroBarClickListener? = null
) {
    private val verticalViewPager: AutoTransitionViewPager?
    private val indicator: CircleIndicator
    private val autoPageTransitionRunnable: AutoPageTransitionRunnable
    fun bind(
        context: Context?,
        notShownYet: Boolean,
        aerobarAnimationListener: Animator.AnimatorListener?,
        hasNotified: Boolean
    ) {
        setUpListenerToPager()
        setUpAdapterAndDataToPager(context)
        setUpCurrentPageOfPager(notShownYet, hasNotified)
        animateRootIfNotAnimatedYet(notShownYet, aerobarAnimationListener)
        setAutoTransition()
    }

    private fun animateRootIfNotAnimatedYet(
        notShownYet: Boolean,
        aerobarAnimationListener: Animator.AnimatorListener?
    ) {
        if (notShownYet) {
            root.translationY = aeroBarHeight.toFloat()
            root.post {
                root.animate().translationY(0f).setStartDelay(900).setDuration(500)
                    .setInterpolator(AnticipateInterpolator())
                    .setListener(object : Animator.AnimatorListener {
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
                    }).start()
            }
        }
    }

    private fun setUpCurrentPageOfPager(notShownYet: Boolean, notified: Boolean) {
        val selectedPageCount = selectedPage
        if (notified && !notShownYet) {
            val childCount = verticalViewPager!!.childCount
            if (selectedPageCount + 1 < childCount) {
                verticalViewPager.currentItem = selectedPageCount + 1
            } else {
                verticalViewPager.currentItem = selectedPageCount
            }
        } else {
            verticalViewPager!!.currentItem = selectedPageCount
        }
    }

    private fun setUpAdapterAndDataToPager(context: Context?) {
        val adapter: AeroBarPagerAdapter?
        if (verticalViewPager!!.adapter == null) {
            adapter = context?.let { AeroBarPagerAdapter(it, aeroBarClickListener) }
            verticalViewPager.adapter = adapter
            indicator.setViewPager(verticalViewPager)
            adapter?.registerDataSetObserver(indicator.dataSetObserver)
        } else {
            adapter = verticalViewPager.adapter as AeroBarPagerAdapter?
        }
        val arrayList = aeroBarDataArrayList
        verticalViewPager.offscreenPageLimit = 3
        adapter?.setAeroBarDataList(ArrayList(arrayList.filterNotNull()))
        indicator.visibility = if (arrayList.size > 1) View.VISIBLE else View.GONE
    }

    private fun setUpListenerToPager() {
        verticalViewPager!!.addOnPageChangeListener(listener)
    }

    val listener: ViewPager.OnPageChangeListener
        get() = object : ViewPager.OnPageChangeListener {
            var isScrollDown = false
            var previousPixels = 0
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                selectedPage = position
                if (positionOffsetPixels != 0) {
                    isScrollDown = positionOffsetPixels > previousPixels
                    previousPixels = positionOffsetPixels
                }
            }

            override fun onPageSelected(position: Int) {}
            override fun onPageScrollStateChanged(state: Int) {
                when (state) {
                    ViewPager.SCROLL_STATE_IDLE -> {
                        verticalViewPager!!.mShouldTransit = true
                        if (!hasInteractedOnce) {
                            verticalViewPager.removeCallbacks(autoPageTransitionRunnable)
                            verticalViewPager.postDelayed(
                                autoPageTransitionRunnable,
                                AUTO_SLIDING_TIME
                            )
                        }
                    }
                    ViewPager.SCROLL_STATE_DRAGGING -> {
                        verticalViewPager!!.mShouldTransit = false
                        hasInteractedOnce = true
                    }
                    else -> verticalViewPager!!.mShouldTransit = false
                }
            }
        }

    fun transitionToNextPage(nextPage: Int) {
        if (verticalViewPager!!.mShouldTransit && !verticalViewPager.mStopTransition && !hasInteractedOnce) {
            verticalViewPager.setCurrentItem(nextPage, true)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setAutoTransition() {
        if (!hasInteractedOnce) {
            verticalViewPager!!.mStopTransition = false
            verticalViewPager.removeCallbacks(autoPageTransitionRunnable)
            verticalViewPager.postDelayed(autoPageTransitionRunnable, AUTO_SLIDING_TIME)
            verticalViewPager.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        verticalViewPager.mStopTransition = true
                        hasInteractedOnce = true
                    }
                }
                false
            }
        }
    }

    private inner class AutoPageTransitionRunnable : Runnable {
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
            get() = if (verticalViewPager!!.adapter != null) verticalViewPager.adapter!!.count else 0
    }

    companion object {
        private const val AUTO_SLIDING_TIME = 3500L
        fun findVerticalViewPagerById(root: View): AutoTransitionViewPager {
            return root.findViewById<View>(R.id.viewpager_aerobar) as AutoTransitionViewPager
        }

        fun pauseVerticalViewPager(aerobar: View) {
            findVerticalViewPagerById(aerobar).apply {
                mStopTransition = true
            }
        }
    }

    init {
        verticalViewPager = findVerticalViewPagerById(root)
        indicator = root.findViewById(R.id.indicator_aerobar)
        autoPageTransitionRunnable = AutoPageTransitionRunnable()
    }
}