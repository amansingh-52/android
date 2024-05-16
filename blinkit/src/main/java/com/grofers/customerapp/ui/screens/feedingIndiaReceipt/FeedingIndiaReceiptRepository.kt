package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import com.blinkit.network.repository.NetworkKitRepository
import javax.inject.Inject

class FeedingIndiaReceiptRepository @Inject constructor(): NetworkKitRepository<FeedingIndiaReceiptApi>(
	FeedingIndiaReceiptApi::class.java
) {

	suspend fun getReceiptSummationStatus(): FeedingIndiaReceiptResponseBody {
		return service.getReceiptSummationStatus()
	}

	suspend fun submitReceiptData(panCard: String, email: String): FeedingIndiaReceiptResponseBody {
		val request = FeedingIndiaReceiptRequestBody(panCard, email)
		return service.submitReceiptData(request)
	}
}
