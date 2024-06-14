package com.grofers.customerapp.ui.bottomnavbar.indicators

import android.animation.Animator
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

abstract class IndicatorMarker {

	val path = Path()

	abstract val paint: Paint

	abstract val curveStartAndSwipeList: List<Pair<Float, Float>>
	abstract val maxCurveRadius: Int
	abstract val maxIndicatorHeight: Int
	abstract val sideSpacingPercentage: Float

	protected open var thickness = 0
	protected open var curveRadius = 0

	protected var showHideAnimator: Animator? = null

	private val curvedRect = RectF()

	abstract fun getCurveCoordinates(indicatorWidth: Float, indicatorTop: Float): List<Pair<Float, Float>>

	open fun updatePath(indicatorWidth: Float, indicatorTop: Float, sideSpacing: Float, horizontalBias: Float) {
		path.reset()
		val curveCoordinates = getCurveCoordinates(indicatorWidth, indicatorTop)
		for (i in curveCoordinates.indices) {
			setSquareValues(
				curvedRect,
				horizontalBias + curveCoordinates[i].first,
				curveCoordinates[i].second,
				(curveRadius * 2).toFloat()
			)
			path.arcTo(curvedRect, curveStartAndSwipeList[i].first, curveStartAndSwipeList[i].second)
		}
	}

	open fun showIndicator(requestToRedraw: () -> Unit): Animator? = null

	open fun hideIndicator(requestToRedraw: () -> Unit): Animator? = null

	private fun setSquareValues(indicatorRect: RectF, left: Float, top: Float, size: Float) {
		indicatorRect.set(left, top, left + size, top + size)
	}
}
