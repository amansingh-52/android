package com.grofers.customerapp.ui.bottomnavbar.indicators

import android.graphics.Paint
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.dpToPX

private const val THIN_INDICATOR_MARKER_SIDE_SPACING = 0.2f
private const val THIN_INDICATOR_MARKER_THICKNERSS = 3

class ThinIndicatorMarker: IndicatorMarker() {

	override var curveRadius = ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_nano)
	override var thickness = THIN_INDICATOR_MARKER_THICKNERSS.dpToPX()
	override val maxCurveRadius: Int = ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_nano)
	override val maxIndicatorHeight = THIN_INDICATOR_MARKER_THICKNERSS.dpToPX()
	override val sideSpacingPercentage = THIN_INDICATOR_MARKER_SIDE_SPACING

	override val curveStartAndSwipeList = listOf(
		-90F to 0F,
		180F to -90f,
		90F to -90f,
		-90F to 0f,
	)

	override val paint = Paint().apply {
		isAntiAlias = true
		color = ResourceUtils.getColor(R.color.sushi_black)
	}

	override fun getCurveCoordinates(indicatorWidth: Float, indicatorTop: Float): List<Pair<Float, Float>> {
		val sideSpacing = sideSpacingPercentage * indicatorWidth
		val indicatorHeight = indicatorTop + thickness
		return listOf(
			sideSpacing to 0f,
			curveRadius + sideSpacing to indicatorHeight - (curveRadius * 2),
			(indicatorWidth - sideSpacing - (curveRadius * 3)) to indicatorHeight - (curveRadius * 2),
			(indicatorWidth - sideSpacing - (curveRadius * 2)) to 0f,
		)
	}
}
