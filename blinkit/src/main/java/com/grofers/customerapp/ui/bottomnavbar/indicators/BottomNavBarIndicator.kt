package com.grofers.customerapp.ui.bottomnavbar.indicators

import android.animation.AnimatorSet
import android.animation.ObjectAnimator.ofInt
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.View
import androidx.annotation.Keep
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.bottomnavbar.BottomNavBar
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabSelectedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.TabView
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.getSafely
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 04/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class BottomNavBarIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private val bottomNavBarViewId: Int
    
    private var tabViewList: MutableList<TabView>? = mutableListOf()
    
    private var rect = Rect()
    private val indicatorDrawable: GradientDrawable = GradientDrawable()
    
    private var indicatorPadding = 0
    
    private var index = 0
    private var animator: AnimatorSet? = null
    
    init {
        if (attrs == null) {
            bottomNavBarViewId = NO_ID
            indicatorDrawable.setColor(Color.TRANSPARENT)
        } else {
            with(context.obtainStyledAttributes(attrs, R.styleable.BottomNavBarIndicator)) {
                bottomNavBarViewId = getResourceId(
                    R.styleable.BottomNavBarIndicator_targetBottomNavBar,
                    NO_ID
                )
                
                val clippableId =
                    getResourceId(
                        R.styleable.BottomNavBarIndicator_clippableBackground,
                        NO_ID
                    )
                if (clippableId == NO_ID) {
                    indicatorDrawable.setColor(
                        ContextCompat.getColor(context, R.color.GRC1)
                    )
                } else {
                    indicatorDrawable.setColor(
                        getColor(
                            clippableId,
                            ContextCompat.getColor(context, R.color.GRC1)
                        )
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    indicatorDrawable.thickness =
                        context.resources.getDimensionPixelOffset(R.dimen.margin_4)
                }

                val indicatorPaddingId =
                    getResourceId(R.styleable.BottomNavBarIndicator_indicatorPadding, NO_ID)
                indicatorPadding = if (indicatorPaddingId == NO_ID) {
                    0
                } else {
                    getDimensionPixelOffset(
                        R.styleable.BottomNavBarIndicator_indicatorPadding,
                        0
                    )
                }
                
                recycle()
            }
        }
    }
    
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        
        if (bottomNavBarViewId == NO_ID) return Timber.d("invalid target id $bottomNavBarViewId, did you set the app:targetBottomNavBar attribute?")
        
        val parentView =
            parent as? View ?: return Timber.d("Impossible to find the view using $parent")
        
        val bottomNavBar = parentView.findViewById<View?>(bottomNavBarViewId)
        if (bottomNavBar !is BottomNavBar) return Timber.d("Invalid view $bottomNavBar, the app:targetBottomNavBar has to be of type BottomNavBar")
        
        addTabViews(bottomNavBar)
        
        elevation = bottomNavBar.elevation + 2
        
        bottomNavBar.addOnTabSelectedListener(
            object : OnTabSelectedListener {
                override fun onTabSelected(tabData: BottomTabData?) {
                    tabData?.let {
                        addTabViews(bottomNavBar)
                        updateRectByIndex(it.position, true)
                    }
                }
            })
        
        post {
            updateRectByIndex(index, false)
        }
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        tabViewList = null
    }
    
    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        canvas?.let {
            it.clipRect(rect)
            indicatorDrawable.draw(it)
        }
    }
    
    private fun setIndicatorDrawableCorner(
        topLeftRadius: Float = 0f,
        topRightRadius: Float = 0f,
        bottomRightRadius: Float = 0f,
        bottomLeftRadius: Float = 0f,
    ) {
        indicatorDrawable.cornerRadii = floatArrayOf(
            topLeftRadius, topLeftRadius, topRightRadius, topRightRadius,
            bottomRightRadius, bottomRightRadius, bottomLeftRadius, bottomLeftRadius
        )
    }
    
    private fun setDrawableCorners(position: Int) {
        val radius =
            ResourceUtils.getDimensionPixelOffset(com.zomato.ui.atomiclib.R.dimen.sushi_spacing_nano)
                .toFloat()
        
        val tabListSize = tabViewList?.size
        when (position) {
            0 -> setIndicatorDrawableCorner(bottomRightRadius = radius)
            tabListSize -> setIndicatorDrawableCorner(bottomLeftRadius = radius)
            else -> setIndicatorDrawableCorner(
                bottomLeftRadius = radius,
                bottomRightRadius = radius
            )
        }
    }
    
    private fun addTabViews(bottomNavBar: BottomNavBar) {
        tabViewList?.clear()
        
        bottomNavBar.children.forEach { child ->
            if (child is TabView) tabViewList?.add(child)
        }
    }
    
    private fun updateRectByIndex(index: Int, animated: Boolean) {
        this.index = index
        
        tabViewList?.getSafely(index)?.apply {
            indicatorDrawable.setBounds(left, top, right, bottom)
            
            setDrawableCorners(index)
            
            val newRect = Rect(left + indicatorPadding, 0, right - indicatorPadding, height)
            if (animated) startUpdateRectAnimation(newRect) else updateRect(newRect)
        }
    }
    
    private fun updateRect(rect: Rect) {
        this.rect = rect
        postInvalidate()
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
    
    @Keep
    fun setRectLeft(left: Int) = updateRect(rect.apply { this.left = left })
    
    @Keep
    fun setRectRight(right: Int) = updateRect(rect.apply { this.right = right })
    
    @Keep
    fun setRectTop(top: Int) = updateRect(rect.apply { this.top = top })
    
    @Keep
    fun setRectBottom(bottom: Int) = updateRect(rect.apply { this.bottom = bottom })
}
