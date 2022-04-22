package com.grofers.customerapp.ui.screens.profile.utils

import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSectionItem
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingItem
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileSections
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.models.Section
import com.grofers.customerapp.ui.screens.profile.models.SideBarItem
import com.grofers.customerapp.ui.screens.profile.models.SideMenuData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.notNull

class ProfileData(val sections: List<ProfileSections>?) {
    companion object {

        const val ACTION_ITEMS = "action_items"

        fun create(data: SideMenuData): ProfileData {
            val sections = ArrayList<ProfileSections>()
            data.actionBarItems?.apply {
                sections.add(getActionItems(this))
            }
            data.sections?.apply {
                sections.addAll(getSections(this))
            }
            data.bottomSections?.apply {
                sections.addAll(getSections(this))
            }
            return ProfileData(sections)
        }

        fun getActionItems(data: List<ActionBarItemData>): ProfileSections {
            if (LoginSignUpUtils.isUserLoggedIn()) {
                return ProfileSections(
                    ACTION_ITEMS,
                    ActionItemsBarData(data, bgColor = "#EDF4FF")
                )
            }
            return return ProfileSections(
                ACTION_ITEMS,
                ActionItemsBarData(data, bgColor = null)
            )
        }

        fun getSections(sections: List<Section>): List<ProfileSections> {
            val profileSections = ArrayList<ProfileSections>()
            sections.forEach { section ->
                if (section.items.isNullOrEmpty()) {
                    section.title.notNull {
                        profileSections.add(
                            ProfileSections(
                                "profile_tag",
                                ProfileTagSection(
                                    section.icon,
                                    TextData(it.text),
                                    section.tagData,
                                    section.clickAction,
                                    section.ratingSnippetItemData
                                )
                            )
                        )
                    }
                } else {
                    val items = mutableListOf<ProfileListingItem>()
                    section.items.mapTo(items) {
                        ProfileListingItem(
                            it.iconData,
                            it.title,
                            it.tag,
                            it.deeplink,
                            it.clickAction
                        ).apply {
                            trackingDataList = it.trackingDataList
                            cleverTapTrackingDataList = it.cleverTapTrackingDataList
                        }
                    }
                    profileSections.add(
                        ProfileSections(
                            "section",
                            ProfileListingSectionData(TextData(section.title?.text), items)
                        )
                    )
                }

            }
            return profileSections
        }

        fun getBottomSection(bottomSections: List<SideBarItem>): ProfileSections {
            val items = mutableListOf<ProfileBottomSectionItem>()
            bottomSections.mapTo(items) {
                ProfileBottomSectionItem(it.title, it.clickAction)
            }
            return ProfileSections("section", ProfileBottomSection(items))
        }
    }
}