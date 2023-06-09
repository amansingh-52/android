package com.grofers.customerapp.ui.aerobar.v2.interfaces

import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.aerobar.v2.models.ConfigData
import com.zomato.commons.polling.SubscriberChannel

interface AeroBarApiDataCommunicatorV2 {

	fun pushApiDataToAerobar(
		aeroBarDataArrayList: ArrayList<AeroBarData?>?,
		subscriberChannel: SubscriberChannel?,
		configData: ConfigData?,
		pollingInterval: Long? = 0
	)

	fun removeApiDataFromAerobar(remove: Boolean) {}
}
