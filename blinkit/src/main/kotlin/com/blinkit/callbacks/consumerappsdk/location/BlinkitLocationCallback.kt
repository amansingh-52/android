package com.blinkit.callbacks.consumerappsdk.location

import com.blinkit.R
import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.location.LocationCallback

class BlinkitLocationCallback: LocationCallback {

	override fun getAddressDefaultTemplateJson(): String = Constants.Location.DEFAULT_TEMPLATE_NAME_PATH

	override fun getLocationHomePinDrawable(): Int = R.drawable.location_home_pin
	override fun getLocationWorkPinDrawable(): Int = R.drawable.location_work_pin
	override fun getLocationFnFPinDrawable(): Int = R.drawable.location_fnf_pin
	override fun getLocationHotelPinDrawable(): Int = R.drawable.location_hotel_pin
	override fun getLocationOtherPinDrawable(): Int = R.drawable.location_other_pin

	override fun getLocationHomeImage(): String = Constants.Location.HOME_IMAGE
	override fun getLocationWorkImage(): String = Constants.Location.WORK_IMAGE
	override fun getLocationFnFImage(): String = Constants.Location.FAMILY_IMAGE
	override fun getLocationHotelImage(): String = Constants.Location.HOTEL_IMAGE
	override fun getLocationOtherImage(): String = Constants.Location.OTHER_IMAGE
	override fun getLocationOtherBgImage(): String = Constants.Location.OTHER_BG_IMAGE

	override fun getAddressLocationConfirmBgImage(): String = Constants.Location.CONFIRM_BG_IMAGE
}
