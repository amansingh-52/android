package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.screens.profile.models.SectionData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData

data class ActionItemsBarData(
    val actionItemsData: List<ActionBarItemData>? = null,
    val layoutConfigData: LayoutConfigData? = null,
    val bgColor: String? = null,
) : SectionData, UniversalRvData

data class ActionBarItemData(
    @Expose
    @SerializedName("title")
    val title: TextData? = null,
    @Expose
    @SerializedName("click_action")
    val clickAction: ActionItemData? = null,
    @Expose
    @SerializedName("icon")
    val icon: IconData? = null,
    // @Expose
//    @SerializedName("notification_badge")
//    val notificationBadge: NotificationBadgeData?
)