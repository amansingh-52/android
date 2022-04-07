package com.grofers.customerapp.ui.screens.profile.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.TagData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.snippets.BaseSnippetData
import com.zomato.ui.atomiclib.snippets.RatingSnippetItemData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import java.io.Serializable

data class ProfileResponse(
    @SerializedName("side_menu_data")
    @Expose
    var sideMenuData: SideMenuData? = null
) : Serializable

data class ProfileSections(
    val type: String? = null,
    val data: SectionData? = null
) : BaseSnippetData()

interface SectionData

data class SideMenuData(
    @SerializedName("sections")
    @Expose
    val sections: List<Section>?,
    @SerializedName("footer_data")
    @Expose
    val footerData: FooterData?,

    @SerializedName("action_bar_items")
    @Expose
    val actionBarItems: List<ActionBarItemData>?,

    @SerializedName("bottom_sections")
    @Expose
    val bottomSections: List<SideBarItem>?,

    @SerializedName("header_data")
    @Expose
    val headerData: HeaderData?,
    @SerializedName("postback_params")
    @Expose
    val postbackParams: String?
)
data class SideBarItem(
    @SerializedName("title")
    @Expose
    val title: TextData?,
    @SerializedName("tag")
    @Expose
    val tag: TagData?,
    @SerializedName("deeplink")
    @Expose
    val deeplink: String?,
    @SerializedName("click_action")
    @Expose
    val clickAction: ActionItemData?,
    @SerializedName("icon")
    @Expose
    val iconData: IconData?
) : BaseTrackingData()

data class Section(
    @SerializedName("type")
    @Expose
    val type: String?,
    @SerializedName("image")
    @Expose
    val image: ImageData?,
    @SerializedName("icon")
    @Expose
    val icon: IconData?,
    @SerializedName("title")
    @Expose
    val title: TextData?,
    @SerializedName("tag")
    @Expose
    val tagData: TagData?,
    @SerializedName("rating_snippet")
    @Expose
    val ratingSnippetItemData: RatingSnippetItemData? = null,
    @SerializedName("click_action")
    @Expose
    val clickAction: ActionItemData?,
    @SerializedName("items")
    @Expose
    val items: List<SideBarItem>?
) : BaseSnippetData()



data class FooterData(
    @SerializedName("items")
    @Expose
    val items: List<SideBarItem>?
)

data class HeaderData(
    @SerializedName("title")
    @Expose
    val title: TextData?,
    @SerializedName("subtitle")
    @Expose
    val subtitle: TextData?,
    @SerializedName("click_action")
    @Expose
    val clickAction: ActionItemData?,
    @SerializedName("image")
    @Expose
    val image: ImageData?,
    @SerializedName("right_icons")
    @Expose
    val icon: List<IconData>,
    @SerializedName("bottom_button")
    @Expose
    val bottomButton: ButtonData
)

data class ProfileTagSection(
    val icon: IconData?,
    val title: TextData?,
    val tagData: TagData?,
    val clickAction: ActionItemData?,
    val ratingSnippetItemData: RatingSnippetItemData?
) :
    SectionData

data class ProfileListingSectionData(
    val title: TextData?,
    val items: List<ProfileListingItem>
) : SectionData

data class ProfileListingItem(
    val icon: IconData?,
    val title: TextData?,
    val tag: TagData?,
    val deeplink: String?,
    val clickAction: ActionItemData?
) : BaseTrackingData()

// ZButtonItemData
data class ProfileBottomSection(val items: List<ProfileBottomSectionItem>) :
    SectionData

data class ProfileBottomSectionItem(val title: TextData?, val clickAction: ActionItemData?)
