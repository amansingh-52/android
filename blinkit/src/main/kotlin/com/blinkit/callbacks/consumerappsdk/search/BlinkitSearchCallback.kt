package com.blinkit.callbacks.consumerappsdk.search

import com.blinkit.R
import com.blinkit.blink.elements.core.token.BColorToken
import com.blinkit.consumerapp.init.callbacks.search.SearchCallback
import com.zomato.ui.atomiclib.data.BaseColorToken

class BlinkitSearchCallback : SearchCallback {

	override fun getDefaultSearchBarPlaceholder(): Int = R.string.default_search_bar_placeholder

	override fun getDefaultSearchBarBgColor(): BaseColorToken = BColorToken.COLOR_SURFACE_ACCENT
}
