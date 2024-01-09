package com.grofers.customerapp.ui.screens.address.common.models

data class LocationInfoQuery(
	val placeId: String?,
	val lat: String?,
	val lon: String?,
	val poi: Boolean = false,
	val addressId: Int? = null,
	val title: String? = null,
	val description: String? = null,
	val isPinMoved: Boolean = false,
	val source: String? = null,
	val queryMeta: String? = null
)
