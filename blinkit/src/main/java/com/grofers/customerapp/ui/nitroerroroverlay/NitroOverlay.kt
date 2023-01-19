package com.grofers.customerapp.ui.nitroerroroverlay

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.FrameLayout
import androidx.annotation.AttrRes
import androidx.annotation.StyleRes
import androidx.core.view.ViewCompat
import com.blinkit.blinkitCommonsKit.utils.ViewUtils
import com.blinkit.blinkitCommonsKit.utils.ViewUtils.getFullScreenHeight
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.NitroOverlayBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData.Companion.UNSET_VALUE
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.NoContentView
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.molecules.ShimmerChildView
import com.zomato.ui.atomiclib.molecules.ShimmerView
import com.zomato.ui.atomiclib.utils.getColorFromAttr
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class NitroOverlay<T : NitroOverlayData> @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = UNSET_VALUE,
    @StyleRes defStyleRes: Int = UNSET_VALUE,
) : FrameLayout(context, attrs, defStyleAttr, defStyleRes), ItemViewModelInterface<T> {

    private var shimmerView: ShimmerView? = null

    private var noContentView: NoContentView? = null

    var data: T? = null

    @OverlaySizeType
    private var overlaySizeType: Int = UNSET_VALUE

    constructor(context: Context, @OverlaySizeType overlaySizeType: Int) : this(context) {
        this.overlaySizeType = overlaySizeType
        setupViewSize()
    }

    init {
        setOnClickListener { }
        attrs?.let { getAttributesFromXml(it) }
        setupViewSize()
    }

    private val binding = NitroOverlayBinding.inflate(LayoutInflater.from(context), this)

    override fun setItem(item_T: T) {
        this.data = item_T
        notifyDataChanged()
    }

    private fun getAttributesFromXml(attrs: AttributeSet) {
        val styleAttrs = context.obtainStyledAttributes(attrs, R.styleable.NitroOverlay)
        overlaySizeType = styleAttrs.getInt(
            R.styleable.NitroOverlay_overlay_size_type,
            OverlaySizeType.RECYCLER_VIEW_ITEM
        )
        setBackgroundColor(
            styleAttrs.getInt(
                R.styleable.NitroOverlay_background_color,
                context.getColorFromAttr(android.R.attr.windowBackground)
            )
        )
        styleAttrs.recycle()
    }

    private fun setupViewSize() {
        if (ViewCompat.isLaidOut(this)) {
            continueViewResizing()
        } else {
            viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    viewTreeObserver.removeOnGlobalLayoutListener(this)
                    if (measuredWidth > 0 && measuredHeight > 0) {
                        continueViewResizing()
                    }
                }
            })
        }
    }

    private fun continueViewResizing() {
        val viewRect = Rect()
        getGlobalVisibleRect(viewRect)
        val viewHeight: Int = SCREEN_HEIGHT - viewRect.top

        val rootLayoutParams = layoutParams
        if (rootLayoutParams != null) {
            when (overlaySizeType) {
                OverlaySizeType.FULL_SCREEN ->
                    rootLayoutParams.height = viewHeight
                OverlaySizeType.FULL_SCREEN_WITH_PADDING ->
                    rootLayoutParams.height =
                        viewHeight + ResourceUtils.getDimensionPixelOffset(R.dimen.size_60)
                OverlaySizeType.FULL_SCREEN_NO_BOUNDS ->
                    rootLayoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                OverlaySizeType.RECYCLER_VIEW_ITEM, OverlaySizeType.RECYCLER_VIEW_ITEM_FILL ->
                    rootLayoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                OverlaySizeType.MINI ->
                    rootLayoutParams.height = DEFAULT_SMALL_HEIGHT
                OverlaySizeType.FULL_SCREEN_WITH_STATUS_BAR -> rootLayoutParams.height =
                    getFullScreenHeight(context)
            }
        }
        layoutParams = rootLayoutParams

        var progressBarSize =
            ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_mini)
        when (data?.progressBarSizeType) {
            ProgressBarSizeType.MINI -> progressBarSize =
                ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_mini)
            ProgressBarSizeType.DEFAULT -> progressBarSize =
                ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_default)
        }

        val progressBarParams = binding.progressBar.layoutParams as LayoutParams
        progressBarParams.width = progressBarSize
        progressBarParams.height = progressBarSize
        progressBarParams.gravity = Gravity.CENTER
        progressBarParams.topMargin = DEFAULT_PADDING
        progressBarParams.bottomMargin = DEFAULT_PADDING
        binding.progressBar.layoutParams = progressBarParams
    }

    private fun notifyDataChanged() {
        data?.let {
            if (!it.isNcv()) {
                freeNcvMemory()
            }
            if (it.overlayType == OverlayType.NONE) {
                visibility = GONE
                return
            }
            visibility = VISIBLE
            data?.backgroundColor?.let { bgColor -> setBackgroundColor(bgColor) }

            when {
                it.isNcv() -> inflateOrNotifyNCV()
                it.isShimmerView() -> inflateOrNotifyShimmer()
                else -> notifyViews()
            }
        } ?: run {
            freeNcvMemory()
            visibility = GONE
        }
    }

    private fun freeNcvMemory() {
        noContentView?.freeMemory()
    }

    private fun inflateOrNotifyShimmer() {
        if (shimmerView == null) {
            binding.viewStubShimmer.setOnInflateListener { _, inflated ->
                shimmerView = inflated as ShimmerView
                notifyViews()
            }
            binding.viewStubShimmer.inflate()
        } else {
            notifyViews()
        }
    }

    private fun inflateOrNotifyNCV() {
        if (noContentView == null) {
            binding.viewStubNcv.setOnInflateListener { _, inflated ->
                noContentView = inflated as NoContentView
                notifyViews()
            }
            binding.viewStubNcv.inflate()
        } else {
            notifyViews()
        }
    }

    private fun notifyViews() {
        data?.overlaySizeType?.let { overlaySizeType = it }
        setupViews()
        setupViewSize()
    }

    private fun setupViews() {
        notifyProgressLayout()
        notifyShimmerLayout()
        notifyNcvLayout()
    }

    private fun notifyProgressLayout() {
        data?.backgroundColor?.let { bgColor -> binding.root.setBackgroundColor(bgColor) }
        binding.progressBar.visibility = if (data?.isProgressView() == true) VISIBLE else GONE
    }

    private fun notifyShimmerLayout() {
        shimmerView?.let {
            data?.let { data ->
                if (data.isShimmerView()) {
                    if (data.forceStopShimmer) {
                        it.setAutoStart(false)
                        it.stopShimmerAnimation()
                    } else {
                        it.setAutoStart(true)
                    }
                    it.visibility = VISIBLE
                    if (data.shimmerColor != UNSET_VALUE) {
                        it.setShimmerColor(data.shimmerColor)
                    }
                    data.backgroundColor.let { bgColor -> it.setBackgroundColor(bgColor) }
                    it.setShimmerLayout(data.shimmerLayoutID)
                    val shimmerChildTextViewArray = data.shimmerPhrasesResourceId
                    if (shimmerChildTextViewArray != UNSET_VALUE) {
                        it.setShimmerChildTextViewArray(
                            shimmerChildTextViewArray,
                            R.id.title
                        )
                    } else {
                        val shimmerChildPhrasesArray = data.shimmerPhrasesArray
                        if (shimmerChildPhrasesArray != null) {
                            it.setShimmerChildTextViewArray(
                                shimmerChildPhrasesArray,
                                R.id.title
                            )
                        }
                    }
                    if (data.shimmerChildViewColor != UNSET_VALUE) {
                        setShimmerChildViewBgColor(it, data.shimmerChildViewColor)
                    }
                } else {
                    it.visibility = GONE
                }
            } ?: run {
                it.visibility = GONE
                it.stopShimmerAnimation()
            }
        }
    }

    private fun setShimmerChildViewBgColor(viewGroup: ViewGroup?, bgColor: Int) {
        if (viewGroup != null) {
            for (i in 0 until viewGroup.childCount) {
                val view = viewGroup.getChildAt(i)
                if (view != null) {
                    if (view is ShimmerChildView) {
                        view.setBackgroundColor(bgColor)
                    } else if (view is ViewGroup) {
                        setShimmerChildViewBgColor(view, bgColor)
                    }
                }
            }
        }
    }

    private fun notifyNcvLayout() {
        noContentView?.let {
            data?.let { data ->
                if (data.isNcv()) {
                    it.visibility = View.VISIBLE
                    setBackgroundColor(data.backgroundColor)
                    it.setItem(data.ncvData)
                    it.setSolidButtonClickListener(data.ncvSolidButtonRefreshClickListener)
                    it.setTextButtonClickListener(data.ncvTextButtonRefreshClickListener)
                } else {
                    it.visibility = View.GONE
                }
            } ?: run {
                it.visibility = View.GONE
            }
        }
    }

    companion object {
        private val DEFAULT_SMALL_HEIGHT =
            2 * ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_dummy_bottom_space)

        private val DEFAULT_PADDING = ResourceUtils.getDimensionPixelOffset(R.dimen.size_48)

        private val SCREEN_HEIGHT = ViewUtils.screenHeight
    }
}