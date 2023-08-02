package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.R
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
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.ITEM_DEV_OPTIONS
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.notNull

class ProfileData(val sections: List<ProfileSections>?) { companion object {

	const val ACTION_ITEMS = "action_items"

	private const val DEV_OPTIONS_TEXT = "Dev options"

	fun create(data: SideMenuData): ProfileData {
		val sections = ArrayList<ProfileSections>()
		data.actionBarItems?.apply {
			sections.add(getActionItems(this))
		}
		data.sections?.apply {
			sections.addAll(getSections(this))
		}
		data.bottomSections?.apply {
			sections.addAll(getSections(this, true))
		}
		return ProfileData(sections)
	}

	fun getActionItems(data: List<ActionBarItemData>): ProfileSections {
		if (LoginSignUpUtils.isUserLoggedIn()) {
			return ProfileSections(
				ACTION_ITEMS, ActionItemsBarData(data, bgColor = "#EDF4FF")
			)
		}
		return ProfileSections(
			ACTION_ITEMS, ActionItemsBarData(data, bgColor = null)
		)
	}

	fun getSections(sections: List<Section>, addDevOptions: Boolean = false): List<ProfileSections> {
		val profileSections = ArrayList<ProfileSections>()
		sections.forEach { section ->
			if (section.items.isNullOrEmpty()) {
				section.title.notNull {
					profileSections.add(
						ProfileSections(
							"profile_tag", ProfileTagSection(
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
						it.iconData, it.title, it.tag, it.deeplink, it.clickAction
					).apply {
						trackingDataList = it.trackingDataList
						cleverTapTrackingDataList = it.cleverTapTrackingDataList
					}
				}
				getDevOptionsListingItem()?.takeIf { addDevOptions }?.let { items.add(it) }
				profileSections.add(
					ProfileSections(
						"section", ProfileListingSectionData(TextData(section.title?.text), items)
					)
				)
			}

		}
		return profileSections
	}

	private fun getDevOptionsListingItem(): ProfileListingItem? = takeIf { HostAppHelper.isLoggingEnabled() }?.let {
		ProfileListingItem(
			IconData(ResourceUtils.getString(R.string.qd_icon_font_logout)),
			TextData(DEV_OPTIONS_TEXT),
			null,
			null,
			ActionItemData(ITEM_DEV_OPTIONS)
		)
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
