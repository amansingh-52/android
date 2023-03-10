package com.grofers.customerapp.ui.screens.address.searchAddress

import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressScreenSource
import java.io.Serializable

data class SearchActivityStarterConfig (
    val source: SearchAddressScreenSource,
    val sectionsConfig: BaseAddressSectionConfig
) : Serializable

data class BaseAddressSectionConfig (
    val showRecentSearches: Boolean = false,
    val showCurrentLocation: Boolean = false,
    val showAddNewAddress: Boolean = false,
    val showAddressSuggestions: Boolean = false,
    val showSavedAddress: Boolean = true,
    val title: String? = null,
    val focusKeyboardOnLaunch: Boolean = false,
    val showErrorView: Boolean = false,
    val heightFactor: Float? = null
) : Serializable