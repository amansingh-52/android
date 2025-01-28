package com.blinkit.callbacks.consumerappsdk.assets

import com.blinkit.R
import com.blinkit.consumerappsdk.init.callbacks.assets.AssetsCallback

class BlinkitAssetsCallback: AssetsCallback {

	override fun getNoInternetDrawable(): Int = R.drawable.no_internet
	override fun getServerErrorDrawable(): Int = R.drawable.server_error
	override fun getNoLocationDrawable(): Int = R.drawable.no_location
	override fun getNoLocationFoundDrawable(): Int = R.drawable.no_location_found
	override fun getNoAddressToImportDrawable(): Int = R.drawable.no_address_to_import
	override fun getNoBalanceDrawable(): Int = R.drawable.no_balance
	override fun getEmptyNotFoundDrawable(): Int = R.drawable.empty_not_found
}
