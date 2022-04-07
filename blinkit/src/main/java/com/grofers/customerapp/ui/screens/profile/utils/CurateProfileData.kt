package com.grofers.customerapp.ui.screens.profile.utils

import com.grofers.customerapp.ui.screens.profile.models.ProfileBottomSection
import com.grofers.customerapp.ui.screens.profile.models.ProfileListingSectionData
import com.grofers.customerapp.ui.screens.profile.models.ProfileTagSection
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.grofers.quickdelivery.base.action.blinkitaction.BlinkitDeeplinkActionData
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.data.text.ZTextRvData
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class CurateProfileData {

    fun curateData(profileData: ProfileData): List<out UniversalRvData> {
        val result = ArrayList<UniversalRvData>()
        profileData ?: return result
        profileData.sections?.forEachIndexed { index, sections ->
            val data = sections.data
            var separatorApply = false
            when (data) {
                is ActionItemsBarData -> {
                    separatorApply = true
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
                    separatorApply = true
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
                    separatorApply = true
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
            if (separatorApply) {
                result.add(
                    SnippetConfigSeparatorType(
                        SnippetConfigSeparatorType.LINE,
                        null,
                        null,
                        null,
                        null,
                        null
                    )
                )
            }
        }
        result.add(ProfileFooterData(
            nameData = TextData("v15.9.0"),null,null
        ))
        return result
    }

    private fun getSectionHeading(data: TextData?): ZTextRvData {
        return ZTextRvData(
            ZTextData.create(ZTextViewType.MEDIUM_300, data, textColorRes = R.color.sushi_grey_600),
            spacingConfiguration = null,
            shouldAddLetterSpacing = true
        )
    }
}