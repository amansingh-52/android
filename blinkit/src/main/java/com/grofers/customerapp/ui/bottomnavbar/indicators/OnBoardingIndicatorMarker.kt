package com.grofers.customerapp.ui.bottomnavbar.indicators

import android.animation.Animator
import android.animation.ValueAnimator
import android.graphics.Paint
import androidx.annotation.ColorInt
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils

private const val SCALING_CONSTANT = 1000

private const val ONBOARDING_INDICATOR_MARKER_SIDE_SPACING = 0.1F

class OnBoardingIndicatorMarker(@ColorInt val indicatorColor: Int): IndicatorMarker() {

	private val indicatorBottomSpacing = ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_nano)

	override val maxCurveRadius = ResourceUtils.getDimensionPixelOffset(R.dimen.dimen_10)
	override var maxIndicatorHeight = 0
		set(value) {
			field = value - indicatorBottomSpacing
		}
	override val sideSpacingPercentage = ONBOARDING_INDICATOR_MARKER_SIDE_SPACING

	override val curveStartAndSwipeList = listOf(
		-90F to 90F,
		180F to -90f,
		90F to -90f,
		180F to 90f,
	)

	override val paint = Paint().apply {
		isAntiAlias = true
		color = indicatorColor
	}

	override fun getCurveCoordinates(indicatorWidth: Float, indicatorTop: Float): List<Pair<Float, Float>> {
		val sideSpacing = sideSpacingPercentage * indicatorWidth
		val indicatorHeight = indicatorTop + thickness
		return listOf(
			-(curveRadius * 2) + sideSpacing to 0f,
			sideSpacing to indicatorHeight - (curveRadius * 2),
			(indicatorWidth - sideSpacing - (curveRadius * 2)) to indicatorHeight - (curveRadius * 2),
			indicatorWidth - sideSpacing to 0f,
		)
	}

	override fun showIndicator(requestToRedraw: () -> Unit) = animateIndicatorHeight(0, 1, requestToRedraw)

	override fun hideIndicator(requestToRedraw: () -> Unit) = animateIndicatorHeight(1, 0, requestToRedraw)

	private fun animateIndicatorHeight(start: Int, end: Int, requestToRedraw: () -> Unit): Animator {
		showHideAnimator?.end()
		return ValueAnimator.ofInt(start * SCALING_CONSTANT, end * SCALING_CONSTANT).also {
			it.interpolator = FastOutSlowInInterpolator()
			it.duration = 500L
			it.addUpdateListener { animator ->
				var currentValue: Float = (animator.animatedValue as Int).toFloat()
				currentValue /= SCALING_CONSTANT
				thickness = (currentValue * maxIndicatorHeight).toInt()
				curveRadius = (currentValue * maxCurveRadius).toInt()
				requestToRedraw()
			}
		}.also { showHideAnimator = it }
	}
}
