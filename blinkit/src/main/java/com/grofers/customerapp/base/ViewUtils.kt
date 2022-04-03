package com.grofers.customerapp.base

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.View
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.lib.utils.getRippleDrawable
import kotlin.math.roundToInt

fun Context.dp2px(dp: Float): Int {
    val px = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        this.resources.displayMetrics
    );
    return px.roundToInt()
}

fun View.roundedRectBgDrawableWithStrokeAndFeedback(
    backgroundColor: Int,
    strokeColor: Int,
    rippleColor: Int,
    cornerRadius: Float? = null,
    cornerRadii: FloatArray? = null
) {
    val corners: FloatArray? = cornerRadius?.let {
        floatArrayOf(
            it, it, it, it,
            it, it, it, it
        )
    } ?: cornerRadii

    val shape = GradientDrawable()
    shape.shape = GradientDrawable.RECTANGLE
    shape.setColor(backgroundColor)
    shape.cornerRadii = corners
    shape.setStroke(ResourceUtils.getDimensionPixelOffset(R.dimen.padding_1), strokeColor)

    this.background = getRippleDrawable(rippleColor, shape, cornerRadii, cornerRadii)
}