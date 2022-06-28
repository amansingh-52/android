package com.grofers.customerapp.ui.screens.profile


import com.blinkit.blinkitCommonsKit.base.ui.layout.SpacingHelper
import com.grofers.customerapp.ui.screens.address.locationPicker.ZTextViewItemRendererData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData

class ProfileSpacingHelper(val adapter: UniversalAdapter) : SpacingHelper() {
    override fun shouldApplyOffset(position: Int): Boolean? {
        return when (adapter.getItem(position)) {
            is ActionItemsBarData -> true
            is SnippetConfigSeparatorType -> true
            is TextListingData -> true
            is TextTagItemData -> true
            is ZTextViewItemRendererData -> true
            else -> super.shouldApplyOffset(position)
        }
    }

    override fun shouldApplyTopPadding(position: Int): Boolean? {
        return when (adapter.getItem(position)) {
            is SnippetConfigSeparatorType -> true
            is TextListingData -> true
            is TextTagItemData -> true
            is ZTextViewItemRendererData -> true
            is ProfileFooterData -> true
            is ActionItemsBarData -> true
            else -> super.shouldApplyTopPadding(position)
        }
    }

    override fun shouldApplyBottomPadding(position: Int): Boolean? {
        return when (adapter.getItem(position)) {
            is SnippetConfigSeparatorType -> true
            is TextListingData -> true
            is TextTagItemData -> true
            is ZTextViewItemRendererData -> true
            else -> super.shouldApplyBottomPadding(position)
        }
    }

    override fun getBetweenSpacing(position: Int): Int? {
        return when (adapter.getItem(position)) {
            is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
            is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            is ActionItemsBarData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            else -> super.getBetweenSpacing(position)
        }
    }

    override fun getConditionalBottomSpacing(position: Int): Int? {
        return when (adapter.getItem(position)) {
            is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_macro)
            else -> super.getConditionalBottomSpacing(position)
        }
    }

    override fun getConditionalTopSpacing(position: Int): Int? {
        return when (adapter.getItem(position)) {
            is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
            is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
            is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_loose)
            is ActionItemsBarData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
            is ProfileFooterData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            else -> super.getConditionalTopSpacing(position)
        }
    }
}