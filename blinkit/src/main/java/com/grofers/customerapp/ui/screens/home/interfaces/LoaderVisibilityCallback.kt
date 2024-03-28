package com.grofers.customerapp.ui.screens.home.interfaces

import com.grofers.quickdelivery.config.constants.FetchConfigState

interface LoaderVisibilityCallback {

	fun showLoader(fetchConfigState: FetchConfigState)
	fun hideLoader()
}
