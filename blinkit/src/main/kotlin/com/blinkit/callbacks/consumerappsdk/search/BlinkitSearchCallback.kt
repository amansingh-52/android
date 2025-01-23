package com.blinkit.callbacks.consumerappsdk.search

import com.blinkit.R
import com.blinkit.consumerappsdk.init.callbacks.search.SearchCallback

class BlinkitSearchCallback: SearchCallback {

	override fun getDefaultSearchBarPlaceholder(): Int = R.string.default_search_bar_placeholder

	override fun getDefaultSearchBarBgColor(): Int = R.color.lemon
}
