package com.grofers.customerapp.ui.screens.address.map

import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource

class MapUtil {

	fun getTitleBasedOnPriority(
		mapEntrySource: MapEntrySource?, locality: String, isFirstMapOpen: Boolean, label: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstMapOpen) {
			label?.replaceFirstChar { it.titlecase() } ?: locality
		} else {
			locality
		}
	}

	fun getSubtitleBasedOnPriority(
		mapEntrySource: MapEntrySource?, heuristics: String, isFirstMapOpen: Boolean, displayAddressLine: String?
	): String {
		return if (isEditAddressFlow(mapEntrySource) && isFirstMapOpen) {
			displayAddressLine ?: heuristics
		} else {
			heuristics
		}
	}

	private fun isEditAddressFlow(mapEntrySource: MapEntrySource?): Boolean {
		return mapEntrySource in listOf(
			MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH
		)
	}
}
