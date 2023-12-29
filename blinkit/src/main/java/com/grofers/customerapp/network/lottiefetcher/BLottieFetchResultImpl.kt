package com.grofers.customerapp.network.lottiefetcher

import android.annotation.SuppressLint
import com.airbnb.lottie.network.LottieFetchResult
import okhttp3.Response
import java.io.IOException
import java.io.InputStream

internal class BLottieFetchResultImpl(private val response: Response?): LottieFetchResult {

	override fun close() {
		response?.close()
	}

	@SuppressLint("RestrictedApi")
	override fun isSuccessful(): Boolean = response?.isSuccessful ?: false

	@SuppressLint("RestrictedApi")
	override fun bodyByteStream(): InputStream =
		response?.body?.byteStream() ?: throw IOException("Response body is null")

	@SuppressLint("RestrictedApi")
	override fun contentType(): String? = response?.body?.contentType()?.toString()

	@SuppressLint("RestrictedApi")
	override fun error(): String = "${response?.code}: ${response?.message}"
}
