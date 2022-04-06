package com.grofers.customerapp.ui.screens.address.searchAddress

import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import com.grofers.quickdelivery.base.init.BaseAddressSectionConfig
import java.io.Serializable

data class SearchActivityStarterConfig (
    val source: SearchAddressScreenSource,
    val sectionsConfig: BaseAddressSectionConfig
) : Serializable