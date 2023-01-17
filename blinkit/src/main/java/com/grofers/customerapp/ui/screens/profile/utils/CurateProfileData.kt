package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.configcall.ConfigCall.SHOW_FAVOURITES
import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.ITEM_YOUR_FAVOURITE
import com.grofers.customerapp.ui.screens.profile.views.ProfileFragment.Companion.TITLE_YOUR_INFORMATION
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class CurateProfileData {
    companion object {
        private val featureListToCheck = listOf(SHOW_FAVOURITES)
        private const val FAVOURITE_DEEPLINK = "grofers://collection-products?collection_id=my_list&my_list_variation=favourites"
    }

    fun curateData(profileData: ProfileData): MutableList<UniversalRvData> {
        val result = ArrayList<UniversalRvData>()
        profileData ?: return result
        profileData.sections?.forEachIndexed { index, sections ->
            val data = sections.data
            when (data) {
                is ActionItemsBarData -> {
                    result.add(data)
                }

                is ProfileListingSectionData -> {
                    result.add(getSectionHeading(data.title))
                    result.addAll(data.items.map {
                        TextListingData(
                            TextData(it.title?.text),
                            it.icon,
                            it.tag,
                            ActionItemData(actionData = BlinkitDeeplinkActionData(it.deeplink)),
                            null
                        )
                    })
                    //TODO: REMOVE THIS ONCE PROFILE IS BE DRIVEN
                    if(data.title?.text == TITLE_YOUR_INFORMATION) {
                        getTextListingData()?.let {
                            result.addAll(it)
                        }
                    }
                }

                is ProfileTagSection -> {
                    result.add(
                        TextTagItemData(
                            data.title,
                            data.tagData,
                            null,
                            data.icon,
                            null,
                            data.ratingSnippetItemData
                        )
                    )
                }

                is ProfileBottomSection -> {
                    result.addAll(data.items.mapIndexed { index, item ->
                        TextListingData(
                            TextData(item.title?.text),
                            null,
                            null,
                            null,
                            null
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
                    ZTextViewType.MEDIUM_300,
                    data,
                    textColorRes = R.color.sushi_grey_600
                ),
            )
        )
    }
}