package com.grofers.customerapp.network.lottiefetcher

import android.annotation.SuppressLint
import com.airbnb.lottie.network.LottieFetchResult
import com.airbnb.lottie.network.LottieNetworkFetcher
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.zomato.commons.network.HttpManager
import okhttp3.Request
import java.io.IOException

internal class BLottieNetworkFetcherImpl: LottieNetworkFetcher {

	@SuppressLint("RestrictedApi")
	@Throws(IOException::class)
	override fun fetchSync(url: String): LottieFetchResult {

		val request = Request.Builder().url(url).build()
		val response = HttpManager.execute(request, NetworkConstants.BLINKIT_CDN_TAG)
		return BLottieFetchResultImpl(response)
	}
}
