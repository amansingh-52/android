package com.grofers.customerapp.ui.screens.address.saveaddress

import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingHelper
import com.grofers.customerapp.R.dimen
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2

class SaveAddressSpacingHelper(val adapter: UniversalAdapter): SpacingHelper() {

	override fun getBetweenSpacing(position: Int): Int {
		if (adapter.getItemAt(position) is CrystalSnippetDataType6) {
			return AtomicUiKit.getDimensionPixelOffset(dimen.sushi_spacing_base)
		}
		return 0
	}

	override fun getConditionalTopSpacing(position: Int): Int {
		return when (adapter.getItemAt(position)) {
			is CrystalSnippetDataType6 -> AtomicUiKit.getDimensionPixelOffset(dimen.sushi_spacing_base)
			is FormFieldDataType2 -> AtomicUiKit.getDimensionPixelOffset(dimen.sushi_spacing_micro)
			else -> 0
		}
	}

	override fun shouldApplyTopPadding(position: Int): Boolean? {
		return true
	}

	override fun shouldApplyBottomPadding(position: Int): Boolean? {
		return true
	}

	override fun getConditionalBottomSpacing(position: Int): Int {
		return 0
	}
}
