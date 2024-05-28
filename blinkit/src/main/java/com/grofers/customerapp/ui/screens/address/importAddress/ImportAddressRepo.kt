package com.grofers.customerapp.ui.screens.address.importAddress

import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.network.repository.NetworkKitRepository
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressRequestBody
import com.grofers.customerapp.ui.screens.address.common.models.SubmitZAddressResponse

class ImportAddressRepo: NetworkKitRepository<ImportAddressService>(
	ImportAddressService::class.java, NetworkConstants.QUICK_DELIVERY_TAG
) {

	suspend fun getImportedAddresses(): AddressList {
		return if (LocationHelper.canFetchDeviceLocation()) service.getZomatoAddresses(
			currentLat = AddressAndLocationHelper.getSelectedAppLocation().latitude,
			currentLong = AddressAndLocationHelper.getSelectedAppLocation().longitude
		) else {
			service.getZomatoAddresses()
		}
	}

	suspend fun submitSelectedAddresses(importAddressRequestBody: ImportAddressRequestBody): SubmitZAddressResponse {
		return service.submitSelectedAddresses(importAddressRequestBody)
	}
}
