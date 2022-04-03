package com.grofers.customerapp.base

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils

class BNitroSeparator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0,
    bSeparatorType: Int = STRAIGHT
) : View(context, attrs, defStyle) {

    init {
        attrs?.let {
            getStuffFromXml(it, context)
        }
    }

    private var isLeftIntented = false
    private var isRightIntented = false
    private var bothSideIntented = false
    private var marginSet = false
    private val mPaint = Paint()
    private var separatorColor = 0
    private var bNitroSeparatorType: Int = bSeparatorType

    private fun getStuffFromXml(attr: AttributeSet?, context: Context) {
        val a: TypedArray = context.obtainStyledAttributes(attr, R.styleable.BNitroSeparator)
        try {
            bNitroSeparatorType =
                a.getInt(R.styleable.BNitroSeparator_new_bseparator_type, STRAIGHT)
            isLeftIntented = a.getBoolean(R.styleable.BNitroSeparator_is_left_intended, false)
            isRightIntented = a.getBoolean(R.styleable.BNitroSeparator_is_right_intended, false)
            bothSideIntented = a.getBoolean(R.styleable.BNitroSeparator_left_right_intended, false)
            separatorColor = a.getColor(
                R.styleable.BNitroSeparator_separator_color,
                ResourceUtils.getColor(R.color.b_color_separator)
            )
        } finally {
            a.recycle()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var width = 0
        var height = 0
        val leftPadding =
            if (isLeftIntented || bothSideIntented) ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_side_padding) else paddingStart
        val rightPadding =
            if (isRightIntented || bothSideIntented) ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_side_padding) else paddingEnd
        when (bNitroSeparatorType) {
            STRAIGHT, DASHED, STRAIGHT_THICK -> {
                width = widthMeasureSpec
                val dimenVal: Int =
                    if (bNitroSeparatorType == STRAIGHT_THICK) R.dimen.nitro_vertical_padding_8 else R.dimen.straight_separator_height
                height =
                    resolveSize(ResourceUtils.getDimensionPixelSize(dimenVal), heightMeasureSpec)
                setMargin(leftPadding, rightPadding)
            }
            STRAIGHT_THICK_TYPE_2 -> {
                width = widthMeasureSpec
                val thickness: Int = R.dimen.padding_4
                height =
                    resolveSize(ResourceUtils.getDimensionPixelSize(thickness), heightMeasureSpec)
                setMargin(leftPadding, rightPadding)
            }
            STRAIGHT_THICK_TYPE_3 -> {
                width = widthMeasureSpec
                height = resolveSize(
                    ResourceUtils.getDimensionPixelSize(R.dimen.padding_6),
                    heightMeasureSpec
                )
                setMargin(leftPadding, rightPadding)
            }
            DOTTED -> {
                width = widthMeasureSpec
                height = resolveSize(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.dotted_separator_height),
                    heightMeasureSpec
                )
                setMargin(leftPadding, rightPadding)
            }
            PINK -> {
                width =
                    leftPadding + rightPadding + ResourceUtils.getDimensionPixelOffset(R.dimen.pink_separator_width)
                height = resolveSize(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.pink_separator_height) + paddingTop + paddingBottom,
                    heightMeasureSpec
                )
            }
            VERTICAL_DOTTED -> {
                width = resolveSize(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.vertical_dotted_separator_width),
                    widthMeasureSpec
                )
                height = paddingTop + paddingBottom + heightMeasureSpec
            }
            VERTICAL -> {
                width = resolveSize(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.straight_separator_height),
                    widthMeasureSpec
                )
                height = paddingTop + paddingBottom + heightMeasureSpec
            }
            MENU -> {
                width = widthMeasureSpec
                height = resolveSize(
                    ResourceUtils.getDimensionPixelOffset(R.dimen.menu_triangle_height),
                    heightMeasureSpec
                )
                setMargin(leftPadding, rightPadding)
            }
            STRAIGHT_THICK_16 -> {
                width = widthMeasureSpec
                val thickHeight: Int = R.dimen.padding_16
                height =
                    resolveSize(ResourceUtils.getDimensionPixelSize(thickHeight), heightMeasureSpec)
                setMargin(leftPadding, rightPadding)
            }
        }
        setMeasuredDimension(width, height)
    }

    private fun setMargin(left: Int, right: Int) {
        if (!marginSet) {
            if (layoutParams is ViewGroup.MarginLayoutParams) {
                val layoutParams: ViewGroup.MarginLayoutParams =
                    layoutParams as ViewGroup.MarginLayoutParams
                val leftMargin: Int = layoutParams.leftMargin + left
                val rightMargin: Int = layoutParams.rightMargin + right
                layoutParams.setMargins(
                    leftMargin,
                    layoutParams.topMargin,
                    rightMargin,
                    layoutParams.bottomMargin
                )
                requestLayout()
                marginSet = true
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        val wid = width
        val height = height
        val paint = mPaint
        var dotRadius = 0
        dotRadius = context.dp2px(1.5f)
        var dotgap = 0
        dotgap = dotRadius
        val diameter = dotRadius * 2
        var unitfit = 0
        var start = 0
        var horizontaloffset = 0
        when (bNitroSeparatorType) {
            STRAIGHT, STRAIGHT_THICK -> {
                paint.color = separatorColor
                paint.strokeWidth = getHeight().toFloat()
                canvas.drawLine(
                    start.toFloat(),
                    (getHeight() / 2).toFloat(),
                    width.toFloat(),
                    (getHeight() / 2).toFloat(),
                    paint
                )
            }
            DASHED -> {
                paint.color = separatorColor
                paint.strokeWidth = getHeight().toFloat()
                unitfit = (wid + dotgap) / (diameter + dotgap)
                horizontaloffset = (wid
                        - unitfit * diameter
                        - (unitfit - 1) * dotgap) / 2
                start = horizontaloffset
                while (start <= wid - horizontaloffset - dotRadius) {
                    canvas.drawLine(
                        start.toFloat(),
                        (getHeight() / 2).toFloat(),
                        (start + diameter).toFloat(),
                        (getHeight() / 2).toFloat(),
                        paint
                    )
                    start += dotRadius + dotgap + dotRadius
                }
            }
            DOTTED -> {
                paint.color = separatorColor
                unitfit = (wid + dotgap) / (diameter + dotgap)
                horizontaloffset = (wid
                        - unitfit * diameter
                        - (unitfit - 1) * dotgap) / 2
                start = dotRadius + horizontaloffset
                while (start <= wid - horizontaloffset - dotRadius) {
                    canvas.drawCircle(
                        start.toFloat(),
                        (measuredHeight / 2).toFloat(),
                        dotRadius.toFloat(),
                        paint
                    )
                    start += dotRadius + dotgap + dotRadius
                }
            }
            PINK -> {
                paint.color = ResourceUtils.getColor(R.color.color_pink_separator)
                paint.strokeWidth = getHeight().toFloat()
                canvas.drawLine(
                    start.toFloat(),
                    (getHeight() / 2).toFloat(),
                    width.toFloat(),
                    (getHeight() / 2).toFloat(),
                    paint
                )
            }
            VERTICAL_DOTTED -> {
                paint.color = separatorColor
                var verticaloffset = 0
                unitfit = (height + dotgap) / (diameter + dotgap)
                verticaloffset = (height
                        - unitfit * diameter
                        - (unitfit - 1) * dotgap) / 2
                start = dotRadius + verticaloffset
                while (start <= height - verticaloffset - dotRadius) {
                    canvas.drawCircle(
                        (measuredWidth / 2).toFloat(),
                        start.toFloat(),
                        dotRadius.toFloat(),
                        paint
                    )
                    start += dotRadius + dotgap + dotRadius
                }
            }
            VERTICAL -> {
                paint.color = separatorColor
                paint.strokeWidth = width.toFloat()
                canvas.drawLine(
                    (width / 2).toFloat(),
                    0f,
                    (width / 2).toFloat(),
                    getHeight().toFloat(),
                    paint
                )
            }
            MENU -> canvas.drawPath(
                menuSeparatorPath, menuSeparatorPaint
            )
        }
    }

    val menuSeparatorPath: Path
        get() {
            val path = Path()
            val leftLength = ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_side_padding)
            val triangleTopX =
                leftLength + ResourceUtils.getDimensionPixelOffset(R.dimen.menu_triangle_half_width)
            val lineY = ResourceUtils.getDimensionPixelOffset(R.dimen.menu_triangle_height)
            val triangleEndX =
                leftLength + 2 * ResourceUtils.getDimensionPixelOffset(R.dimen.menu_triangle_half_width)
            path.moveTo(0f, lineY.toFloat())
            path.lineTo(leftLength.toFloat(), lineY.toFloat())
            path.moveTo(leftLength.toFloat(), lineY.toFloat())
            path.lineTo(triangleTopX.toFloat(), 0f)
            path.moveTo(triangleTopX.toFloat(), 0f)
            path.lineTo(triangleEndX.toFloat(), lineY.toFloat())
            path.moveTo(triangleEndX.toFloat(), lineY.toFloat())
            path.lineTo(width.toFloat(), lineY.toFloat())
            return path
        }
    private val menuSeparatorPaint: Paint
        get() {
            val paint = Paint()
            paint.strokeWidth =
                ResourceUtils.getDimensionPixelOffset(R.dimen.separator_height).toFloat()
            paint.pathEffect = null
            paint.color = ResourceUtils.getColor(R.color.b_color_separator)
            paint.style = Paint.Style.STROKE
            return paint
        }

    fun setZSeparatorType(ZSeparatorType: Int) {
        this.bNitroSeparatorType = ZSeparatorType
        invalidate()
    }

    fun setBothSideIntented(bothSideIntented: Boolean) {
        this.bothSideIntented = bothSideIntented
        invalidate()
    }

    fun setSeparatorColor(parsedColor: Int) {
        separatorColor = parsedColor
        invalidate()
    }

    companion object {
        const val STRAIGHT = 0
        const val DOTTED = 1
        const val PINK = 2
        const val VERTICAL_DOTTED = 3
        const val DASHED = 4
        const val STRAIGHT_THICK = 5
        const val VERTICAL = 6
        const val MENU = 7
        const val STRAIGHT_THICK_TYPE_2 = 8
        const val STRAIGHT_THICK_TYPE_3 = 9
        const val STRAIGHT_THICK_16 = 16
    }
}