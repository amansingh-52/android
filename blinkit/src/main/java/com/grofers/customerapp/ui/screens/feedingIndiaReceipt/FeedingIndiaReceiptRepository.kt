package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import javax.inject.Inject

class FeedingIndiaReceiptRepository @Inject constructor(): RetrofitRepo<FeedingIndiaReceiptApi>(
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
