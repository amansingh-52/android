package com.blinkit.callbacks.consumerappsdk.performance

import com.blinkit.commons.ui.base.rv.MaxRecycledSnippetPoolSizeData
import com.blinkit.commons.ui.ui.cache.ViewListCacheHelper.ViewCacheHelperData
import com.blinkit.commons.ui.ui.cache.helpers.CartStripViewCacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.CrystalMapSnippetCacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.HeaderLiteCacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.ProductCardUnboundedV2CacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.PromiseTimeCacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.SearchBarCacheHelper
import com.blinkit.commons.ui.ui.cache.helpers.TopGroupImageSnippetCacheHelper
import com.blinkit.commons.ui.ui.snippets.productCardUnboundedV2.ProductCardUnboundedV2Data
import com.blinkit.consumerapp.init.callbacks.performance.PerformanceCallback

class BlinkitPerformanceCallback : PerformanceCallback {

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
