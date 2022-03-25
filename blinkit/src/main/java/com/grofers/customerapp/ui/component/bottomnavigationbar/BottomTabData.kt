package com.grofers.customerapp.ui.component.bottomnavigationbar

import androidx.annotation.ColorInt
import com.grofers.customerapp.ui.screens.home.BottomBarConfigData
import com.zomato.ui.atomiclib.data.TagData
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.data.text.TextData

class BottomTabData(
    val tabId: String,
    val position: Int,
    var title: String,
    var rightTitle: TextData?,
    val activeIcon: String,
    val inactiveIcon: String,
    val contentDescription: String,
    @ColorInt val activeStateColor: Int,
    @ColorInt val inactiveStateColor: Int,
    val lottieAnim: AnimationData? = null,
    val deeplink: String? = null
) {

    interface Provider {
        fun getTabData(position: Int): BottomTabData?
        fun getShowPriorityTab(): Boolean?
    }

    interface TabAnimationLogicProvider {
        fun shouldShowTabAnimation(tabId: String?, animUrl: String?): Boolean
    }
    companion object {
        fun getFromNetworkData(data: BottomBarConfigData,position: Int): BottomTabData {
            return BottomTabData(
                data.route ?: "",
                position,
                data.text ?: "",
                null,
                data.icon ?: "",
                "",
                "",
                0,
                0,
                AnimationData(
                    data.animation
                ),
                data.data?.deeplink
            )
        }
    }
}
