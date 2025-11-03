package com.blinkit.callbacks.consumerappsdk.theme

import com.blinkit.blink.elements.compose.foundation.color.BlinkThemeColorScheme
import com.blinkit.blink.elements.compose.foundation.color.scheme.base.BaseColorScheme
import com.blinkit.consumerapp.init.callbacks.theme.ThemeCallback

open class BlinkitThemeCallback : ThemeCallback {

	override fun getTheme(baseColorScheme: BaseColorScheme): BlinkThemeColorScheme = BlinkThemeColorScheme.fromBaseColorScheme(baseColorScheme)
}



