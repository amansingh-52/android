package com.grofers.customerapp.ui.bottomnavbar.indicators

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.view.children
import androidx.core.view.doOnLayout
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.bottomnavbar.BottomNavBar
import com.grofers.customerapp.ui.bottomnavbar.tabs.BottomNavTabView
import com.zomato.ui.atomiclib.utils.getSafely
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 04/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class BottomNavBarIndicator @JvmOverloads constructor(
	context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
): View(context, attrs, defStyleAttr) {

	private val bottomNavBarViewId: Int
	private var tabViewList: MutableList<BottomNavTabView>? = mutableListOf()

	private var index
		get() = onBoardingIndex.takeIf { isOnBoardingActive } ?: normalIndex
		set(value) {
			if (isOnBoardingActive) {
				onBoardingIndex = value
			} else {
				normalIndex = value
			}
		}

	@ColorInt
	var onboardingIndicatorColor: Int? = null
		get() = onBoardingIndicator?.indicatorColor
		set(value) {
			field = value
			value?.let { onBoardingIndicator = OnBoardingIndicatorMarker(it) }
		}

	private var onBoardingIndex = 0
	private var normalIndex = 0

	private var horizontalBias = 0f

	private var animator: ValueAnimator? = null

	private var onBoardingIndicator: OnBoardingIndicatorMarker? = null

	private val normalIndicator by lazy { ThinIndicatorMarker() }

	private val bottomNavBar
		get() = (parent as? View)?.findViewById<View?>(bottomNavBarViewId) as? BottomNavBar

	var isOnBoardingActive: Boolean = false
		set(value) {
			field = value
			invalidate()
		}

	private val indicator
		get() = onBoardingIndicator.takeIf { isOnBoardingActive } ?: normalIndicator

	init {
		if (attrs == null) {
			bottomNavBarViewId = NO_ID
		} else {
			with(context.obtainStyledAttributes(attrs, R.styleable.BottomNavBarIndicator)) {
				bottomNavBarViewId = getResourceId(R.styleable.BottomNavBarIndicator_targetBottomNavBar, NO_ID)
				recycle()
			}
		}
	}

	override fun onAttachedToWindow() {
		super.onAttachedToWindow()

		if (bottomNavBarViewId == NO_ID) return Timber.d("invalid target id $bottomNavBarViewId, did you set the app:targetBottomNavBar attribute?")

		if (bottomNavBar !is BottomNavBar) return Timber.d("Invalid view $bottomNavBar, the app:targetBottomNavBar has to be of type BottomNavBar")

		addTabViews(bottomNavBar)

		bottomNavBar?.let { elevation = it.elevation - 2 }

		post { updateIndicatorPosition(index, false) }
	}

	fun updatePosition(position: Int?, animate: Boolean) {
		addTabViews(bottomNavBar)
		updateIndicatorPosition(position ?: index, animate)
	}

	override fun onDetachedFromWindow() {
		super.onDetachedFromWindow()
		tabViewList = null
	}

	fun showOnBoardingIndicator() = onBoardingIndicator?.showIndicator { invalidate() }

	fun hideOnBoardingIndicator() = onBoardingIndicator?.hideIndicator { invalidate() }

	override fun onDraw(canvas: Canvas) {
		super.onDraw(canvas)
		val selectedTabView = tabViewList?.getSafely(index)
		val indicatorWidth = ((selectedTabView?.right ?: 0) - (selectedTabView?.left ?: 0))
		val sideSpacing = (indicatorWidth * 0.1).toFloat()

		indicator.updatePath(indicatorWidth.toFloat(), top.toFloat(), sideSpacing, horizontalBias)

		canvas.drawPath(indicator.path, indicator.paint)
	}

	private fun addTabViews(bottomNavBar: BottomNavBar?) {
		bottomNavBar ?: return

		tabViewList?.clear()
		bottomNavBar.children.forEach { child ->
			if (child is BottomNavTabView) tabViewList?.add(child)
		}
	}

	private fun updateIndicatorPosition(index: Int, animate: Boolean) {
		this.index = index
		bottomNavBar?.doOnLayout {
			bottomNavBar?.height?.let {
				onBoardingIndicator?.maxIndicatorHeight = it
			}
			tabViewList?.getSafely(index)?.apply {
				if (animate) animateIndicatorMovement(
					horizontalBias, left.toFloat()
				) else updateIndicatorMovement(left.toFloat())
			}
		}
	}

	private fun updateIndicatorMovement(end: Float) {
		horizontalBias = end
		postInvalidate()
	}

	private fun animateIndicatorMovement(start: Float, end: Float) {
		animator?.cancel()
		animator = ValueAnimator.ofFloat(start, end).also {
			it.interpolator = FastOutSlowInInterpolator()
			it.duration = resources.getInteger(android.R.integer.config_mediumAnimTime).toLong()
			it.addUpdateListener { animator ->
				horizontalBias = animator.animatedValue.toString().toFloat()
				invalidate()
			}
			it.start()
		}
	}
}

