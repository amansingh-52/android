package com.grofers.customerapp.ui.aerobar.indicator

import android.animation.Animator
import android.animation.AnimatorInflater
import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.Interpolator
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import com.grofers.customerapp.R
import com.grofers.quickdelivery.quickDeliveryCrystalPage.util.ViewUtils
import kotlin.math.abs


internal open class BaseCircleIndicator : LinearLayout {
    private var mIndicatorMargin = -1
    private var mIndicatorWidth = -1
    private var mIndicatorHeight = -1
    private var resize = false
    private var mResizedIndicatorWidth = -1
    private var mIndicatorBackgroundResId = 0
    private var mIndicatorUnselectedBackgroundResId = 0
    private var mAnimatorOut: Animator? = null
    private var mAnimatorIn: Animator? = null
    private var mImmediateAnimatorOut: Animator? = null
    private var mImmediateAnimatorIn: Animator? = null
    var mLastPosition = -1

    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(context, attrs)
    }

    constructor(
        context: Context, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        val config = handleTypedArray(context, attrs)
        initialize(config)
    }

    private fun handleTypedArray(context: Context, attrs: AttributeSet?): Config {
        val config = Config()
        if (attrs == null) {
            return config
        }
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.BaseCircleIndicator)
        with(config) {
            width = typedArray.getDimensionPixelSize(R.styleable.BaseCircleIndicator_ci_width, -1)
            height = typedArray.getDimensionPixelSize(R.styleable.BaseCircleIndicator_ci_height, -1)
            margin = typedArray.getDimensionPixelSize(R.styleable.BaseCircleIndicator_ci_margin, -1)
            orientation = typedArray.getInt(R.styleable.BaseCircleIndicator_ci_orientation, -1)
            gravity = typedArray.getInt(R.styleable.BaseCircleIndicator_ci_gravity, -1)
            resize = typedArray.getBoolean(R.styleable.BaseCircleIndicator_ci_resize, false)
            animatorReverseResId =
                typedArray.getResourceId(R.styleable.BaseCircleIndicator_ci_animator_reverse, 0)
            animatorResId = typedArray.getResourceId(
                R.styleable.BaseCircleIndicator_ci_animator,
                R.animator.scale_with_alpha
            )
            backgroundResId = typedArray.getResourceId(
                R.styleable.BaseCircleIndicator_ci_drawable,
                R.drawable.red_radius
            )
            unselectedBackgroundId = typedArray.getResourceId(
                R.styleable.BaseCircleIndicator_ci_drawable_unselected,
                backgroundResId
            )
        }

        typedArray.recycle()
        return config
    }

    fun initialize(config: Config) {
        val miniSize = (TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            DEFAULT_INDICATOR_WIDTH.toFloat(),
            resources.displayMetrics
        ) + 0.5f).toInt()
        mIndicatorWidth = if (config.width < 0) miniSize else config.width
        mIndicatorHeight = if (config.height < 0) miniSize else config.height
        mIndicatorMargin = if (config.margin < 0) miniSize else config.margin
        resize = config.resize
        mAnimatorOut = createAnimatorOut(config)
        mImmediateAnimatorOut = createAnimatorOut(config)
        mImmediateAnimatorOut?.duration = 0
        mAnimatorIn = createAnimatorIn(config)
        mImmediateAnimatorIn = createAnimatorIn(config)
        mImmediateAnimatorIn?.duration = 0
        mIndicatorBackgroundResId =
            if (config.backgroundResId == 0) R.drawable.red_radius else config.backgroundResId
        mIndicatorUnselectedBackgroundResId = if (config.unselectedBackgroundId == 0)
            config.backgroundResId
        else
            config.unselectedBackgroundId
        orientation = if (config.orientation == VERTICAL) VERTICAL else HORIZONTAL
        gravity = if (config.gravity >= 0) config.gravity else Gravity.CENTER
    }

    private fun createAnimatorOut(config: Config) = AnimatorInflater.loadAnimator(
        context,
        config.animatorResId
    )

    private fun createAnimatorIn(config: Config): Animator {
        val animatorIn: Animator
        if (config.animatorReverseResId == 0) {
            animatorIn = AnimatorInflater.loadAnimator(context, config.animatorResId)
            animatorIn.interpolator = ReverseInterpolator()
        } else {
            animatorIn = AnimatorInflater.loadAnimator(context, config.animatorReverseResId)
        }
        return animatorIn
    }

    protected fun createIndicators(count: Int, currentPosition: Int) {
        val orientation = orientation
        if (resize) {
            calculateResizedWidth(count)
        }
        for (i in 0 until count) {
            if (currentPosition == i) {
                addIndicator(orientation, mIndicatorBackgroundResId, mImmediateAnimatorOut)
            } else {
                addIndicator(
                    orientation, mIndicatorUnselectedBackgroundResId,
                    mImmediateAnimatorIn
                )
            }
        }
    }

    /**
     * This function calculates the new resized width for the indicator if the view cannot
     * accommodate the given count of indicators with the originally specified width.
     *
     *
     * screenWidth - The maximum width which can be occupied by the view [.getScreenWidth]
     * itemWidth - Width occupied by each indicator. Equal to ([.mIndicatorWidth] + 2 * [.mIndicatorMargin])
     *
     *
     * Therefore screenWidth = (itemWidth * count) - [.mIndicatorMargin]
     *
     *
     * Indicator margin is subtracted to ignore the right margin of the last item as it needs
     * to discounted.
     *
     *
     * Also, there is a minimum threshold value for the resized width. If [.mIndicatorHeight]
     * is less than [.mIndicatorWidth], resizedWidth is equal to [.mIndicatorHeight]
     * forming a circle. Otherwise, it is equal to [.DEFAULT_INDICATOR_WIDTH]
     *
     * @param count
     */
    private fun calculateResizedWidth(count: Int) {
        val screenWidth = screenWidth
        val maxItemsPossible = getMaxPossibleItems(screenWidth)
        mResizedIndicatorWidth = if (maxItemsPossible in 1..count) {
            val width = (screenWidth + mIndicatorMargin) / count - 2 * mIndicatorMargin
            val minWidth =
                if (mIndicatorHeight > mIndicatorWidth) DEFAULT_INDICATOR_WIDTH else mIndicatorHeight
            minWidth.coerceAtLeast(width)
        } else {
            mIndicatorWidth
        }
    }

    /**
     * @return The maximum width which can be occupied by the view
     */
    private val screenWidth: Int
        get() {
            val startMargin = (layoutParams as MarginLayoutParams).marginStart
            val endMargin = (layoutParams as MarginLayoutParams).marginEnd
            return ViewUtils.screenWidth - startMargin - endMargin
        }

    /**
     * @param screenWidth The maximum width which can be occupied by the view [.getScreenWidth]
     * @return maximum number of indicators of width [.mIndicatorWidth] which can be
     * accommodated with the given screen width
     */
    private fun getMaxPossibleItems(screenWidth: Int): Int {
        return (screenWidth + mIndicatorMargin) / (mIndicatorWidth + 2 * mIndicatorMargin)
    }

    private fun addIndicator(
        orientation: Int, @DrawableRes backgroundDrawableId: Int,
        animator: Animator?
    ) {
        if (animator?.isRunning == true) {
            animator.end()
            animator.cancel()
        }
        val indicator = View(context)
        indicator.setBackgroundResource(backgroundDrawableId)
        addView(
            indicator,
            if (resize) mResizedIndicatorWidth else mIndicatorWidth,
            mIndicatorHeight
        )
        val lp = indicator.layoutParams as LayoutParams
        if (orientation == HORIZONTAL) {
            lp.leftMargin = mIndicatorMargin
            lp.rightMargin = mIndicatorMargin
        } else {
            lp.topMargin = mIndicatorMargin
            lp.bottomMargin = mIndicatorMargin
        }
        indicator.layoutParams = lp
        animator?.setTarget(indicator)
        animator?.start()
    }

    protected fun internalPageSelected(position: Int) {
        if (mAnimatorIn?.isRunning == true) {
            mAnimatorIn?.end()
            mAnimatorIn?.cancel()
        }
        if (mAnimatorOut?.isRunning == true) {
            mAnimatorOut?.end()
            mAnimatorOut?.cancel()
        }
        var currentIndicator: View? = null
        if (mLastPosition >= 0 && getChildAt(mLastPosition).also { currentIndicator = it } != null) {
            currentIndicator?.setBackgroundResource(mIndicatorUnselectedBackgroundResId)
            mAnimatorIn?.setTarget(currentIndicator)
            mAnimatorIn?.start()
        }
        val selectedIndicator = getChildAt(position)
        selectedIndicator?.let {
            it.setBackgroundResource(mIndicatorBackgroundResId)
            mAnimatorOut?.setTarget(it)
            mAnimatorOut?.start()
        }
    }

    protected inner class ReverseInterpolator : Interpolator {
        override fun getInterpolation(value: Float): Float {
            return abs(1.0f - value)
        }
    }

    companion object {
        private const val DEFAULT_INDICATOR_WIDTH = 10
    }
}