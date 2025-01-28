package com.blinkit.callbacks.consumerappsdk.crystal

import com.blinkit.R
import com.blinkit.blinkitCommonsKit.ui.snippets.watermark.WatermarkSnippetData
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.crystal.CrystalCallback
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.BucketData
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.ColorToken
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ScaleType

class BlinkitCrystalCallback: CrystalCallback {

	override fun getCrystalHomeDrawable(): Int = R.drawable.crystal_home
	override fun getCrystalStoreDrawable(): Int = R.drawable.crystal_store
	override fun getCrystalRiderDrawable(): Int = R.drawable.crystal_rider

	override fun getCrystalWatermarkSnippetData(): WatermarkSnippetData = WatermarkSnippetData(
		ImageData(
			Constants.Crystal.WATERMARK_LOGO,
			height = Constants.Crystal.WATERMARK_HEIGHT,
			aspectRatio = Constants.Crystal.WATERMARK_ASPECT_RATIO,
			scaleType = ScaleType.FIT_XY
		), bgColor = ColorData(bucketData = BucketData(tokenData = ColorToken.COLOR_BACKGROUND_SECONDARY))
	)

	override fun isCrystalWatermarkEdgeToEdge(): Boolean = false
}
