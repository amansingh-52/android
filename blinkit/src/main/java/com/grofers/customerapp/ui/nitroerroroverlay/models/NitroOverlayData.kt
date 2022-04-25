package com.grofers.customerapp.ui.nitroerroroverlay.models

import androidx.annotation.ArrayRes
import androidx.annotation.LayoutRes
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
data class NitroOverlayData(
    @OverlayType
    var overlayType: Int = OverlayType.NONE,
    
    @OverlaySizeType
    var overlaySizeType: Int = OverlaySizeType.RECYCLER_VIEW_ITEM,
    
    @ProgressBarSizeType
    var progressBarSizeType: Int = ProgressBarSizeType.MINI,
    
    var ncvData: NoContentViewData = NoContentViewData(),
    
    var ncvSolidButtonRefreshClickListener: OnButtonClickListener? = null,

    var ncvTextButtonRefreshClickListener: OnButtonClickListener? = null,

    var backgroundColor: Int = ResourceUtils.getColor(R.color.white),
    
    @LayoutRes
    var shimmerLayoutID: Int = 0,
    
    @ArrayRes
    var shimmerPhrasesResourceId: Int = UNSET_VALUE,
    var shimmerPhrasesArray: List<String>? = null,
    
    var shimmerColor: Int = UNSET_VALUE,
    var shimmerChildViewColor: Int = UNSET_VALUE,
    var forceStopShimmer: Boolean = true
) {
    @NoContentViewType
    var ncvType: Int = ncvData.ncvType
        set(value) {
            field = value
            ncvData = NoContentViewData(field)
        }
    
    fun isShimmerView(): Boolean = overlayType == OverlayType.SHIMMER_VIEW
    
    fun isNcv(): Boolean = overlayType == OverlayType.NO_CONTENT_VIEW
    
    fun isProgressView(): Boolean = overlayType == OverlayType.PROGRESS_VIEW
    
    companion object {
        var UNSET_VALUE: Int = 0
    }
}
