package com.grofers.customerapp.ui.screens.address

import com.blinkit.blinkitCommonsKit.models.PageMeta
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.CwResponse
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.tracking.CwPageTrackingMeta
import com.grofers.customerapp.common.EventConstants.Name.FAR_AWAY_ADDRESS_BOTTOM_SHEET_VISIT
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.AddressSnippetFactoryHelper

object AddressCWPageFetcher {

	fun getPage(addressPageType: String, source: SearchAddressScreenSource? = null): CwBasePageResponse? {
		return when (addressPageType) {
			PageConstant.FAR_AWAY_ADDRESS_PROMPT -> {
				CwBasePageResponse(
					isSuccess = true, response = CwResponse(
						snippets = AddressSnippetFactoryHelper.getSnippets(addressPageType, source),
						pageTrackingData = CwPageTrackingMeta(
							eventName = FAR_AWAY_ADDRESS_BOTTOM_SHEET_VISIT, leMeta = PageMeta(name = addressPageType)
						)
					)
				)
			}
			else -> null
		}
	}
}
