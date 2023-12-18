package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory

import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.FieldTemplate
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.factories.FarAwayAddressPromptGenerator
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.factories.FieldTemplateGenerator

object AddressSnippetFactoryHelper {

	fun getSnippets(addressPageType: String, screenSource: SearchAddressScreenSource?): List<CwBaseSnippetModel>? = getGenerator(addressPageType, screenSource)?.fetchSnippets()

	fun getSnippets(
		template: FieldTemplate, displayAddressModel: DisplayAddressModel? = null
	): List<CwBaseSnippetModel> = FieldTemplateGenerator(template, displayAddressModel).fetchSnippets()

	private fun getGenerator(addressPageType: String, screenSource : SearchAddressScreenSource?): IAddressSnippetsGenerator? = when (addressPageType) {
		PageConstant.FAR_AWAY_ADDRESS_PROMPT -> FarAwayAddressPromptGenerator(screenSource)
		else -> null
	}
}
