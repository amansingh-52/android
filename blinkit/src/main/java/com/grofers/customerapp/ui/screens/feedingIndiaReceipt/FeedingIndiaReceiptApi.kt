package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

private const val FEEDING_INDIA_END_POINT: String = "v1/user/feeding_india/details"

interface FeedingIndiaReceiptApi {
    @GET(FEEDING_INDIA_END_POINT)
    suspend fun getReceiptSummationStatus(): FeedingIndiaReceiptResponseBody

    @POST(FEEDING_INDIA_END_POINT)
    suspend fun submitReceiptData(
        @Body feedingIndiaRequestBody: FeedingIndiaReceiptRequestBody
    ): FeedingIndiaReceiptResponseBody
}