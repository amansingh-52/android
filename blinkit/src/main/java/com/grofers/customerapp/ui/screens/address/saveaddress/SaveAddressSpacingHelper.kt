package com.grofers.customerapp.ui.screens.address.saveaddress

import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingHelper
import com.grofers.customerapp.R.dimen
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter

class SaveAddressSpacingHelper(val adapter: UniversalAdapter): SpacingHelper() {

	override fun getBetweenSpacing(position: Int): Int {
		if (adapter.getItemAt(position) is CrystalSnippetDataType6) {
			return AtomicUiKit.getDimensionPixelOffset(dimen.sushi_spacing_base)
		}
		return 0
	}

	override fun getConditionalTopSpacing(position: Int): Int {
		if (position == 0) {
			return AtomicUiKit.getDimensionPixelOffset(dimen.padding_8)
		}
		return 0
	}

	override fun getConditionalBottomSpacing(position: Int): Int {
		if (adapter.getItemAt(position) is CrystalSnippetDataType6) {
			return AtomicUiKit.getDimensionPixelOffset(dimen.padding_8)
		}
		return 0
	}
}
