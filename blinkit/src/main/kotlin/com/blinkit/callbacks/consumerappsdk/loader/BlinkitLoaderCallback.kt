package com.blinkit.callbacks.consumerappsdk.loader

import com.blinkit.R
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.loader.LoaderCallback

class BlinkitLoaderCallback: LoaderCallback {

	override fun getPageLoaderLottieName(): String = Constants.Loader.PAGE_LOADER_LOTTIE
	override fun getPaginationLoaderLottieName(): String = Constants.Loader.PAGINATION_LOADER_LOTTIE

	override fun getDefaultShimmerLayoutId(): Int = R.layout.default_shimmer
	override fun getFeedShimmerLayoutId(): Int = R.layout.feed_shimmer
}
