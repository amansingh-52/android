package com.grofers.customerapp.ui.screens.home.interfaces

import com.blinkit.blinkitCommonsKit.base.data.Address
import com.grofers.quickdelivery.config.constants.FetchConfigState

internal interface IConfigCallVM {

	fun fetchPrimaryConfigAndPages(fetchConfigState: FetchConfigState, selectedAddress: Address?)
	fun prefetchPages()
}

