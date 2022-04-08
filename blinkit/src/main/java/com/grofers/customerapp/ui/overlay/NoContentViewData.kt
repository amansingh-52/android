package com.grofers.customerapp.ui.overlay

import com.zomato.android.zcommons.R
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.INVALID_INT

open class NoContentViewData(
    @NoContentView.NoContentViewType
    var noContentViewType: Int = NoContentView.DEFAULT,
    var defaultImageDrawableReference: Int = INVALID_INT,
    var defaultIconfontReference: Int = INVALID_INT,
    var defaultMessageReference: String? = null,
    var defaultTitleReference: String? = null,
    var buttonText: String? = null,
    var buttonVisiblity: Boolean = false,
   // var topPadding: Int = AtomicUiKit.getDimensionPixelOffset(R.dimen.no_content_top_padding)
) {

    constructor(noContentViewType: Int) : this() {
        this.noContentViewType = noContentViewType
    }

    fun setDefaultTitleReference(resourceId: Int) {
        defaultTitleReference =
            if (resourceId != INVALID_INT) AtomicUiKit.getString(resourceId) else ""
    }

    fun setDefaultMessageReference(resourceId: Int) {
        defaultMessageReference =
            if (resourceId != INVALID_INT) AtomicUiKit.getString(resourceId) else ""
    }
}