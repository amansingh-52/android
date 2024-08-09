package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.utils.ColorUtil
import com.blinkit.blinkitCommonsKit.utils.hostapp.HostAppHelper
import com.grofers.customerapp.R
import com.grofers.customerapp.appupdate.InAppUpdateUtils
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingItem
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileSections
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.models.Section
import com.grofers.customerapp.ui.screens.profile.models.SideMenuData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.ITEM_DEV_OPTIONS
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.Utils.displayVersionName
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.isFeatureEnabled
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.utils.notNull

class ProfileData(val sections: List<ProfileSections>?) { companion object {

	const val ACTION_ITEMS = "action_items"

	private const val DEV_OPTIONS_TEXT = "Dev options"
	private const val BADGES_SECTION_HEADER_TEXT = "BADGES 2023"
	private const val COLLECTED_COUPONS_TEXT = "COLLECTED COUPONS"

	fun create(data: SideMenuData, remoteConfigUtils: RemoteConfigUtils): ProfileData {
		val sections = ArrayList<ProfileSections>()

		val isInternationalUserFlowEnabled = UserDetailsHelper.isInternationalUserFlowEnabled()

		val updatedData = updateSideMenuData(data, remoteConfigUtils, isInternationalUserFlowEnabled)

		if (isInternationalUserFlowEnabled.not()) {
			updatedData.actionBarItems?.apply {
				sections.add(getActionItems(this))
			}
		}
		updatedData.sections?.apply {
			sections.addAll(getSections(this))
		}
		updatedData.bottomSections?.apply {
			sections.addAll(getSections(this, true))
		}
		return ProfileData(sections)
	}

	private fun updateSideMenuData(
		data: SideMenuData, remoteConfigUtils: RemoteConfigUtils, isInternationalUserFlowEnabled: Boolean
	): SideMenuData {
		data.sections?.forEach { section ->
			section.items = section.items?.mapNotNull { item ->
				when (item.title?.text) {
					ProfileFragment.ITEM_APP_UPDATE_AVAILABLE -> {
						if (isAppUpdateAvailable() && remoteConfigUtils.showInAppUpdate == true) item.apply {
							tag?.tagText?.text = InAppUpdateUtils.availableAppVersionCode?.displayVersionName()
						} else null
					}
					ProfileFragment.COLLECTED_COUPONS -> {
						item.takeIf { isCouponsSectionEnabled() }
					}
					else -> item
				}
			}
		}
		data.bottomSections?.forEach { section ->
			section.items = section.items?.mapNotNull { item ->
				when (item.title?.text) {
					ProfileFragment.ACCOUNT_PRIVACY -> {
						if (remoteConfigUtils.showAccountPrivacy == true) {
							item
						} else null
					}
					ProfileFragment.ITEM_RATE_US -> {
						if (remoteConfigUtils.showAppRating == true) item else null
					}
					ProfileFragment.ITEM_FEEDING_INDIA_RECEIPT -> {
						item.takeIf { isInternationalUserFlowEnabled.not() }
					}
					ProfileFragment.ITEM_NOTIFICATION_PREFERENCES -> {
						item.takeIf { isInternationalUserFlowEnabled.not() }
					}
					ProfileFragment.ITEM_SUPPORT -> {
						item.takeIf { isInternationalUserFlowEnabled }
					}
					else -> item
				}
			}
		}
		return data.copy(sections = data.sections?.filterNot {
			it.title?.text == BADGES_SECTION_HEADER_TEXT && isBadgesDisabled()
		})
	}

	private fun getActionItems(data: List<ActionBarItemData>): ProfileSections =
		if (LoginSignUpUtils.isUserLoggedIn()) ProfileSections(
			ACTION_ITEMS, ActionItemsBarData(data, bgColor = ColorUtil.getHexFromColorRes(R.color.lemon))
		) else ProfileSections(
			ACTION_ITEMS, ActionItemsBarData(data, bgColor = ColorUtil.getHexFromColorRes(R.color.sushi_grey_100))
		)

	private fun getSections(sections: List<Section>, addDevOptions: Boolean = false): List<ProfileSections> {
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
				section.items?.mapTo(items) {
					ProfileListingItem(
						it.iconData, it.title, it.tag, it.deeplink, it.clickAction, it.rightIcon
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

	private fun isAppUpdateAvailable() = InAppUpdateUtils.availableAppVersionCode != null

	private fun isBadgesDisabled() =
		ConfigCall.primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.SHOW_BADGES).not()

	private fun isCouponsSectionEnabled() =
		ConfigCall.primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.SCRATCH_CARD)
}
}
