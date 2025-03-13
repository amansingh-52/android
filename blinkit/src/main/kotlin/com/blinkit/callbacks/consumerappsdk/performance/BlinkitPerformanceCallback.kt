package com.blinkit.callbacks.consumerappsdk.performance

import com.blinkit.blinkitCommonsKit.base.rv.MaxRecycledSnippetPoolSizeData
import com.blinkit.blinkitCommonsKit.ui.cache.ViewListCacheHelper.ViewCacheHelperData
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.CartStripViewCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.CrystalMapSnippetCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.HeaderLiteCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.ProductCardUnboundedV2CacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.PromiseTimeCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.SearchBarCacheHelper
import com.blinkit.blinkitCommonsKit.ui.cache.helpers.TopGroupImageSnippetCacheHelper
import com.blinkit.blinkitCommonsKit.ui.snippets.productCardUnboundedV2.ProductCardUnboundedV2Data
import com.blinkit.consumerappsdk.init.callbacks.performance.PerformanceCallback

class BlinkitPerformanceCallback: PerformanceCallback {

	override fun getHomeViewCacheDataList(): List<ViewCacheHelperData> = buildList {
		add(ViewCacheHelperData(PromiseTimeCacheHelper(), 1, 1))
		add(ViewCacheHelperData(SearchBarCacheHelper(), 2, 2))
		add(ViewCacheHelperData(HeaderLiteCacheHelper(), 4, 6))
		add(ViewCacheHelperData(ProductCardUnboundedV2CacheHelper(), 15, 18))
		add(ViewCacheHelperData(TopGroupImageSnippetCacheHelper(), 3, 6))
		add(ViewCacheHelperData(CartStripViewCacheHelper(), 1, 1))
	}

	override fun getSearchViewCacheDataList(): List<ViewCacheHelperData> = buildList {
		add(ViewCacheHelperData(HeaderLiteCacheHelper(), 2, 2))
		add(ViewCacheHelperData(ProductCardUnboundedV2CacheHelper(), 15, 18))
		add(ViewCacheHelperData(CartStripViewCacheHelper(), 1, 1))
	}

	override fun getTrackOrderViewCacheDataList(): List<ViewCacheHelperData> = buildList {
		add(ViewCacheHelperData(CrystalMapSnippetCacheHelper(), 1, 1))
	}

	override fun getSplitScreenViewCacheDataList(): List<ViewCacheHelperData> = buildList {
		add(ViewCacheHelperData(ProductCardUnboundedV2CacheHelper(), 15, 18))
		add(ViewCacheHelperData(CartStripViewCacheHelper(), 1, 1))
	}

	override fun getMaxRecycledSnippetPoolSizeListForFeedSearchAndListing(): List<MaxRecycledSnippetPoolSizeData> =
		listOf(MaxRecycledSnippetPoolSizeData(ProductCardUnboundedV2Data::class.java, 15))
}
