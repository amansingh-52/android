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
        val currentItem = adapter.getItem(position)
        return when{
            currentItem is ActionItemsBarData -> true
            currentItem is SnippetConfigSeparatorType -> true
            currentItem is TextListingData -> true
            currentItem is TextTagItemData -> true
            currentItem is ZTextViewItemRendererData -> true
            else -> super.shouldApplyOffset(position)
        }
    }

    override fun shouldApplyTopPadding(position: Int): Boolean? {
        val currentItem = adapter.getItem(position)
        return when {
            currentItem is SnippetConfigSeparatorType -> true
            currentItem is TextListingData -> true
            currentItem is TextTagItemData -> true
            currentItem is ZTextViewItemRendererData -> true
            currentItem is ProfileFooterData -> true
            currentItem is ActionItemsBarData -> true
            else -> super.shouldApplyTopPadding(position)
        }
    }

    override fun shouldApplyBottomPadding(position: Int): Boolean? {
        val currentItem = adapter.getItem(position)
        return when {
            currentItem is SnippetConfigSeparatorType -> true
            currentItem is TextListingData -> true
            currentItem is TextTagItemData -> true
            currentItem is ZTextViewItemRendererData -> true
            else -> super.shouldApplyBottomPadding(position)
        }
    }

    override fun getBetweenSpacing(position: Int): Int? {
        val currentItem = adapter.getItem(position)
        return when {
            currentItem is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
            currentItem is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            currentItem is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            currentItem is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            currentItem is ActionItemsBarData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            else -> super.getBetweenSpacing(position)
        }
    }

    override fun getConditionalBottomSpacing(position: Int): Int? {
        val currentItem = adapter.getItem(position)
        return when {
            currentItem is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            currentItem is TextListingData ->ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            currentItem is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            currentItem is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_macro)
            else -> super.getConditionalBottomSpacing(position)
        }
    }

    override fun getConditionalTopSpacing(position: Int): Int? {
        val currentItem = adapter.getItem(position)
        return when {
            currentItem is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
            currentItem is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
            currentItem is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
            currentItem is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_loose)
            currentItem is ActionItemsBarData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
            currentItem is ProfileFooterData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
            else -> super.getConditionalTopSpacing(position)
        }
    }
}