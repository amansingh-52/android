package com.application.zomato.tabbed.bottomnavigationbar

import android.animation.AnimatorSet
import android.animation.ObjectAnimator.ofInt
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.annotation.Keep
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomNavigationBar

/**
 * Created by abhisheksahu on 23/12/2019
 * Copyright (c) 2019 Zomato Media Pvt. Ltd.
 */
class BottomNavigationBarIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bottomNavigationBarViewId: Int
    private var tabViewList: MutableList<BottomNavigationBar.TabView>? = mutableListOf()

    private var rect = Rect()
    private val backgroundDrawable: Drawable

    private var indicatorPadding = 0

    private var index = 0
    private var animator: AnimatorSet? = null

    init {
        if (attrs == null) {
            bottomNavigationBarViewId = NO_ID
            backgroundDrawable = ColorDrawable(Color.TRANSPARENT)
        } else {
            with(context.obtainStyledAttributes(attrs, R.styleable.BottomNavigationBarIndicator)) {
                bottomNavigationBarViewId = getResourceId(R.styleable.BottomNavigationBarIndicator_targetBottomNavigation, NO_ID)
                val clipableId = getResourceId(R.styleable.BottomNavigationBarIndicator_clipableBackground, NO_ID)
                backgroundDrawable = if (clipableId == NO_ID) {
                    ColorDrawable(Color.BLACK)
                } else {
                    ColorDrawable(getColor(R.styleable.BottomNavigationBarIndicator_clipableBackground, Color.BLACK))
                }
                val indicatorPaddingId = getResourceId(R.styleable.BottomNavigationBarIndicator_indicatorPadding, NO_ID)
                indicatorPadding = if (indicatorPaddingId == NO_ID) {
                    0
                } else {
                    getDimensionPixelOffset(R.styleable.BottomNavigationBarIndicator_indicatorPadding, 0)
                }
                recycle()
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (bottomNavigationBarViewId == NO_ID) return attachedError("invalid target id $bottomNavigationBarViewId, did you set the app:targetBottomNavigation attribute?")
        val parentView = parent as? View ?: return attachedError("Impossible to find the view using $parent")
        val bottomNavigationBar = parentView.findViewById<View?>(bottomNavigationBarViewId)
        if (bottomNavigationBar !is BottomNavigationBar) return attachedError("Invalid view $bottomNavigationBar, the app:targetBottomNavigation has to be n BottomNavigationBar")

        addTabViews(bottomNavigationBar)
        elevation = bottomNavigationBar.elevation

        bottomNavigationBar.addOnTabSelectedListener(object : BottomNavigationBar.OnTabSelectedListener {
            override fun onTabSelected(position: Int, tabId: String?) {
                addTabViews(bottomNavigationBar)
                updateRectByIndex(position, true)
            }
        })
        post {
            updateRectByIndex(index, false)
        }
    }

    private fun addTabViews(bottomNavigationBar: BottomNavigationBar) {
        tabViewList?.clear()
        for (i in 0 until bottomNavigationBar.childCount) {
            val subView = bottomNavigationBar.getChildAt(i)
            if (subView is BottomNavigationBar.TabView) tabViewList?.add(subView)
        }
    }

    private fun attachedError(message: String) {
        Log.d("BottomNavigationIndi", message)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        tabViewList = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.clipRect(rect)
        backgroundDrawable.draw(canvas)
    }

    private fun updateRectByIndex(index: Int, animated: Boolean) {
        this.index = index

        tabViewList?.getOrNull(index)?.apply {
            var start = this.left
            var end = this.right

            start += indicatorPadding
            end -= indicatorPadding

            backgroundDrawable.setBounds(left, top, right, bottom)

            val newRect = Rect(start, 0, end, height)
            if (animated) startUpdateRectAnimation(newRect) else updateRect(newRect)
        }
    }

    private fun startUpdateRectAnimation(rect: Rect) {
        animator?.cancel()
        animator = AnimatorSet().also {
            it.playTogether(
                ofInt(this, "rectLeft", this.rect.left, rect.left),
                ofInt(this, "rectRight", this.rect.right, rect.right),
                ofInt(this, "rectTop", this.rect.top, rect.top),
                ofInt(this, "rectBottom", this.rect.bottom, rect.bottom)
            )
            it.interpolator = FastOutSlowInInterpolator()
            it.duration = resources.getInteger(android.R.integer.config_shortAnimTime).toLong()
            it.start()
        }
    }

    private fun updateRect(rect: Rect) {
        this.rect = rect
        postInvalidate()
    }

    @Keep
    fun setRectLeft(left: Int) = updateRect(rect.apply { this.left = left })

    @Keep
    fun setRectRight(right: Int) = updateRect(rect.apply { this.right = right })

    @Keep
    fun setRectTop(top: Int) = updateRect(rect.apply { this.top = top })

    @Keep
    fun setRectBottom(bottom: Int) = updateRect(rect.apply { this.bottom = bottom })
}
