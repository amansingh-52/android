package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextItemData
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class CurateProfileData {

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