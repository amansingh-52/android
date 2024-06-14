package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData.Companion.getDefaultInAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData.Companion.getInAppUpdateActionItem
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.SnackBarData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateViewVisibilityData
import com.blinkit.blinkitCommonsKit.base.data.UpdaterDataType
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.models.LayoutConfig
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType.RIPPLE
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.LeftImageTag
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.blinkit.blinkitCommonsKit.ui.spacing.SnippetLayoutConfig
import com.blinkit.blinkitCommonsKit.utils.Alignment
import com.blinkit.blinkitCommonsKit.utils.ViewType
import com.blinkit.blinkitCommonsKit.utils.Visibility
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.updater.payloads.UpdatePartialSnippetData
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingItem
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.ITEM_YOUR_FAVOURITE
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.TITLE_YOUR_INFORMATION
import com.grofers.quickdelivery.base.action.blinkitaction.SaveKeyValueActionData
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.SnippetTrackingMeta
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.isFeatureEnabled
import com.grofers.quickdelivery.ui.UniversalTransformer
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.annotations.TagType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.Border
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class CurateProfileData { companion object {

	private const val FAVOURITE_DEEPLINK =
		"grofers://collection-products?collection_id=my_list&my_list_variation=favourites&requires_login=true"
}

	fun curateData(profileData: ProfileData): MutableList<UniversalRvData> {
		val result = ArrayList<UniversalRvData>()
		profileData.sections?.forEachIndexed { _, sections ->
			when (val data = sections.data) {
				is ActionItemsBarData -> {
					result.add(data)
				}

				is ProfileListingSectionData -> {
					data.title?.text?.let {
						result.add(getSectionHeading(data.title))
					}
					result.addAll(data.items.map {
						when (it.title?.text) {
							ProfileFragment.ITEM_APP_UPDATE_AVAILABLE -> {
								getInAppUpdateItem(it)
							}
							ProfileFragment.COLLECTED_COUPONS -> {
								getCollectedCouponItem(it)
							}
							else -> {
								TextListingData(
									TextData(it.title?.text),
									it.icon,
									it.tag,
									ActionItemData(actionData = BlinkitDeeplinkActionData(it.deeplink)),
									null
								)
							}
						}

					})
					//TODO: REMOVE THIS ONCE PROFILE IS BE DRIVEN
					if (data.title?.text == TITLE_YOUR_INFORMATION) {
						getTextListingData()?.let {
							result.addAll(it)
						}
					}
				}

				is ProfileTagSection -> {
					result.add(
						TextTagItemData(
							data.title, data.tagData, null, data.icon, null, data.ratingSnippetItemData
						)
					)
				}

				is ProfileBottomSection -> {
					result.addAll(data.items.mapIndexed { index, item ->
						TextListingData(
							TextData(item.title?.text), null, null, null, null
						)
					})
				}
			}
		}
		result.add(
			ProfileFooterData(
				nameData = TextData("v${BuildConfig.VERSION_NAME}"), null, null
			)
		)
		return result
	}

	private fun getTextListingData(): Collection<UniversalRvData>? {
		if (ConfigCall.primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.SHOW_FAVOURITES)) {
			return listOf(
				TextListingData(
					TextData(ITEM_YOUR_FAVOURITE),
					IconData(ResourceUtils.getString(com.grofers.customerapp.R.string.qd_favourite_icon)),
					null,
					ActionItemData(actionData = BlinkitDeeplinkActionData(FAVOURITE_DEEPLINK)),
					null
				)
			)
		}

		return null
	}

	private fun getSectionHeading(data: TextData?): ZTextViewItemRendererData {
		return ZTextViewItemRendererData(
			ZTextItemData(
				textData = ZTextData.create(
					ZTextViewType.MEDIUM_300, data, textColorRes = R.color.sushi_grey_600
				),
			)
		)
	}

	private fun getInAppUpdateItem(item: ProfileListingItem) = CrystalSnippetDataType6(
		title = item.title, leftIconData = item.icon, titleTag = item.tag, snippetBorder = Border(
			colors = arrayListOf(ColorData(ColorName.GREY, VariationType.VARIATION_200)), width = 1f
		), corner = 12f, titleTagLayoutConfig = LayoutConfig(
			marginLeft = 48
		), rightIconData = item.rightIcon, clickAction = getInAppUpdateActionItem(
			inAppUpdateData = InAppUpdateData(
				config = getDefaultInAppUpdateConfigData(),
				source = ProfileFragment.APP_UPDATE_SOURCE_PROFILE,
				snackBarData = SnackBarData.getDefaultSnackBarData()
			)
		)
	).apply {
		trackingDataList = UniversalTransformer.getTrackingDataList(
			SnippetTrackingMeta(
				BaseTrackingData(
					impressionMap = hashMapOf(Pair(Constants.EVENT_NAME, AnalyticsEvent.InAppUpdateWidgetShown.event)),
					commonAttributes = hashMapOf(
						Constants.AVAILABLE_UPDATE_VERSION to item.tag?.tagText?.text
					),
				)

			)
		)
	}

	private fun getCollectedCouponItem(item: ProfileListingItem) = CrystalSnippetDataType6(
		title = item.title,
		leftIconData = item.icon,
		titleTag = item.tag,
		corner = 12f,
		titleTagLayoutConfig = LayoutConfig(
			marginLeft = 48
		),
		leftImage = ImageData("", width = 8),
		leftImageTag = LeftImageTag(
			TextData(" "),
			ColorData(ColorName.RED, VariationType.VARIATION_500),
			Border(2f, arrayListOf(ColorData(ColorName.WHITE, VariationType.VARIATION_900)), 12f),
			TagType.ROUNDED,
			Alignment.TOP_RIGHT
		).takeIf {
			PreferencesManager.get(
				SharedPrefsKeys.HIGHLIGHT_COLLECTED_COUPONS,
				false.toString()
			) == true.toString()
		},
		rightIconData = item.rightIcon,
		clickAction = ActionItemData(actionData = BlinkitDeeplinkActionData(item.deeplink)),
		secondaryClickActions = listOf(
			ActionItemData(
				actionData = SaveKeyValueActionData(
					SharedPrefsKeys.HIGHLIGHT_COLLECTED_COUPONS, false
				)
			), ActionItemData(
				actionData = UpdatePartialSnippetData(
					UpdaterDataType.UPDATE_VIEW_VISIBILITY, updaterData = UpdateViewVisibilityData(
						Visibility.GONE, ViewType.LEFT_IMAGE_TAG, ProfileFragment.COLLECTED_COUPONS
					)
				)
			)
		),
		clickAnimation = RIPPLE,
		layoutConfig = SnippetLayoutConfig(padding = "12,12,12,12"),
		identificationData = IdentificationData(ProfileFragment.COLLECTED_COUPONS, null)
	)
}
