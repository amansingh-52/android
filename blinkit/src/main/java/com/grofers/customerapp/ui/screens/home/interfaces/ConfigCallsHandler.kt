package com.grofers.customerapp.ui.screens.home.interfaces

import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse

internal interface ConfigCallsHandler: LoaderVisibilityCallback {

	fun handlePrimaryConfigResponse(primaryCallData: PrimaryCallRequestModel)
	fun handleSecondaryConfigResponse(secondaryConfigData: SecondaryConfigResponse)
}

