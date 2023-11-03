package com.grofers.customerapp.ui.screens.address.searchAddress

import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.ui.spacing.SnippetLayoutConfig
import java.io.Serializable

data class SearchActivityStarterConfig(
	val source: SearchAddressScreenSource,
	val sectionsConfig: BaseAddressSectionConfig,
	val highlightedAddressIds: List<Long>? = null,
	val areZAddressesImported: Boolean = false,
	val pageSource: String? = SOURCE_OTHERS,
	val addressId: Int? = null
): Serializable {

	companion object {

		const val SOURCE_OTHERS = "SOURCE_OTHERS"
		const val SOURCE_PROFILE = "SOURCE_PROFILE"
	}
}

enum class LocationWarningType { DISABLED, FETCHING_FAILED
}

data class BaseAddressSectionConfig(
	val showRecentSearches: Boolean = false,
	val showCurrentLocation: Boolean = false,
	val showAddNewAddress: Boolean = false,
	val showAddressSuggestions: Boolean = false,
	val showSavedAddress: Boolean = true,
	val title: String? = null,
	val focusKeyboardOnLaunch: Boolean = false,
	val warningType: LocationWarningType? = null,
	val heightFactor: Float? = null,
	val isDismissible: Boolean = true,
	val headerLayoutConfig: SnippetLayoutConfig? = null,
	val searchLayoutConfigData: SnippetLayoutConfig? = null,
	val isFullScreenBottomSheet: Boolean? = null,
): Serializable
