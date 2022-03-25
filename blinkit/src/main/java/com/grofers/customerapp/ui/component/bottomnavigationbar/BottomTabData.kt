package com.grofers.customerapp.ui.component.bottomnavigationbar

import androidx.annotation.ColorInt
import com.zomato.ui.atomiclib.data.TagData
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.data.text.TextData

class BottomTabData(
    val tabId: String,
    val trackId: String,
    val position: Int,
    var title: String,
    var rightTitle: TextData?,
    val activeIcon: String,
    val inactiveIcon: String,
    val contentDescription: String,
    @ColorInt val activeStateColor: Int,
    @ColorInt val inactiveStateColor: Int,
    val image: String?,
    val tag: TagData?,
    val lottieAnim: AnimationData? = null
) {

    interface Provider {
        fun getTabData(position: Int): BottomTabData?
        fun getShowPriorityTab(): Boolean?
    }

    interface TabAnimationLogicProvider {
        fun shouldShowTabAnimation(tabId: String?, animUrl: String?): Boolean
    }
}
