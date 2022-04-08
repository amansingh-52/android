package com.grofers.customerapp.ui.overlay

import androidx.annotation.ArrayRes
import androidx.annotation.LayoutRes
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener


data class NitroOverlayData(

    var ncvRefreshClickListener: OnButtonClickListener? = null,

    @NitroOverlayType.OverlaySizeType
    var sizeType: Int = NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM,

    @NitroOverlayType.ProgressBarType
    var progressBarType: Int = NitroOverlayType.ProgressBarType.MINI,

    @NitroOverlayType.OverlayType
    var overlayType: Int = NitroOverlayType.OverlayType.NONE,
    var backgroundColor: Int = ResourceUtils.getColor(R.color.white),
    var shimmerColor: Int = UNSET_VALUE,
    var shimmerChildViewColor: Int = UNSET_VALUE,

    @LayoutRes
    var shimmerLayoutID: Int = 0,

    @ArrayRes
    var shimmerPhrasesResourceId: Int = UNSET_VALUE,

    var shimmerPhrasesArray: List<String>? = null,

    var isShimmerDark: Boolean = false,

    var noContentViewData: NoContentViewData = NoContentViewData(NoContentView.TYPE_SOMETHING_WRONG),

    @NoContentView.NoContentViewType
    var ncvType: Int = noContentViewData.noContentViewType
) {

    fun isShowShimmerView(): Boolean {
        return overlayType == NitroOverlayType.OverlayType.SHIMMER
    }

    fun isShowNcv(): Boolean {
        return overlayType == NitroOverlayType.OverlayType.NO_CONTENT_VIEW
    }

    fun isShowProgressView(): Boolean {
        return overlayType == NitroOverlayType.OverlayType.PROGRESS_VIEW
    }

    companion object {
        var UNSET_VALUE: Int = 0
    }
}