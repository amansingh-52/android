package com.grofers.customerapp.ui.screens.address.common

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import timber.log.Timber

class GoogleMapsService {

	private var autocompleteSessionToken: AutocompleteSessionToken? = null

	init {
		initAutoCompleteSessionToken()
	}

	fun getSuggestionsForString(
		searchQuery: String,
		latitude: String,
		longitude: String,
		placesClient: PlacesClient?,
		onSuccessListener: OnSuccessListener<FindAutocompletePredictionsResponse>
	) {

		if (autocompleteSessionToken == null) {
			initAutoCompleteSessionToken()
		}
		// Create a RectangularBounds object.
		val bounds = RectangularBounds.newInstance(
			LatLng(6.4626999, 68.1097), LatLng(35.513327, 97.39535869999999)
		)
		// Use the builder to create a FindAutocompletePredictionsRequest.
		val request = FindAutocompletePredictionsRequest
			.builder()
			// Call either setLocationBias() OR setLocationRestriction().
			.setLocationRestriction(bounds)
			.setCountries("IN")
			.setSessionToken(autocompleteSessionToken)
			.setQuery(searchQuery)
			.build()
		placesClient?.run {
			findAutocompletePredictions(request)
				.addOnSuccessListener(onSuccessListener)
				.addOnFailureListener { exception: Exception? ->
					if (exception is ApiException) {
						Timber.e(Throwable("Place not found: " + exception.statusCode, exception))
					}
				}
		}
	}

	fun resetAutoCompleteSessionToken() {
		autocompleteSessionToken = null
	}

	private fun initAutoCompleteSessionToken() {
		autocompleteSessionToken = AutocompleteSessionToken.newInstance()
	}
}
