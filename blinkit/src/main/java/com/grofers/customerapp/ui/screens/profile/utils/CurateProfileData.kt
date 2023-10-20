package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateConfigData.Companion.getDefaultInAppUpdateConfigData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.InAppUpdateData.Companion.getInAppUpdateActionItem
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.SnackBarData
import com.blinkit.blinkitCommonsKit.models.LayoutConfig
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.configcall.ConfigCall.SHOW_FAVOURITES
import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingItem
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.ITEM_YOUR_FAVOURITE
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.TITLE_YOUR_INFORMATION
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.SnippetTrackingMeta
import com.grofers.quickdelivery.ui.UniversalTransformer
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.Border
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class CurateProfileData { companion object {

	private val featureListToCheck = listOf(SHOW_FAVOURITES)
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
						if (it.title?.text == ProfileFragment.ITEM_APP_UPDATE_AVAILABLE) {
							getInAppUpdateItem(it)
						} else {
							TextListingData(
								TextData(it.title?.text),
								it.icon,
								it.tag,
								ActionItemData(actionData = BlinkitDeeplinkActionData(it.deeplink)),
								null
							)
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
		featureListToCheck.forEach {
			val textList = mutableListOf<TextListingData>()
			if (ConfigCall.getAppPrimaryConfigData?.enabledFeatures?.contains(it) == true) {
				when (it) {
					SHOW_FAVOURITES -> {
						textList.add(
							TextListingData(
								TextData(ITEM_YOUR_FAVOURITE),
								IconData(ResourceUtils.getString(com.grofers.customerapp.R.string.qd_favourite_icon)),
								null,
								ActionItemData(actionData = BlinkitDeeplinkActionData(FAVOURITE_DEEPLINK)),
								null
							)
						)
					}
				}
			}
			return textList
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
		title = item.title, leftIconData = item.icon, titleTag = item.tag, border = Border(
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
}
