package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemRendererData
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingHelper
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarData
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.data.listing.TextTagItemData
import com.zomato.ui.lib.organisms.snippets.imagetext.type13.ImageTextSnippetDataType13

class ProfileSpacingHelper(val adapter: UniversalAdapter): SpacingHelper() {

	override fun shouldApplyOffset(position: Int): Boolean? {
		return when (adapter.getItem(position)) {
			is ActionItemsBarData -> true
			is SnippetConfigSeparatorType -> true
			is TextListingData -> false
			is CrystalSnippetDataType6 -> true
			is TextTagItemData -> true
			is ZTextViewItemRendererData -> true
			is ImageTextSnippetDataType13 -> true
			else -> super.shouldApplyOffset(position)
		}
	}

	override fun shouldApplyTopPadding(position: Int): Boolean? {
		return when (adapter.getItem(position)) {
			is SnippetConfigSeparatorType -> true
			is TextListingData -> false
			is CrystalSnippetDataType6 -> true
			is TextTagItemData -> true
			is ZTextViewItemRendererData -> true
			is ProfileFooterData -> true
			is ActionItemsBarData -> true
			is ImageTextSnippetDataType13 -> true
			else -> super.shouldApplyTopPadding(position)
		}
	}

	override fun shouldApplyBottomPadding(position: Int): Boolean? {
		val prevItem = adapter.getItem(position - 1)
		return when (adapter.getItem(position)) {
			is SnippetConfigSeparatorType -> true
			is TextListingData -> false
			is TextTagItemData -> true
			is ZTextViewItemRendererData -> true
			is ImageTextSnippetDataType13 -> true
			is CrystalSnippetDataType6 -> prevItem is ActionItemsBarData
			else -> super.shouldApplyBottomPadding(position)
		}
	}

	override fun getBetweenSpacing(position: Int): Int? {
		val prevItem = adapter.getItem(position - 1)
		return when (adapter.getItem(position)) {
			is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
			is ImageTextSnippetDataType13 -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
			is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
			is CrystalSnippetDataType6 -> ResourceUtils.getDimensionPixelOffset(
				if (prevItem is ActionItemsBarData) {
					R.dimen.sushi_spacing_page_side
				} else {
					R.dimen.sushi_spacing_femto
				}
			)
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
			is ImageTextSnippetDataType13 -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
			else -> super.getConditionalBottomSpacing(position)
		}
	}

	override fun getConditionalTopSpacing(position: Int): Int? {
		val prevItem = adapter.getItem(position - 1)
		return when (adapter.getItem(position)) {
			is SnippetConfigSeparatorType -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
			is TextListingData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_between)
			is TextTagItemData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_femto)
			is ZTextViewItemRendererData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_loose)
			is ActionItemsBarData -> {
				if (prevItem is ImageTextSnippetDataType13) {
					ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_macro)
				} else {
					ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
				}
			}
			is CrystalSnippetDataType6 -> {
				ResourceUtils.getDimensionPixelOffset(
					if (prevItem is ActionItemsBarData) {
						R.dimen.sushi_spacing_page_side
					} else {
						R.dimen.sushi_spacing_femto
					}
				)
			}
			is ProfileFooterData -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_extra)
			is ImageTextSnippetDataType13 -> ResourceUtils.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
			else -> super.getConditionalTopSpacing(position)
		}
	}
}
