package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory

import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.factories.FarAwayAddressPromptFactory

object AddressSnippetFactoryHelper {

	fun getSnippets(addressPageType: String): List<CwBaseSnippetModel>? = getFactory(addressPageType)?.fetchSnippets()

	private fun getFactory(addressPageType: String): IAddressSnippetsFactory? = when (addressPageType) {
		PageConstant.FAR_AWAY_ADDRESS_PROMPT -> FarAwayAddressPromptFactory()
		else -> null
	}
}
